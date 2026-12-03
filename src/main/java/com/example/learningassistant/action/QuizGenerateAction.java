package com.example.learningassistant.action;

import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.example.learningassistant.domain.QuizSet;
import com.example.learningassistant.service.ApiView;
import com.example.learningassistant.service.QuizService;
import com.example.learningassistant.web.TimeSupport;
import com.fasterxml.jackson.databind.ObjectMapper;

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
            int count = body.getCount() == null ? 5 : body.getCount();
            QuizSet set = quizService.generate(body.getTopic(), body.getDifficulty(), count);
            return ApiView.quizForClient(set, time);
        });
    }

    /** 出题请求体。 */
    public static class QuizRequest {

        private String topic;
        private String difficulty;
        private Integer count;

        public String getTopic() {
            return topic;
        }

        public void setTopic(String topic) {
            this.topic = topic;
        }

        public String getDifficulty() {
            return difficulty;
        }

        public void setDifficulty(String difficulty) {
            this.difficulty = difficulty;
        }

        public Integer getCount() {
            return count;
        }

        public void setCount(Integer count) {
            this.count = count;
        }
    }
}
