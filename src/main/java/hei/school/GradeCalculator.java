package hei.school;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public final class GradeCalculator {

    private static final BigDecimal TWENTY = new BigDecimal("20");
    private static final BigDecimal TEN_PERCENT = new BigDecimal("0.10");
    private static final int MAX_PENALIZED_DAYS = 5;

    private GradeCalculator() {
    }

    public static long daysLate(LocalDate deadline, LocalDateTime submittedAt) {
        if (deadline == null) {
            return 0;
        }
        long days = ChronoUnit.DAYS.between(deadline, submittedAt.toLocalDate());
        return Math.max(0, days);
    }

    public static BigDecimal penalizedGrade(BigDecimal raw, BigDecimal max, LocalDate deadline, LocalDateTime submittedAt) {
        BigDecimal rawGrade = raw.multiply(TWENTY).divide(max, 1, RoundingMode.HALF_UP);
        long days = (deadline == null) ? 0 : Math.min(daysLate(deadline, submittedAt), MAX_PENALIZED_DAYS);
        BigDecimal penalty = TEN_PERCENT.multiply(new BigDecimal(days));
        BigDecimal grade = rawGrade.multiply(BigDecimal.ONE.subtract(penalty));
        if (grade.signum() < 0) {
            grade = BigDecimal.ZERO;
        }
        return grade.setScale(1, RoundingMode.HALF_UP);
    }
}
