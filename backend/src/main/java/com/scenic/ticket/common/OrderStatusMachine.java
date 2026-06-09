package com.scenic.ticket.common;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

public final class OrderStatusMachine {

    private static final Map<OrderStatus, Set<OrderStatus>> ALLOWED_TRANSITIONS = new EnumMap<>(OrderStatus.class);

    static {
        ALLOWED_TRANSITIONS.put(OrderStatus.PENDING, EnumSet.of(OrderStatus.PAID, OrderStatus.CANCELLED));
        ALLOWED_TRANSITIONS.put(OrderStatus.PAID, EnumSet.of(OrderStatus.USED, OrderStatus.REFUNDED));
        ALLOWED_TRANSITIONS.put(OrderStatus.CANCELLED, EnumSet.noneOf(OrderStatus.class));
        ALLOWED_TRANSITIONS.put(OrderStatus.REFUNDED, EnumSet.noneOf(OrderStatus.class));
        ALLOWED_TRANSITIONS.put(OrderStatus.USED, EnumSet.noneOf(OrderStatus.class));
    }

    private OrderStatusMachine() {
    }

    public static boolean canTransit(OrderStatus from, OrderStatus to) {
        Set<OrderStatus> allowed = ALLOWED_TRANSITIONS.get(from);
        return allowed != null && allowed.contains(to);
    }

    public static void validateTransition(OrderStatus from, OrderStatus to) {
        if (!canTransit(from, to)) {
            throw new BusinessException("订单状态不允许从「" + from.getLabel() + "」变更为「" + to.getLabel() + "」");
        }
    }

    public static void validateRefund(OrderStatus current, boolean hasCheckInRecord) {
        validateTransition(current, OrderStatus.REFUNDED);
        if (hasCheckInRecord) {
            throw new BusinessException("订单已检票入园，无法退款");
        }
    }

    public static void validatePay(OrderStatus current) {
        validateTransition(current, OrderStatus.PAID);
    }

    public static void validateCancel(OrderStatus current) {
        validateTransition(current, OrderStatus.CANCELLED);
    }

    public static void validateCheckIn(OrderStatus current) {
        validateTransition(current, OrderStatus.USED);
    }
}
