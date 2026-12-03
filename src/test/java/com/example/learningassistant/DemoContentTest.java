package com.example.learningassistant;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.example.learningassistant.ai.DemoContent;
import com.example.learningassistant.domain.QuizQuestion;
import com.example.learningassistant.domain.StudyPlan;

class DemoContentTest {

    @Test
    void planAlwaysHasRequestedWeeksAndActionableSteps() {
        StudyPlan plan = DemoContent.plan("掌握 Java 并发", "intermediate", 6, 7);

        assertThat(plan.getMilestones()).hasSize(7);
        assertThat(plan.getMilestones()).allSatisfy(milestone -> {
            assertThat(milestone.getOutcomes()).isNotEmpty();
            assertThat(milestone.getPractice()).isNotEmpty();
        });
        assertThat(plan.getTips()).isNotEmpty();
        assertThat(plan.getSource()).isEqualTo("demo");
    }

    @Test
    void quizBankHasUsableQuestionsForKnownTopics() {
        List<QuizQuestion> questions = DemoContent.quiz("Java 集合", "medium", 5);

        assertThat(questions).hasSize(5);
        assertThat(questions).allSatisfy(question -> {
            assertThat(question.getOptions()).hasSize(4);
            assertThat(question.getAnswerIndex()).isBetween(0, 3);
            assertThat(question.getExplanation()).isNotBlank();
        });
    }
}
