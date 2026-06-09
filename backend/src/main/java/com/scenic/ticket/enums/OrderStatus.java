// -*- coding: utf-8 -*-
package com.scenic.ticket.enums;

import com.scenic.ticket.common.BusinessException;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * 订单状态枚举 + 状态机
 *
 * <pre>
 *   PENDING ──pay──▶ PAID ──checkIn──▶ USED
 *      │              │
 *      │cancel        │refund
 *      ▼              ▼
 *  CANCELLED       REFUNDED
 * </pre>
 *
 * 状态流转规则统一收拢于此，避免在售票/检票/退款等多处散落维护。
 */
public enum OrderStatus {

    /** 待支付 */
    PENDING,
    /** 已支付 */
    PAID,
    /** 已取消 */
    CANCELLED,
    /** 已退款 */
    REFUNDED,
    /** 已使用（已检票入园） */
    USED;

    /**
     * 状态流转动作
     */
    public enum Action {
        PAY, CANCEL, REFUND, CHECK_IN
    }

    /**
     * 允许的状态流转表
     */
    private static final Map<Action, Set<OrderStatus>> ALLOWED_FROM = Map.of(
            Action.PAY, EnumSet.of(PENDING),
            Action.CANCEL, EnumSet.of(PENDING),
            Action.REFUND, EnumSet.of(PAID),
            Action.CHECK_IN, EnumSet.of(PAID)
    );

    /**
     * 流转后的目标状态
     */
    private static final Map<Action, OrderStatus> TARGET_STATUS = Map.of(
            Action.PAY, PAID,
            Action.CANCEL, CANCELLED,
            Action.REFUND, REFUNDED,
            Action.CHECK_IN, USED
    );

    private static final Map<Action, String> ACTION_DESC = Map.of(
            Action.PAY, "支付",
            Action.CANCEL, "取消",
            Action.REFUND, "退款",
            Action.CHECK_IN, "检票入园"
    );

    /**
     * 校验当前状态是否允许执行某动作，否则抛出 BusinessException
     */
    public void ensureCanTransit(Action action) {
        Set<OrderStatus> from = ALLOWED_FROM.get(action);
        if (from == null || !from.contains(this)) {
            throw new BusinessException("订单状态不允许" + ACTION_DESC.get(action) + "，当前状态: " + this.name());
        }
    }

    /**
     * 取动作对应的目标状态
     */
    public static OrderStatus targetOf(Action action) {
        return TARGET_STATUS.get(action);
    }

    /**
     * 字符串安全解析；非法值返回 null
     */
    public static OrderStatus parseOrNull(String value) {
        if (value == null || value.isEmpty()) return null;
        try {
            return OrderStatus.valueOf(value);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
