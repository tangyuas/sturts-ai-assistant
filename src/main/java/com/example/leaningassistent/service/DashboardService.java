package com.example.leaningassistent.service;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.example.leaningassistent.ai.AiClient;
import com.example.leaningassistent.domain.ActivityItem;
import com.example.leaningassistent.domain.TopicMastery;
import com.example.leaningassistent.repository.PlanRepository;
import com.example.leaningassistent.repository.ProgressRepository;
import com.example.leaningassistent.repository.QuizRepository;
import com.example.leaningassistent.repository.SessionRepository;
import com.example.leaningassistent.web.TimeSupport;

@Service
public class DashboardService {

    private final ProgressRepository progress;
    private final QuizRepository quizzes;
    private final SessionRepository sessions;
    private final PlanRepository plans;
    private final ChatService chatService;
    private final AiClient ai;
    private final TimeSupport time;

    public DashboardService(ProgressRepository progress, QuizRepository quizzes, SessionRepository sessions,
                            PlanRepository plans, ChatService chatService, AiClient ai, TimeSupport time) {
        this.progress = progress;
        this.quizzes = quizzes;
        this.sessions = sessions;
        this.plans = plans;
        this.chatService = chatService;
        this.ai = ai;
        this.time = time;
    }

    public Map<String, Object> bootstrap() {
        Map<String, Object> data = dashboard();
        data.put("sessions", chatService.recentSessions(8));
        data.put("ai", ApiView.aiStatus(ai.isLive(), ai.model(), ai.providerName()));
        data.put("generatedAt", time.iso(time.now()));
        return data;
    }

    public Map<String, Object> dashboard() {
        LocalDate today = time.today();
        LocalDate weekStartDate = today.minusDays(6);
        long weekStart = atStartOfDay(weekStartDate);
        List<ActivityItem> weekEvents = progress.eventsSince(weekStart);

        Map<LocalDate, Integer> minutesByDay = new HashMap<>();
        for (ActivityItem event : weekEvents) {
            LocalDate date = Instant.ofEpochMilli(event.createdAt()).atZone(time.zone()).toLocalDate();
            minutesByDay.merge(date, event.minutes(), Integer::sum);
        }

        List<Map<String, Object>> weekly = new ArrayList<>();
        int weekMinutes = 0;
        for (int i = 0; i < 7; i++) {
            LocalDate date = weekStartDate.plusDays(i);
            int minutes = minutesByDay.getOrDefault(date, 0);
            weekMinutes += minutes;
            Map<String, Object> point = new LinkedHashMap<>();
            point.put("date", date.toString());
            point.put("label", dayLabel(date.getDayOfWeek()));
            point.put("minutes", minutes);
            point.put("today", date.equals(today));
            weekly.add(point);
        }

        int todayMinutes = minutesByDay.getOrDefault(today, 0);
        int streak = streak(today);
        QuizRepository.Accuracy accuracy = quizzes.accuracy();
        List<TopicMastery> topTopics = quizzes.topTopics(5);

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("streakDays", streak);
        stats.put("todayMinutes", todayMinutes);
        stats.put("weekMinutes", weekMinutes);
        stats.put("totalMinutes", progress.totalMinutes());
        stats.put("sessions", sessions.count());
        stats.put("quizAccuracy", accuracy.percent());
        stats.put("quizCorrect", accuracy.correct());
        stats.put("quizTotal", accuracy.total());
        stats.put("topicsTracked", quizzes.topicCount());
        stats.put("planCount", plans.count());

        List<Map<String, Object>> topics = topTopics.stream().map(ApiView::topic).toList();
        List<Map<String, Object>> activity = progress.recentEvents(8).stream()
                .map(item -> ApiView.activity(item, time))
                .toList();
        List<Map<String, Object>> recentPlans = plans.recent(3).stream()
                .map(plan -> ApiView.plan(plan, time))
                .toList();

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("stats", stats);
        data.put("weekly", weekly);
        data.put("topics", topics);
        data.put("activity", activity);
        data.put("plans", recentPlans);
        return data;
    }

    private int streak(LocalDate today) {
        long from = atStartOfDay(today.minusDays(365));
        Set<LocalDate> activeDays = new HashSet<>();
        for (ActivityItem event : progress.eventsSince(from)) {
            activeDays.add(Instant.ofEpochMilli(event.createdAt()).atZone(time.zone()).toLocalDate());
        }
        if (activeDays.isEmpty()) {
            return 0;
        }

        LocalDate cursor = activeDays.contains(today) ? today : today.minusDays(1);
        int streak = 0;
        while (activeDays.contains(cursor)) {
            streak++;
            cursor = cursor.minusDays(1);
        }
        return streak;
    }

    private long atStartOfDay(LocalDate date) {
        return date.atStartOfDay(time.zone()).toInstant().toEpochMilli();
    }

    private static String dayLabel(DayOfWeek day) {
        return switch (day) {
            case MONDAY -> "周一";
            case TUESDAY -> "周二";
            case WEDNESDAY -> "周三";
            case THURSDAY -> "周四";
            case FRIDAY -> "周五";
            case SATURDAY -> "周六";
            case SUNDAY -> "周日";
        };
    }
}
