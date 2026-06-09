// -*- coding: utf-8 -*-
package com.scenic.ticket.enums;

import com.scenic.ticket.common.BusinessException;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public final class OrderStateMachine {

    private static final Map<OrderStatus, Set<OrderStatus>> TRANSITIONS = new HashMap<>();

    static {
        TRANSITIONS.put(OrderStatus.PENDING, EnumSet.of(OrderStatus.PAID, OrderStatus.CANCELLED));
        TRANSITIONS.put(OrderStatus.PAID, EnumSet.of(OrderStatus.REFUNDED, OrderStatus.USED));
        TRANSITIONS.put(OrderStatus.CANCELLED, EnumSet.noneOf(OrderStatus.class));
        TRANSITIONS.put(OrderStatus.REFUNDED, EnumSet.noneOf(OrderStatus.class));
        TRANSITIONS.put(OrderStatus.USED, EnumSet.noneOf(OrderStatus.class));
    }

    private OrderStateMachine() {
    }

    public static void assertTransition(OrderStatus currentStatus, OrderStatus targetStatus) {
        Set<OrderStatus> allowed = TRANSITIONS.get(currentStatus);
        if (allowed == null || !allowed.contains(targetStatus)) {
            throw new BusinessException(
                    String.format("订单状态不允许此操作，当前状态: %s，无法变更为: %s",
                            currentStatus.getDescription(), targetStatus.getDescription())
            );
        }
    }

    public static void assertCanPay(OrderStatus currentStatus) {
        assertTransition(currentStatus, OrderStatus.PAID);
    }

    public static void assertCanCancel(OrderStatus currentStatus) {
        assertTransition(currentStatus, OrderStatus.CANCELLED);
    }

    public static void assertCanRefund(OrderStatus currentStatus, boolean hasCheckedIn) {
        assertTransition(currentStatus, OrderStatus.REFUNDED);
        if (hasCheckedIn) {
            throw new BusinessException("订单已检票入园，无法退款");
        }
    }

    public static void assertCanCheckIn(OrderStatus currentStatus) {
        if (currentStatus != OrderStatus.PAID) {
            throw new BusinessException("订单未支付或已使用，当前状态: " + currentStatus.getDescription());
        }
    }
}
