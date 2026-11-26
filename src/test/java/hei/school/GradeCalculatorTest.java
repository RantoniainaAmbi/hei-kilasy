package hei.school;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

class GradeCalculatorTest {

    private static final LocalDate DEADLINE = LocalDate.of(2026, 11, 10);

    private static BigDecimal grade(double raw, double max, LocalDateTime submittedAt) {
        return GradeCalculator.penalizedGrade(BigDecimal.valueOf(raw), BigDecimal.valueOf(max), DEADLINE, submittedAt);
    }

    @Test
    void onTimeIsNotPenalized() {
        BigDecimal grade = grade(16, 20, LocalDateTime.of(2026, 11, 9, 18, 0));
        assertEquals(0, grade.compareTo(new BigDecimal("16.0")));
    }

    @Test
    void twoHoursLateCountsAsOneStartedDay() {
        // 2 hours after the deadline day -> 1 started day -> -10%
        BigDecimal grade = grade(16, 20, LocalDateTime.of(2026, 11, 11, 1, 59));
        assertEquals(0, grade.compareTo(new BigDecimal("14.4")));
    }

    @Test
    void threeDaysLateAppliesThirtyPercent() {
        BigDecimal grade = grade(16, 20, LocalDateTime.of(2026, 11, 13, 10, 0));
        assertEquals(0, grade.compareTo(new BigDecimal("11.2")));
    }

    @Test
    void eightDaysLateIsCappedAtFiftyPercent() {
        BigDecimal grade = grade(16, 20, LocalDateTime.of(2026, 11, 18, 15, 0));
        assertEquals(0, grade.compareTo(new BigDecimal("8.0")));
    }

    @Test
    void submissionOnDeadlineDayIsOnTime() {
        BigDecimal grade = grade(16, 20, LocalDateTime.of(2026, 11, 10, 23, 30));
        assertEquals(0, grade.compareTo(new BigDecimal("16.0")));
    }

    @Test
    void gradeIsNeverNegative() {
        BigDecimal grade = grade(0, 20, LocalDateTime.of(2026, 11, 30, 10, 0));
        assertTrue(grade.signum() >= 0);
        assertEquals(0, grade.compareTo(BigDecimal.ZERO));
    }

    @Test
    void usesExerciseScale() {
        // 8.5 / 10 -> 17/20 on time
        BigDecimal grade = grade(8.5, 10, LocalDateTime.of(2026, 11, 9, 20, 15));
        assertEquals(0, grade.compareTo(new BigDecimal("17.0")));
    }

    @Test
    void roundsHalfUpToOneDecimal() {
        // 13.75 / 20 -> 13.8 (HALF_UP)
        BigDecimal grade = grade(13.75, 20, LocalDateTime.of(2026, 11, 9, 8, 0));
        assertEquals(0, grade.compareTo(new BigDecimal("13.8")));
    }

    @Test
    void daysLateIsZeroForEarlySubmission() {
        assertEquals(0, GradeCalculator.daysLate(DEADLINE, LocalDateTime.of(2026, 11, 1, 8, 0)));
    }

    @Test
    void daysLateCountsStartedDays() {
        assertEquals(1, GradeCalculator.daysLate(DEADLINE, LocalDateTime.of(2026, 11, 11, 1, 0)));
        assertEquals(3, GradeCalculator.daysLate(DEADLINE, LocalDateTime.of(2026, 11, 13, 23, 59)));
    }
}