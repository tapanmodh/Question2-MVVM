package com.example.question2.utils;

import java.math.BigDecimal;

public class CleanAmountFormatter {

    public static String format(double value) {
        BigDecimal bd = new BigDecimal(String.valueOf(value));
        bd = bd.stripTrailingZeros();
        return bd.toPlainString();
    }
}