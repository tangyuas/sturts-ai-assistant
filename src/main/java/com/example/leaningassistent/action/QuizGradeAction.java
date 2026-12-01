package com.example.leaningassistent.action;

import java.util.List;

import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.example.leaningassistent.domain.QuizResult;
import com.example.leaningassistent.service.ApiView;
import com.example.leaningassistent.service.QuizService;
import com.example.leaningassistent.web.TimeSupport;

import tools.jackson.databind.ObjectMapper;

@Component("quizGradeAction")
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class QuizGradeAction extends BaseApiAction {

    private final QuizService quizService;
    private final TimeSupport time;

    public QuizGradeAction(ObjectMapper json, QuizService quizService, TimeSupport time) {
        super(json);
        this.quizService = quizService;
        this.time = time;
    }

    @Override
    public String execute() {
        return run(() -> {
            GradeRequest body = body(GradeRequest.class);
            QuizResult result = quizService.grade(body.quizId(), body.answers());
            return ApiView.quizResult(result, time);
        });
    }

    public record GradeRequest(String quizId, List<Integer> answers) {
    }
}
