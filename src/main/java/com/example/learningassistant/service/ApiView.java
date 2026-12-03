package com.example.learningassistant.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.example.learningassistant.domain.ActivityItem;
import com.example.learningassistant.domain.ChatMessage;
import com.example.learningassistant.domain.ChatReply;
import com.example.learningassistant.domain.Milestone;
import com.example.learningassistant.domain.QuestionReview;
import com.example.learningassistant.domain.QuizQuestion;
import com.example.learningassistant.domain.QuizResult;
import com.example.learningassistant.domain.QuizSet;
import com.example.learningassistant.domain.SessionSummary;
import com.example.learningassistant.domain.StudyPlan;
import com.example.learningassistant.domain.TopicMastery;
import com.example.learningassistant.web.TimeSupport;

/**
 * 领域对象 → API Map。显式输出字段，避免把答案、提示词等内部数据漏给前端。
 */
public final class ApiView {

    private ApiView() {
    }

    public static Map<String, Object> chatReply(ChatReply reply, TimeSupport time) {
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("sessionId", reply.getSessionId());
        map.put("sessionTitle", reply.getSessionTitle());
        map.put("mode", reply.getMode());
        map.put("reply", reply.getReply());
        map.put("followUps", reply.getFollowUps());
        map.put("degraded", reply.isDegraded());
        map.put("createdAt", reply.getCreatedAt());
        map.put("createdAtIso", time.iso(reply.getCreatedAt()));
        return map;
    }

    public static Map<String, Object> message(ChatMessage message, TimeSupport time) {
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("id", message.getId());
        map.put("role", message.getRole());
        map.put("content", message.getContent());
        map.put("createdAt", message.getCreatedAt());
        map.put("createdAtIso", time.iso(message.getCreatedAt()));
        return map;
    }

    public static Map<String, Object> sessionSummary(SessionSummary session, TimeSupport time) {
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("id", session.getId());
        map.put("title", session.getTitle());
        map.put("mode", session.getMode());
        map.put("preview", session.getPreview());
        map.put("updatedAt", session.getUpdatedAt());
        map.put("updatedAtIso", time.iso(session.getUpdatedAt()));
        return map;
    }

    public static Map<String, Object> plan(StudyPlan plan, TimeSupport time) {
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("id", plan.getId());
        map.put("goal", plan.getGoal());
        map.put("level", plan.getLevel());
        map.put("weeklyHours", plan.getWeeklyHours());
        map.put("weeks", plan.getWeeks());
        map.put("overview", plan.getOverview());
        List<Map<String, Object>> milestones = new ArrayList<Map<String, Object>>();
        for (Milestone milestone : plan.getMilestones()) {
            Map<String, Object> item = new LinkedHashMap<String, Object>();
            item.put("week", milestone.getWeek());
            item.put("title", milestone.getTitle());
            item.put("focus", milestone.getFocus());
            item.put("outcomes", milestone.getOutcomes());
            item.put("practice", milestone.getPractice());
            milestones.add(item);
        }
        map.put("milestones", milestones);
        map.put("tips", plan.getTips());
        map.put("source", plan.getSource());
        map.put("createdAt", plan.getCreatedAt());
        map.put("createdAtIso", time.iso(plan.getCreatedAt()));
        return map;
    }

    public static Map<String, Object> quizForClient(QuizSet set, TimeSupport time) {
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("id", set.getId());
        map.put("topic", set.getTopic());
        map.put("difficulty", set.getDifficulty());
        map.put("count", set.getQuestions().size());
        List<Map<String, Object>> questions = new ArrayList<Map<String, Object>>();
        for (int i = 0; i < set.getQuestions().size(); i++) {
            QuizQuestion question = set.getQuestions().get(i);
            Map<String, Object> item = new LinkedHashMap<String, Object>();
            item.put("index", i);
            item.put("question", question.getQuestion());
            item.put("options", question.getOptions());
            questions.add(item);
        }
        map.put("questions", questions);
        map.put("createdAt", set.getCreatedAt());
        map.put("createdAtIso", time.iso(set.getCreatedAt()));
        return map;
    }

    public static Map<String, Object> quizResult(QuizResult result, TimeSupport time) {
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("id", result.getId());
        map.put("topic", result.getTopic());
        map.put("difficulty", result.getDifficulty());
        map.put("total", result.getTotal());
        map.put("correct", result.getCorrect());
        map.put("score", result.getScore());
        List<Map<String, Object>> reviews = new ArrayList<Map<String, Object>>();
        for (QuestionReview review : result.getReviews()) {
            Map<String, Object> item = new LinkedHashMap<String, Object>();
            item.put("index", review.getIndex());
            item.put("question", review.getQuestion());
            item.put("options", review.getOptions());
            item.put("selectedIndex", review.getSelectedIndex());
            item.put("correctIndex", review.getCorrectIndex());
            item.put("correct", review.isCorrect());
            item.put("explanation", review.getExplanation());
            reviews.add(item);
        }
        map.put("reviews", reviews);
        map.put("createdAt", result.getCreatedAt());
        map.put("createdAtIso", time.iso(result.getCreatedAt()));
        return map;
    }

    public static Map<String, Object> activity(ActivityItem item, TimeSupport time) {
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("kind", item.getKind());
        map.put("topic", item.getTopic());
        map.put("minutes", item.getMinutes());
        map.put("createdAt", item.getCreatedAt());
        map.put("createdAtIso", time.iso(item.getCreatedAt()));
        return map;
    }

    public static Map<String, Object> topic(TopicMastery mastery) {
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("topic", mastery.getTopic());
        map.put("mastery", mastery.getMastery());
        map.put("interactions", mastery.getInteractions());
        return map;
    }

    public static Map<String, Object> aiStatus(boolean live, String model, String provider) {
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("mode", live ? "live" : "demo");
        map.put("model", model);
        map.put("provider", provider);
        map.put("label", live ? "AI 在线" : "本地演示模式");
        return map;
    }
}
