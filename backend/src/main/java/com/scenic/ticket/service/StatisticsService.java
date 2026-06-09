// -*- coding: utf-8 -*-
package com.scenic.ticket.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.scenic.ticket.entity.CheckInRecord;
import com.scenic.ticket.entity.ScenicSpot;
import com.scenic.ticket.entity.TicketOrder;
import com.scenic.ticket.enums.CheckInStatus;
import com.scenic.ticket.enums.OrderStatus;
import com.scenic.ticket.mapper.CheckInRecordMapper;
import com.scenic.ticket.mapper.ScenicSpotMapper;
import com.scenic.ticket.mapper.TicketOrderMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class StatisticsService {

    private final TicketOrderMapper orderMapper;
    private final CheckInRecordMapper checkInRecordMapper;
    private final ScenicSpotMapper scenicSpotMapper;

    public Map<String, Object> getOverview() {
        Map<String, Object> overview = new HashMap<>();
        LocalDate today = LocalDate.now();
        LocalDate monthStart = today.withDayOfMonth(1);

        BigDecimal todayIncome = orderMapper.sumAmountByDateRange(today, today, OrderStatus.PAID.getCode());
        if (todayIncome == null) todayIncome = BigDecimal.ZERO;
        BigDecimal usedIncome = orderMapper.sumAmountByDateRange(today, today, OrderStatus.USED.getCode());
        if (usedIncome == null) usedIncome = BigDecimal.ZERO;
        overview.put("todayIncome", todayIncome.add(usedIncome));

        BigDecimal monthIncome = orderMapper.sumAmountByDateRange(monthStart, today, OrderStatus.PAID.getCode());
        if (monthIncome == null) monthIncome = BigDecimal.ZERO;
        BigDecimal monthUsedIncome = orderMapper.sumAmountByDateRange(monthStart, today, OrderStatus.USED.getCode());
        if (monthUsedIncome == null) monthUsedIncome = BigDecimal.ZERO;
        overview.put("monthIncome", monthIncome.add(monthUsedIncome));

        Long todayOrders = orderMapper.selectCount(
                new LambdaQueryWrapper<TicketOrder>()
                        .ge(TicketOrder::getCreatedAt, today.atStartOfDay())
                        .lt(TicketOrder::getCreatedAt, today.plusDays(1).atStartOfDay())
        );
        overview.put("todayOrders", todayOrders);

        Long totalOrders = orderMapper.selectCount(null);
        overview.put("totalOrders", totalOrders);

        Long todayVisitors = checkInRecordMapper.selectCount(
                new LambdaQueryWrapper<CheckInRecord>()
                        .ge(CheckInRecord::getCheckInTime, today.atStartOfDay())
                        .lt(CheckInRecord::getCheckInTime, today.plusDays(1).atStartOfDay())
        );
        overview.put("todayVisitors", todayVisitors);

        Long currentVisitors = checkInRecordMapper.selectCount(
                new LambdaQueryWrapper<CheckInRecord>().eq(CheckInRecord::getStatus, CheckInStatus.CHECKED_IN)
        );
        overview.put("currentVisitors", currentVisitors != null ? currentVisitors.intValue() : 0);

        List<ScenicSpot> spots = scenicSpotMapper.selectList(null);
        overview.put("scenicSpotCount", spots.size());

        return overview;
    }

    public List<Map<String, Object>> getSalesTrend(LocalDate startDate, LocalDate endDate) {
        if (startDate == null) startDate = LocalDate.now().minusDays(30);
        if (endDate == null) endDate = LocalDate.now();
        return orderMapper.statisticsByDate(startDate, endDate);
    }

    public List<Map<String, Object>> getTicketTypeSales(LocalDate startDate, LocalDate endDate) {
        if (startDate == null) startDate = LocalDate.now().minusDays(30);
        if (endDate == null) endDate = LocalDate.now();
        return orderMapper.statisticsByTicketType(startDate, endDate);
    }

    public List<Map<String, Object>> getVisitorTrend(LocalDate startDate, LocalDate endDate) {
        if (startDate == null) startDate = LocalDate.now().minusDays(30);
        if (endDate == null) endDate = LocalDate.now();
        return checkInRecordMapper.visitorStatisticsByDate(startDate, endDate);
    }

    public List<Map<String, Object>> getScenicSpotComparison(LocalDate startDate, LocalDate endDate) {
        if (startDate == null) startDate = LocalDate.now().minusDays(30);
        if (endDate == null) endDate = LocalDate.now();
        return orderMapper.statisticsByScenicSpot(startDate, endDate);
    }
}
