package com.scenic.ticket.common;

public enum OrderStatus {

    PENDING("待支付", "warning"),
    PAID("已支付", "success"),
    CANCELLED("已取消", "info"),
    REFUNDED("已退款", "danger"),
    USED("已使用", "primary");

    private final String label;
    private final String tagType;

    OrderStatus(String label, String tagType) {
        this.label = label;
        this.tagType = tagType;
    }

    public String getLabel() {
        return label;
    }

    public String getTagType() {
        return tagType;
    }

    public static OrderStatus fromValue(String value) {
        if (value == null) {
            throw new BusinessException("订单状态不能为空");
        }
        for (OrderStatus status : values()) {
            if (status.name().equals(value)) {
                return status;
            }
        }
        throw new BusinessException("未知的订单状态: " + value);
    }
}
