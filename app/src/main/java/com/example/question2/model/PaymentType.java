package com.example.question2.model;

import android.content.Context;

import com.example.question2.R;

import java.util.ArrayList;
import java.util.List;

public enum PaymentType {
    CASH,
    BANK_TRANSFER,
    CREDIT_CARD;

    public static List<String> getAvailableDisplayNames(Context context, List<PaymentType> existing) {
        List<String> list = new ArrayList<>();

        for (PaymentType type : PaymentType.values()) {
            if (!existing.contains(type)) {
                list.add(type.getDisplayName(context));
            }
        }
        return list;
    }

    public static PaymentType fromDisplayName(Context context, String name) {
        for (PaymentType type : PaymentType.values()) {
            if (type.getDisplayName(context).equals(name)) {
                return type;
            }
        }
        return null;
    }

    public String getDisplayName(Context context) {
        switch (this) {
            case CASH:
                return context.getString(R.string.cash);
            case BANK_TRANSFER:
                return context.getString(R.string.bank_transfer);
            case CREDIT_CARD:
                return context.getString(R.string.credit_card);
        }
        return "";
    }
}
