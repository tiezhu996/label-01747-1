// -*- coding: utf-8 -*-
package com.scenic.ticket.common;

import lombok.Getter;

/**
 * 订单状态枚举
 */
@Getter
public enum OrderStatus {

    PENDING("PENDING", "待支付"),
    PAID("PAID", "已支付"),
    CANCELLED("CANCELLED", "已取消"),
    REFUNDED("REFUNDED", "已退款"),
    USED("USED", "已使用");

    private final String code;
    private final String description;

    OrderStatus(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public static OrderStatus fromCode(String code) {
        for (OrderStatus status : values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("未知的订单状态: " + code);
    }

    public boolean isPayable() {
        return this == PENDING;
    }

    public boolean isCancellable() {
        return this == PENDING;
    }

    public boolean isRefundable() {
        return this == PAID;
    }

    public boolean isCheckinable() {
        return this == PAID;
    }
}
