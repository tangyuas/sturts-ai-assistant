package com.example.learningassistant.service;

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
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.example.learningassistant.ai.AiClient;
import com.example.learningassistant.domain.ActivityItem;
import com.example.learningassistant.domain.TopicMastery;
import com.example.learningassistant.repository.PlanRepository;
import com.example.learningassistant.repository.ProgressRepository;
import com.example.learningassistant.repository.QuizRepository;
import com.example.learningassistant.repository.SessionRepository;
import com.example.learningassistant.web.TimeSupport;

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
        data.put("ai", ApiView.aiStatus(ai.isLive(), ai.getModel(), ai.getProviderName()));
        data.put("generatedAt", time.iso(time.now()));
        return data;
    }

    public Map<String, Object> dashboard() {
        LocalDate today = time.today();
        LocalDate weekStartDate = today.minusDays(6);
        long weekStart = atStartOfDay(weekStartDate);
        List<ActivityItem> weekEvents = progress.eventsSince(weekStart);

        Map<LocalDate, Integer> minutesByDay = new HashMap<LocalDate, Integer>();
        for (ActivityItem event : weekEvents) {
            LocalDate date = Instant.ofEpochMilli(event.getCreatedAt()).atZone(time.getZone()).toLocalDate();
            Integer current = minutesByDay.get(date);
            minutesByDay.put(date, (current == null ? 0 : current) + event.getMinutes());
        }

        List<Map<String, Object>> weekly = new ArrayList<Map<String, Object>>();
        int weekMinutes = 0;
        for (int i = 0; i < 7; i++) {
            LocalDate date = weekStartDate.plusDays(i);
            Integer stored = minutesByDay.get(date);
            int minutes = stored == null ? 0 : stored;
            weekMinutes += minutes;
            Map<String, Object> point = new LinkedHashMap<String, Object>();
            point.put("date", date.toString());
            point.put("label", dayLabel(date.getDayOfWeek()));
            point.put("minutes", minutes);
            point.put("today", date.equals(today));
            weekly.add(point);
        }

        Integer todayStored = minutesByDay.get(today);
        int todayMinutes = todayStored == null ? 0 : todayStored;
        int streak = streak(today);
        QuizRepository.Accuracy accuracy = quizzes.accuracy();
        List<TopicMastery> topTopics = quizzes.topTopics(5);

        Map<String, Object> stats = new LinkedHashMap<String, Object>();
        stats.put("streakDays", streak);
        stats.put("todayMinutes", todayMinutes);
        stats.put("weekMinutes", weekMinutes);
        stats.put("totalMinutes", progress.totalMinutes());
        stats.put("sessions", sessions.count());
        stats.put("quizAccuracy", accuracy.getPercent());
        stats.put("quizCorrect", accuracy.getCorrect());
        stats.put("quizTotal", accuracy.getTotal());
        stats.put("topicsTracked", quizzes.topicCount());
        stats.put("planCount", plans.count());

        List<Map<String, Object>> topics = topTopics.stream()
                .map(ApiView::topic)
                .collect(Collectors.toList());
        List<Map<String, Object>> activity = progress.recentEvents(8).stream()
                .map(item -> ApiView.activity(item, time))
                .collect(Collectors.toList());
        List<Map<String, Object>> recentPlans = plans.recent(3).stream()
                .map(plan -> ApiView.plan(plan, time))
                .collect(Collectors.toList());

        Map<String, Object> data = new LinkedHashMap<String, Object>();
        data.put("stats", stats);
        data.put("weekly", weekly);
        data.put("topics", topics);
        data.put("activity", activity);
        data.put("plans", recentPlans);
        return data;
    }

    private int streak(LocalDate today) {
        long from = atStartOfDay(today.minusDays(365));
        Set<LocalDate> activeDays = new HashSet<LocalDate>();
        for (ActivityItem event : progress.eventsSince(from)) {
            activeDays.add(Instant.ofEpochMilli(event.getCreatedAt()).atZone(time.getZone()).toLocalDate());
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
        return date.atStartOfDay(time.getZone()).toInstant().toEpochMilli();
    }

    private static String dayLabel(DayOfWeek day) {
        switch (day) {
            case MONDAY:
                return "周一";
            case TUESDAY:
                return "周二";
            case WEDNESDAY:
                return "周三";
            case THURSDAY:
                return "周四";
            case FRIDAY:
                return "周五";
            case SATURDAY:
                return "周六";
            case SUNDAY:
                return "周日";
            default:
                return "";
        }
    }
}
