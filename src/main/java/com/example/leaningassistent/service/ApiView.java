package com.example.leaningassistent.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.example.leaningassistent.domain.ActivityItem;
import com.example.leaningassistent.domain.ChatMessage;
import com.example.leaningassistent.domain.ChatReply;
import com.example.leaningassistent.domain.Milestone;
import com.example.leaningassistent.domain.QuestionReview;
import com.example.leaningassistent.domain.QuizQuestion;
import com.example.leaningassistent.domain.QuizResult;
import com.example.leaningassistent.domain.QuizSet;
import com.example.leaningassistent.domain.SessionSummary;
import com.example.leaningassistent.domain.StudyPlan;
import com.example.leaningassistent.domain.TopicMastery;
import com.example.leaningassistent.web.TimeSupport;

/**
 * 领域对象 → API Map。显式输出字段，避免把答案、提示词等内部数据漏给前端。
 */
public final class ApiView {

    private ApiView() {
    }

    public static Map<String, Object> chatReply(ChatReply reply, TimeSupport time) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("sessionId", reply.sessionId());
        map.put("sessionTitle", reply.sessionTitle());
        map.put("mode", reply.mode());
        map.put("reply", reply.reply());
        map.put("followUps", reply.followUps());
        map.put("degraded", reply.degraded());
        map.put("createdAt", reply.createdAt());
        map.put("createdAtIso", time.iso(reply.createdAt()));
        return map;
    }

    public static Map<String, Object> message(ChatMessage message, TimeSupport time) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", message.id());
        map.put("role", message.role());
        map.put("content", message.content());
        map.put("createdAt", message.createdAt());
        map.put("createdAtIso", time.iso(message.createdAt()));
        return map;
    }

    public static Map<String, Object> sessionSummary(SessionSummary session, TimeSupport time) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", session.id());
        map.put("title", session.title());
        map.put("mode", session.mode());
        map.put("preview", session.preview());
        map.put("updatedAt", session.updatedAt());
        map.put("updatedAtIso", time.iso(session.updatedAt()));
        return map;
    }

    public static Map<String, Object> plan(StudyPlan plan, TimeSupport time) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", plan.id());
        map.put("goal", plan.goal());
        map.put("level", plan.level());
        map.put("weeklyHours", plan.weeklyHours());
        map.put("weeks", plan.weeks());
        map.put("overview", plan.overview());
        List<Map<String, Object>> milestones = new ArrayList<>();
        for (Milestone milestone : plan.milestones()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("week", milestone.week());
            item.put("title", milestone.title());
            item.put("focus", milestone.focus());
            item.put("outcomes", milestone.outcomes());
            item.put("practice", milestone.practice());
            milestones.add(item);
        }
        map.put("milestones", milestones);
        map.put("tips", plan.tips());
        map.put("source", plan.source());
        map.put("createdAt", plan.createdAt());
        map.put("createdAtIso", time.iso(plan.createdAt()));
        return map;
    }

    public static Map<String, Object> quizForClient(QuizSet set, TimeSupport time) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", set.id());
        map.put("topic", set.topic());
        map.put("difficulty", set.difficulty());
        map.put("count", set.questions().size());
        List<Map<String, Object>> questions = new ArrayList<>();
        for (int i = 0; i < set.questions().size(); i++) {
            QuizQuestion question = set.questions().get(i);
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("index", i);
            item.put("question", question.question());
            item.put("options", question.options());
            questions.add(item);
        }
        map.put("questions", questions);
        map.put("createdAt", set.createdAt());
        map.put("createdAtIso", time.iso(set.createdAt()));
        return map;
    }

    public static Map<String, Object> quizResult(QuizResult result, TimeSupport time) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", result.id());
        map.put("topic", result.topic());
        map.put("difficulty", result.difficulty());
        map.put("total", result.total());
        map.put("correct", result.correct());
        map.put("score", result.score());
        List<Map<String, Object>> reviews = new ArrayList<>();
        for (QuestionReview review : result.reviews()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("index", review.index());
            item.put("question", review.question());
            item.put("options", review.options());
            item.put("selectedIndex", review.selectedIndex());
            item.put("correctIndex", review.correctIndex());
            item.put("correct", review.correct());
            item.put("explanation", review.explanation());
            reviews.add(item);
        }
        map.put("reviews", reviews);
        map.put("createdAt", result.createdAt());
        map.put("createdAtIso", time.iso(result.createdAt()));
        return map;
    }

    public static Map<String, Object> activity(ActivityItem item, TimeSupport time) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("kind", item.kind());
        map.put("topic", item.topic());
        map.put("minutes", item.minutes());
        map.put("createdAt", item.createdAt());
        map.put("createdAtIso", time.iso(item.createdAt()));
        return map;
    }

    public static Map<String, Object> topic(TopicMastery mastery) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("topic", mastery.topic());
        map.put("mastery", mastery.mastery());
        map.put("interactions", mastery.interactions());
        return map;
    }

    public static Map<String, Object> aiStatus(boolean live, String model, String provider) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("mode", live ? "live" : "demo");
        map.put("model", model);
        map.put("provider", provider);
        map.put("label", live ? "AI 在线" : "本地演示模式");
        return map;
    }
}
