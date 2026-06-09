package com.scenic.ticket.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.scenic.ticket.common.BusinessException;
import com.scenic.ticket.common.CheckInStatus;
import com.scenic.ticket.common.OrderStatus;
import com.scenic.ticket.common.OrderStatusMachine;
import com.scenic.ticket.dto.OrderCreateDTO;
import com.scenic.ticket.entity.*;
import com.scenic.ticket.mapper.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Slf4j
@Service
@RequiredArgsConstructor
public class TicketOrderService {

    private final TicketOrderMapper orderMapper;
    private final TicketOrderItemMapper orderItemMapper;
    private final TicketTypeMapper ticketTypeMapper;
    private final ScenicSpotMapper scenicSpotMapper;
    private final CheckInRecordMapper checkInRecordMapper;
    private final OperationLogService logService;

    public IPage<TicketOrder> listOrders(int page, int size, String status, String orderNo,
                                          String visitorName, Long scenicSpotId,
                                          LocalDate startDate, LocalDate endDate) {
        return orderMapper.selectOrderPage(new Page<>(page, size),
                status, orderNo, visitorName, scenicSpotId, startDate, endDate);
    }

    public TicketOrder getOrderDetail(Long id) {
        TicketOrder order = orderMapper.selectOrderDetail(id);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        return order;
    }

    public TicketOrder getOrderByNo(String orderNo) {
        TicketOrder order = orderMapper.selectOrderByNo(orderNo);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        return order;
    }

    @Transactional(rollbackFor = Exception.class)
    public TicketOrder createOrder(OrderCreateDTO dto, Long userId) {
        ScenicSpot spot = scenicSpotMapper.selectById(dto.getScenicSpotId());
        if (spot == null || spot.getStatus() == 0) {
            throw new BusinessException("景区不存在或已关闭");
        }

        if (dto.getVisitDate().isBefore(LocalDate.now())) {
            throw new BusinessException("游览日期不能早于今天");
        }

        String orderNo = generateOrderNo();

        BigDecimal totalAmount = BigDecimal.ZERO;
        List<TicketOrderItem> items = new ArrayList<>();

        for (OrderCreateDTO.OrderItemDTO itemDTO : dto.getItems()) {
            TicketType ticketType = ticketTypeMapper.selectById(itemDTO.getTicketTypeId());
            if (ticketType == null || ticketType.getStatus() == 0) {
                throw new BusinessException("票种不存在或已下架: " + itemDTO.getTicketTypeId());
            }
            if (!ticketType.getScenicSpotId().equals(dto.getScenicSpotId())) {
                throw new BusinessException("票种不属于所选景区");
            }
            if (ticketType.getStock() < itemDTO.getQuantity()) {
                throw new BusinessException("票种「" + ticketType.getName() + "」库存不足");
            }

            if (ticketType.getDailyLimit() != null &&
                    ticketType.getSoldToday() + itemDTO.getQuantity() > ticketType.getDailyLimit()) {
                throw new BusinessException("票种「" + ticketType.getName() + "」今日已达限额");
            }

            BigDecimal subtotal = ticketType.getPrice().multiply(BigDecimal.valueOf(itemDTO.getQuantity()));
            totalAmount = totalAmount.add(subtotal);

            TicketOrderItem item = new TicketOrderItem();
            item.setTicketTypeId(ticketType.getId());
            item.setTicketName(ticketType.getName());
            item.setPrice(ticketType.getPrice());
            item.setQuantity(itemDTO.getQuantity());
            item.setSubtotal(subtotal);
            items.add(item);

            int affected = ticketTypeMapper.deductStock(ticketType.getId(), itemDTO.getQuantity());
            if (affected == 0) {
                throw new BusinessException("票种「" + ticketType.getName() + "」库存不足");
            }
        }

        TicketOrder order = new TicketOrder();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setScenicSpotId(dto.getScenicSpotId());
        order.setTotalAmount(totalAmount);
        order.setActualAmount(totalAmount);
        order.setStatus(OrderStatus.PENDING.name());
        order.setVisitorName(dto.getVisitorName());
        order.setVisitorPhone(dto.getVisitorPhone());
        order.setVisitorIdCard(dto.getVisitorIdCard());
        order.setVisitDate(dto.getVisitDate());
        order.setRemark(dto.getRemark());

        orderMapper.insert(order);

        for (TicketOrderItem item : items) {
            item.setOrderId(order.getId());
            orderItemMapper.insert(item);
        }

        order.setItems(items);
        order.setScenicSpotName(spot.getName());

        log.info("创建订单: orderNo={}, amount={}, visitor={}", orderNo, totalAmount, dto.getVisitorName());
        return order;
    }

    @Transactional(rollbackFor = Exception.class)
    public void payOrder(Long id) {
        TicketOrder order = orderMapper.selectById(id);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }

        OrderStatus currentStatus = OrderStatus.fromValue(order.getStatus());
        OrderStatusMachine.validatePay(currentStatus);

        order.setStatus(OrderStatus.PAID.name());
        order.setPaidAt(LocalDateTime.now());
        orderMapper.updateById(order);

        log.info("订单支付成功: orderNo={}, amount={}", order.getOrderNo(), order.getActualAmount());
    }

    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(Long id) {
        TicketOrder order = orderMapper.selectById(id);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }

        OrderStatus currentStatus = OrderStatus.fromValue(order.getStatus());
        OrderStatusMachine.validateCancel(currentStatus);

        order.setStatus(OrderStatus.CANCELLED.name());
        order.setCancelledAt(LocalDateTime.now());
        orderMapper.updateById(order);

        restoreOrderStock(order.getId());

        log.info("取消订单: orderNo={}", order.getOrderNo());
    }

    @Transactional(rollbackFor = Exception.class)
    public void refundOrder(Long id) {
        TicketOrder order = orderMapper.selectById(id);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }

        OrderStatus currentStatus = OrderStatus.fromValue(order.getStatus());

        boolean hasCheckInRecord = checkInRecordMapper.selectCount(
                new LambdaQueryWrapper<CheckInRecord>()
                        .eq(CheckInRecord::getOrderId, order.getId())
                        .eq(CheckInRecord::getStatus, CheckInStatus.CHECKED_IN.name())
        ) > 0;

        OrderStatusMachine.validateRefund(currentStatus, hasCheckInRecord);

        order.setStatus(OrderStatus.REFUNDED.name());
        order.setRefundedAt(LocalDateTime.now());
        orderMapper.updateById(order);

        restoreOrderStock(order.getId());

        log.info("订单退款: orderNo={}, amount={}", order.getOrderNo(), order.getActualAmount());
    }

    private void restoreOrderStock(Long orderId) {
        List<TicketOrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<TicketOrderItem>().eq(TicketOrderItem::getOrderId, orderId)
        );
        for (TicketOrderItem item : items) {
            ticketTypeMapper.restoreStock(item.getTicketTypeId(), item.getQuantity());
        }
    }

    private String generateOrderNo() {
        String datePart = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        int random = ThreadLocalRandom.current().nextInt(100000, 999999);
        return "TK" + datePart + random;
    }
}
