package com.activity.activity.enums;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

public enum PaymentStatus {
    PENDING,
    PROCESSING,
    PAID,
    FAILED,
    CANCELLED,
    REFUNDED,
    EXPIRED;

    private static final Map<PaymentStatus, Set<PaymentStatus>> TRANSITIONS = new EnumMap<>(PaymentStatus.class);

    static {
            TRANSITIONS.put(PENDING, EnumSet.of(PROCESSING, CANCELLED));
            TRANSITIONS.put(PROCESSING, EnumSet.of(PAID, FAILED, CANCELLED));
            TRANSITIONS.put(PAID, EnumSet.of(REFUNDED));
            TRANSITIONS.put(FAILED, EnumSet.of(PENDING));
            TRANSITIONS.put(CANCELLED, EnumSet.noneOf(PaymentStatus.class));
            TRANSITIONS.put(REFUNDED, EnumSet.noneOf(PaymentStatus.class));
            TRANSITIONS.put(EXPIRED, EnumSet.noneOf(PaymentStatus.class));
        }

        public boolean canTransitionTo (PaymentStatus target){
            return TRANSITIONS.getOrDefault(this, Set.of()).contains(target);
        }
}
