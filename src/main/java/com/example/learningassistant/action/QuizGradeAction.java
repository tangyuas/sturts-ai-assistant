package com.example.learningassistant.action;

import java.util.List;

import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.example.learningassistant.domain.QuizResult;
import com.example.learningassistant.service.ApiView;
import com.example.learningassistant.service.QuizService;
import com.example.learningassistant.web.TimeSupport;
import com.fasterxml.jackson.databind.ObjectMapper;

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
            QuizResult result = quizService.grade(body.getQuizId(), body.getAnswers());
            return ApiView.quizResult(result, time);
        });
    }

    /** 判分请求体。 */
    public static class GradeRequest {

        private String quizId;
        private List<Integer> answers;

        public String getQuizId() {
            return quizId;
        }

        public void setQuizId(String quizId) {
            this.quizId = quizId;
        }

        public List<Integer> getAnswers() {
            return answers;
        }

        public void setAnswers(List<Integer> answers) {
            this.answers = answers;
        }
    }
}
