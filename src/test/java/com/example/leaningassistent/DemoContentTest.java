package com.example.leaningassistent;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.example.leaningassistent.ai.DemoContent;
import com.example.leaningassistent.domain.QuizQuestion;
import com.example.leaningassistent.domain.StudyPlan;

class DemoContentTest {

    @Test
    void planAlwaysHasRequestedWeeksAndActionableSteps() {
        StudyPlan plan = DemoContent.plan("掌握 Java 并发", "intermediate", 6, 7);

        assertThat(plan.milestones()).hasSize(7);
        assertThat(plan.milestones()).allSatisfy(milestone -> {
            assertThat(milestone.outcomes()).isNotEmpty();
            assertThat(milestone.practice()).isNotEmpty();
        });
        assertThat(plan.tips()).isNotEmpty();
    }

    @Test
    void quizBankHasUsableQuestionsForKnownTopics() {
        List<QuizQuestion> questions = DemoContent.quiz("Java 集合", "medium", 5);

        assertThat(questions).hasSize(5);
        assertThat(questions).allSatisfy(question -> {
            assertThat(question.options()).hasSize(4);
            assertThat(question.answerIndex()).isBetween(0, 3);
            assertThat(question.explanation()).isNotBlank();
        });
    }
}
