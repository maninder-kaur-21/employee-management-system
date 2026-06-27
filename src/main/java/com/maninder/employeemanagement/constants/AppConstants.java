package com.maninder.employeemanagement.constants;

import java.math.BigDecimal;

public final class AppConstants {
    private AppConstants() {
        // Prevent instantiation
    }

    public static final BigDecimal MAX_SALARY = new BigDecimal("99999999.99");
    public static final int SALARY_PRECISION = 10;
    public static final int SALARY_SCALE = 2;
}
