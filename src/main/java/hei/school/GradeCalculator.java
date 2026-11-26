package hei.school;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * Single source of truth for the penalized grade.
 *
 * <p>Late submissions lose 10% of the grade per started day of delay, capped at 50%.
 * The penalized grade is identical everywhere it is displayed (grading, transcript, CSV export).
 */
public final class GradeCalculator {

    private static final BigDecimal TWENTY = new BigDecimal("20");
    private static final BigDecimal TEN_PERCENT = new BigDecimal("0.10");
    private static final int MAX_PENALIZED_DAYS = 5;

    private GradeCalculator() {
    }

    /**
     * Number of started days of delay: difference in calendar days between the deadline
     * and the submission date. A submission on time (or before) returns 0.
     */
    public static long daysLate(LocalDate deadline, LocalDateTime submittedAt) {
        long days = ChronoUnit.DAYS.between(deadline, submittedAt.toLocalDate());
        return Math.max(0, days);
    }

    /**
     * Penalized grade out of 20, rounded to 1 decimal (HALF_UP), never negative.
     */
    public static BigDecimal penalizedGrade(BigDecimal raw, BigDecimal max, LocalDate deadline, LocalDateTime submittedAt) {
        BigDecimal rawGrade = raw.multiply(TWENTY).divide(max, 1, RoundingMode.HALF_UP);
        long days = Math.min(daysLate(deadline, submittedAt), MAX_PENALIZED_DAYS);
        BigDecimal penalty = TEN_PERCENT.multiply(new BigDecimal(days));
        BigDecimal grade = rawGrade.multiply(BigDecimal.ONE.subtract(penalty));
        if (grade.signum() < 0) {
            grade = BigDecimal.ZERO;
        }
        return grade.setScale(1, RoundingMode.HALF_UP);
    }
}