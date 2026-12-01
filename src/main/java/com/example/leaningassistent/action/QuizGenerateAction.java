package com.example.leaningassistent.action;

import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.example.leaningassistent.domain.QuizSet;
import com.example.leaningassistent.service.ApiView;
import com.example.leaningassistent.service.QuizService;
import com.example.leaningassistent.web.TimeSupport;

import tools.jackson.databind.ObjectMapper;

@Component("quizAction")
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class QuizGenerateAction extends BaseApiAction {

    private final QuizService quizService;
    private final TimeSupport time;

    public QuizGenerateAction(ObjectMapper json, QuizService quizService, TimeSupport time) {
        super(json);
        this.quizService = quizService;
        this.time = time;
    }

    @Override
    public String execute() {
        return run(() -> {
            QuizRequest body = body(QuizRequest.class);
            QuizSet set = quizService.generate(
                    body.topic(),
                    body.difficulty(),
                    body.count() == null ? 5 : body.count()
            );
            return ApiView.quizForClient(set, time);
        });
    }

    public record QuizRequest(String topic, String difficulty, Integer count) {
    }
}
