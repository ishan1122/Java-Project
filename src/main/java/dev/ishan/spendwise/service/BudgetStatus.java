package dev.ishan.spendwise.service;
import java.math.BigDecimal;
public record BudgetStatus(String category, BigDecimal limit, BigDecimal spent, BigDecimal remaining, boolean overBudget) {
    public int usagePercent() {
        return limit.signum() == 0 ? 0 : spent.multiply(BigDecimal.valueOf(100))
                .divide(limit, 0, java.math.RoundingMode.HALF_UP).intValue();
    }
}
