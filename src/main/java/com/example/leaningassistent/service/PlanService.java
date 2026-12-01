package com.example.leaningassistent.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.example.leaningassistent.ai.AiClient;
import com.example.leaningassistent.ai.DemoContent;
import com.example.leaningassistent.ai.PromptLibrary;
import com.example.leaningassistent.domain.Milestone;
import com.example.leaningassistent.domain.StudyPlan;
import com.example.leaningassistent.repository.PlanRepository;
import com.example.leaningassistent.repository.ProgressRepository;
import com.example.leaningassistent.web.ApiException;
import com.example.leaningassistent.web.TimeSupport;

import tools.jackson.databind.ObjectMapper;

@Service
public class PlanService {

    private static final Logger log = LoggerFactory.getLogger(PlanService.class);
    private static final Set<String> LEVELS = Set.of("beginner", "basic", "intermediate", "advanced");

    private final AiClient ai;
    private final PlanRepository plans;
    private final ProgressRepository progress;
    private final TimeSupport time;
    private final ObjectMapper json;

    public PlanService(AiClient ai, PlanRepository plans, ProgressRepository progress, TimeSupport time,
                       ObjectMapper json) {
        this.ai = ai;
        this.plans = plans;
        this.progress = progress;
        this.time = time;
        this.json = json;
    }

    public StudyPlan generate(String rawGoal, String rawLevel, int weeklyHours, int weeks) {
        String goal = rawGoal == null ? "" : rawGoal.trim();
        if (goal.isBlank()) {
            throw ApiException.badRequest("先写下你想在几周内学会什么。");
        }
        if (goal.length() > 120) {
            throw ApiException.badRequest("目标请控制在 120 字以内。");
        }
        if (weeklyHours < 1 || weeklyHours > 40) {
            throw ApiException.badRequest("每周学习时间需要在 1-40 小时之间。");
        }
        if (weeks < 1 || weeks > 12) {
            throw ApiException.badRequest("计划周期需要在 1-12 周之间。");
        }
        String level = normalizeLevel(rawLevel);

        StudyPlan plan = null;
        if (ai.isLive()) {
            try {
                plan = fromAi(goal, level, weeklyHours, weeks);
            } catch (RuntimeException ex) {
                log.warn("AI 学习计划生成失败，使用本地模板: {}", ex.getMessage());
            }
        }
        if (plan == null) {
            plan = DemoContent.plan(goal, level, weeklyHours, weeks);
        }

        plans.save(plan);
        progress.addEvent("plan", goal, 15, time.now());
        return plan;
    }

    public List<StudyPlan> recent(int limit) {
        return plans.recent(limit);
    }

    private StudyPlan fromAi(String goal, String level, int weeklyHours, int weeks) {
        String raw = ai.completeJson(PromptLibrary.planSystem(),
                PromptLibrary.planUser(goal, level, weeklyHours, weeks));
        PlanDraft draft = json.readValue(extractJsonObject(raw), PlanDraft.class);
        if (draft == null || draft.milestones() == null || draft.milestones().size() != weeks) {
            throw new IllegalArgumentException("AI 返回的周数与请求不一致");
        }

        List<Milestone> milestones = new ArrayList<>();
        for (int i = 0; i < weeks; i++) {
            Milestone item = draft.milestones().get(i);
            if (item == null || blank(item.title()) || blank(item.focus())) {
                throw new IllegalArgumentException("AI 返回了空的学习阶段");
            }
            List<String> outcomes = cleanList(item.outcomes(), 3);
            List<String> practice = cleanList(item.practice(), 3);
            if (outcomes.isEmpty() || practice.isEmpty()) {
                throw new IllegalArgumentException("AI 返回的阶段缺少验收或练习");
            }
            milestones.add(new Milestone(i + 1, item.title().trim(), item.focus().trim(), outcomes, practice));
        }

        List<String> tips = cleanList(draft.tips(), 4);
        if (tips.isEmpty()) {
            tips = List.of("每天先主动回忆，再看资料。", "每周留一次复盘，只整理错题和卡点。");
        }
        String overview = blank(draft.overview())
                ? "为「" + goal + "」设计的 " + weeks + " 周学习路线。"
                : draft.overview().trim();

        return new StudyPlan(
                UUID.randomUUID().toString(),
                goal,
                level,
                weeklyHours,
                weeks,
                overview,
                milestones,
                tips,
                "ai",
                time.now()
        );
    }

    private static List<String> cleanList(List<String> input, int limit) {
        if (input == null) {
            return List.of();
        }
        return input.stream()
                .filter(value -> !blank(value))
                .map(String::trim)
                .limit(limit)
                .toList();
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

    private static String normalizeLevel(String level) {
        String normalized = level == null ? "beginner" : level.toLowerCase(Locale.ROOT);
        return LEVELS.contains(normalized) ? normalized : "beginner";
    }

    private static boolean blank(String value) {
        return value == null || value.isBlank();
    }

    private record PlanDraft(String overview, List<Milestone> milestones, List<String> tips) {
    }
}
