package com.project.utils;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;


public final class MoneyUtils {

    private static final NumberFormat FORMAT =
            NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN"));

    private MoneyUtils() {}

    public static String vnd(BigDecimal amount) {
        long value = amount == null ? 0 : amount.longValue();
        return FORMAT.format(value) + " ₫";
    }
}
