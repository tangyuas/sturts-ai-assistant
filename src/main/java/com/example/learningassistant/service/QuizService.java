package com.example.learningassistant.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.learningassistant.ai.AiClient;
import com.example.learningassistant.ai.DemoContent;
import com.example.learningassistant.ai.PromptLibrary;
import com.example.learningassistant.domain.QuestionReview;
import com.example.learningassistant.domain.QuizQuestion;
import com.example.learningassistant.domain.QuizResult;
import com.example.learningassistant.domain.QuizSet;
import com.example.learningassistant.repository.ProgressRepository;
import com.example.learningassistant.repository.QuizRepository;
import com.example.learningassistant.web.ApiException;
import com.example.learningassistant.web.TimeSupport;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class QuizService {

    private static final Logger log = LoggerFactory.getLogger(QuizService.class);
    private static final Set<String> DIFFICULTIES = Collections.unmodifiableSet(
            new HashSet<String>(Arrays.asList("easy", "medium", "hard")));

    private final AiClient ai;
    private final QuizRepository quizzes;
    private final ProgressRepository progress;
    private final TimeSupport time;
    private final ObjectMapper json;

    public QuizService(AiClient ai, QuizRepository quizzes, ProgressRepository progress, TimeSupport time,
                       ObjectMapper json) {
        this.ai = ai;
        this.quizzes = quizzes;
        this.progress = progress;
        this.time = time;
        this.json = json;
    }

    public QuizSet generate(String rawTopic, String rawDifficulty, int count) {
        String topic = rawTopic == null ? "" : rawTopic.trim();
        if (topic.isEmpty()) {
            throw ApiException.badRequest("先告诉我这次要测什么主题。");
        }
        if (topic.length() > 120) {
            throw ApiException.badRequest("主题请控制在 120 字以内。");
        }
        if (count < 3 || count > 6) {
            throw ApiException.badRequest("每次测验支持 3-6 道题。");
        }
        String difficulty = normalizeDifficulty(rawDifficulty);

        List<QuizQuestion> questions = null;
        if (ai.isLive()) {
            try {
                questions = fromAi(topic, difficulty, count);
            } catch (RuntimeException ex) {
                log.warn("AI 出题失败，使用本地题库: {}", ex.getMessage());
            }
        }
        if (questions == null || questions.isEmpty()) {
            questions = DemoContent.quiz(topic, difficulty, count);
        }

        QuizSet set = new QuizSet(
                UUID.randomUUID().toString(),
                topic,
                difficulty,
                questions,
                time.now()
        );
        quizzes.saveSet(set);
        return set;
    }

    @Transactional
    public QuizResult grade(String quizId, List<Integer> answers) {
        if (quizId == null || quizId.trim().isEmpty()) {
            throw ApiException.badRequest("缺少测验 ID。");
        }
        QuizSet set = quizzes.findSet(quizId)
                .orElseThrow(() -> ApiException.notFound("这组测验已过期，请重新生成。"));

        List<QuestionReview> reviews = new ArrayList<QuestionReview>();
        int correct = 0;
        for (int i = 0; i < set.getQuestions().size(); i++) {
            QuizQuestion question = set.getQuestions().get(i);
            int selected = answers != null && i < answers.size() && answers.get(i) != null
                    ? answers.get(i) : -1;
            if (selected < 0 || selected >= question.getOptions().size()) {
                selected = -1;
            }
            boolean isCorrect = selected == question.getAnswerIndex();
            if (isCorrect) {
                correct++;
            }
            reviews.add(new QuestionReview(
                    i,
                    question.getQuestion(),
                    question.getOptions(),
                    selected,
                    question.getAnswerIndex(),
                    isCorrect,
                    question.getExplanation()
            ));
        }

        int total = set.getQuestions().size();
        int score = total == 0 ? 0 : (int) Math.round(correct * 100.0 / total);
        long now = time.now();
        String attemptId = UUID.randomUUID().toString();
        quizzes.saveAttempt(attemptId, set.getTopic(), set.getDifficulty(), total, correct, score, now);
        quizzes.updateTopic(set.getTopic(), score, now);
        progress.addEvent("quiz", set.getTopic(), Math.max(5, total * 2), now);

        return new QuizResult(
                attemptId,
                set.getTopic(),
                set.getDifficulty(),
                total,
                correct,
                score,
                reviews,
                now
        );
    }

    private List<QuizQuestion> fromAi(String topic, String difficulty, int count) {
        String raw = ai.completeJson(PromptLibrary.quizSystem(),
                PromptLibrary.quizUser(topic, difficulty, count));
        QuizDraft draft;
        try {
            draft = json.readValue(extractJsonObject(raw), QuizDraft.class);
        } catch (JsonProcessingException ex) {
            throw new IllegalArgumentException("AI 返回的题目不是合法 JSON", ex);
        }
        if (draft == null || draft.getQuestions() == null || draft.getQuestions().size() < count) {
            throw new IllegalArgumentException("AI 返回的题目数量不足");
        }

        List<QuizQuestion> questions = new ArrayList<QuizQuestion>();
        for (QuizQuestion question : draft.getQuestions()) {
            if (question == null || question.getQuestion() == null || question.getQuestion().trim().isEmpty()
                    || question.getOptions() == null || question.getOptions().size() != 4
                    || question.getAnswerIndex() < 0 || question.getAnswerIndex() > 3
                    || question.getExplanation() == null
                    || question.getExplanation().trim().isEmpty()) {
                throw new IllegalArgumentException("AI 返回了不合法的题目");
            }
            List<String> options = new ArrayList<String>();
            for (String option : question.getOptions()) {
                options.add(option == null ? "" : option.trim());
            }
            for (String option : options) {
                if (option.isEmpty()) {
                    throw new IllegalArgumentException("AI 返回了空选项");
                }
            }
            questions.add(new QuizQuestion(
                    question.getQuestion().trim(),
                    options,
                    question.getAnswerIndex(),
                    question.getExplanation().trim()
            ));
            if (questions.size() == count) {
                break;
            }
        }
        return questions;
    }

    private static String extractJsonObject(String raw) {
        String text = AiClient.stripCodeFence(raw);
        int start = text.indexOf('{');
        int end = text.lastIndexOf('}');
        if (start >= 0 && end > start) {
            return text.substring(start, end + 1);
        }
        return text;
    }

    private static String normalizeDifficulty(String difficulty) {
        String normalized = difficulty == null ? "medium" : difficulty.toLowerCase(Locale.ROOT);
        return DIFFICULTIES.contains(normalized) ? normalized : "medium";
    }

    /** AI 返回的题目草稿（Jackson 反序列化目标）。 */
    public static class QuizDraft {

        private List<QuizQuestion> questions;

        public List<QuizQuestion> getQuestions() {
            return questions;
        }

        public void setQuestions(List<QuizQuestion> questions) {
            this.questions = questions;
        }
    }
}
