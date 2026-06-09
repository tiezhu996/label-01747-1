// -*- coding: utf-8 -*-
package com.scenic.ticket.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.scenic.ticket.common.BusinessException;
import com.scenic.ticket.common.CheckInStatus;
import com.scenic.ticket.common.OrderStatus;
import com.scenic.ticket.entity.CheckInRecord;
import com.scenic.ticket.entity.TicketOrder;
import com.scenic.ticket.mapper.CheckInRecordMapper;
import com.scenic.ticket.mapper.TicketOrderMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 订单状态流转管理器
 * 统一管理订单状态的转换规则和校验逻辑
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderStateManager {

    private final TicketOrderMapper orderMapper;
    private final CheckInRecordMapper checkInRecordMapper;

    /**
     * 校验并执行订单支付状态转换
     */
    public void transitionToPaid(TicketOrder order) {
        validateStateTransition(order.getStatus(), OrderStatus.PAID, "支付");
        order.setStatus(OrderStatus.PAID.getCode());
        order.setPaidAt(LocalDateTime.now());
    }

    /**
     * 校验并执行订单取消状态转换
     */
    public void transitionToCancelled(TicketOrder order) {
        validateStateTransition(order.getStatus(), OrderStatus.CANCELLED, "取消");
        order.setStatus(OrderStatus.CANCELLED.getCode());
        order.setCancelledAt(LocalDateTime.now());
    }

    /**
     * 校验并执行订单退款状态转换
     */
    public void transitionToRefunded(TicketOrder order) {
        validateStateTransition(order.getStatus(), OrderStatus.REFUNDED, "退款");
        validateRefundEligibility(order);
        order.setStatus(OrderStatus.REFUNDED.getCode());
        order.setRefundedAt(LocalDateTime.now());
    }

    /**
     * 校验并执行订单已使用状态转换（检票）
     */
    public void transitionToUsed(TicketOrder order) {
        validateStateTransition(order.getStatus(), OrderStatus.USED, "检票");
        order.setStatus(OrderStatus.USED.getCode());
    }

    /**
     * 校验状态转换是否合法
     */
    private void validateStateTransition(String currentStatusStr, OrderStatus targetStatus, String actionName) {
        OrderStatus currentStatus = OrderStatus.fromCode(currentStatusStr);

        boolean valid = switch (targetStatus) {
            case PENDING -> false;
            case PAID -> currentStatus == OrderStatus.PENDING;
            case CANCELLED -> currentStatus == OrderStatus.PENDING;
            case REFUNDED -> currentStatus == OrderStatus.PAID;
            case USED -> currentStatus == OrderStatus.PAID;
        };

        if (!valid) {
            throw new BusinessException(
                String.format("订单状态不允许%s，当前状态: %s", actionName, currentStatus.getDescription())
            );
        }
    }

    /**
     * 校验退款资格
     */
    private void validateRefundEligibility(TicketOrder order) {
        Long checkInCount = checkInRecordMapper.selectCount(
            new LambdaQueryWrapper<CheckInRecord>()
                .eq(CheckInRecord::getOrderId, order.getId())
                .eq(CheckInRecord::getStatus, CheckInStatus.CHECKED_IN.getCode())
        );
        if (checkInCount > 0) {
            throw new BusinessException("该订单已检票入园，无法退款");
        }
    }

    /**
     * 校验订单是否可以支付
     */
    public void validatePayable(TicketOrder order) {
        if (!OrderStatus.fromCode(order.getStatus()).isPayable()) {
            throw new BusinessException("订单状态不允许支付，当前状态: " + OrderStatus.fromCode(order.getStatus()).getDescription());
        }
    }

    /**
     * 校验订单是否可以取消
     */
    public void validateCancellable(TicketOrder order) {
        if (!OrderStatus.fromCode(order.getStatus()).isCancellable()) {
            throw new BusinessException("只能取消待支付的订单");
        }
    }

    /**
     * 校验订单是否可以退款
     */
    public void validateRefundable(TicketOrder order) {
        if (!OrderStatus.fromCode(order.getStatus()).isRefundable()) {
            throw new BusinessException("只能退款已支付的订单");
        }
        validateRefundEligibility(order);
    }

    /**
     * 校验订单是否可以检票
     */
    public void validateCheckinable(TicketOrder order) {
        if (!OrderStatus.fromCode(order.getStatus()).isCheckinable()) {
            throw new BusinessException("订单未支付或已使用，当前状态: " + OrderStatus.fromCode(order.getStatus()).getDescription());
        }
    }
}
