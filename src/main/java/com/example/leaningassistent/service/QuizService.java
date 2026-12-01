package com.example.leaningassistent.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.leaningassistent.ai.AiClient;
import com.example.leaningassistent.ai.DemoContent;
import com.example.leaningassistent.ai.PromptLibrary;
import com.example.leaningassistent.domain.QuestionReview;
import com.example.leaningassistent.domain.QuizQuestion;
import com.example.leaningassistent.domain.QuizResult;
import com.example.leaningassistent.domain.QuizSet;
import com.example.leaningassistent.repository.ProgressRepository;
import com.example.leaningassistent.repository.QuizRepository;
import com.example.leaningassistent.web.ApiException;
import com.example.leaningassistent.web.TimeSupport;

import tools.jackson.databind.ObjectMapper;

@Service
public class QuizService {

    private static final Logger log = LoggerFactory.getLogger(QuizService.class);
    private static final Set<String> DIFFICULTIES = Set.of("easy", "medium", "hard");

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
        if (topic.isBlank()) {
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
        if (quizId == null || quizId.isBlank()) {
            throw ApiException.badRequest("缺少测验 ID。");
        }
        QuizSet set = quizzes.findSet(quizId)
                .orElseThrow(() -> ApiException.notFound("这组测验已过期，请重新生成。"));

        List<QuestionReview> reviews = new ArrayList<>();
        int correct = 0;
        for (int i = 0; i < set.questions().size(); i++) {
            QuizQuestion question = set.questions().get(i);
            int selected = answers != null && i < answers.size() && answers.get(i) != null
                    ? answers.get(i) : -1;
            if (selected < 0 || selected >= question.options().size()) {
                selected = -1;
            }
            boolean isCorrect = selected == question.answerIndex();
            if (isCorrect) {
                correct++;
            }
            reviews.add(new QuestionReview(
                    i,
                    question.question(),
                    question.options(),
                    selected,
                    question.answerIndex(),
                    isCorrect,
                    question.explanation()
            ));
        }

        int total = set.questions().size();
        int score = total == 0 ? 0 : (int) Math.round(correct * 100.0 / total);
        long now = time.now();
        String attemptId = UUID.randomUUID().toString();
        quizzes.saveAttempt(attemptId, set.topic(), set.difficulty(), total, correct, score, now);
        quizzes.updateTopic(set.topic(), score, now);
        progress.addEvent("quiz", set.topic(), Math.max(5, total * 2), now);

        return new QuizResult(
                attemptId,
                set.topic(),
                set.difficulty(),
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
        QuizDraft draft = json.readValue(extractJsonObject(raw), QuizDraft.class);
        if (draft == null || draft.questions() == null || draft.questions().size() < count) {
            throw new IllegalArgumentException("AI 返回的题目数量不足");
        }

        List<QuizQuestion> questions = new ArrayList<>();
        for (QuizQuestion question : draft.questions()) {
            if (question == null || question.question() == null || question.question().isBlank()
                    || question.options() == null || question.options().size() != 4
                    || question.answerIndex() < 0 || question.answerIndex() > 3
                    || question.explanation() == null || question.explanation().isBlank()) {
                throw new IllegalArgumentException("AI 返回了不合法的题目");
            }
            List<String> options = question.options().stream()
                    .map(option -> option == null ? "" : option.trim())
                    .toList();
            if (options.stream().anyMatch(String::isBlank)) {
                throw new IllegalArgumentException("AI 返回了空选项");
            }
            questions.add(new QuizQuestion(
                    question.question().trim(),
                    options,
                    question.answerIndex(),
                    question.explanation().trim()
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

    private record QuizDraft(List<QuizQuestion> questions) {
    }
}
