package com.scenic.ticket.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.scenic.ticket.common.BusinessException;
import com.scenic.ticket.common.CheckInStatus;
import com.scenic.ticket.common.OrderStatus;
import com.scenic.ticket.common.OrderStatusMachine;
import com.scenic.ticket.dto.CheckInDTO;
import com.scenic.ticket.entity.CheckInRecord;
import com.scenic.ticket.entity.ScenicSpot;
import com.scenic.ticket.entity.TicketOrder;
import com.scenic.ticket.mapper.CheckInRecordMapper;
import com.scenic.ticket.mapper.ScenicSpotMapper;
import com.scenic.ticket.mapper.TicketOrderMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class CheckInService {

    private final CheckInRecordMapper checkInRecordMapper;
    private final TicketOrderMapper orderMapper;
    private final ScenicSpotMapper scenicSpotMapper;
    private final OperationLogService logService;

    @Transactional(rollbackFor = Exception.class)
    public CheckInRecord checkIn(CheckInDTO dto, Long operatorId) {
        TicketOrder order = orderMapper.selectOrderByNo(dto.getOrderNo());
        if (order == null) {
            throw new BusinessException("订单不存在: " + dto.getOrderNo());
        }

        OrderStatus currentStatus = OrderStatus.fromValue(order.getStatus());
        OrderStatusMachine.validateCheckIn(currentStatus);

        if (!order.getVisitDate().equals(LocalDate.now())) {
            throw new BusinessException("该票仅限 " + order.getVisitDate() + " 使用");
        }

        Long existCount = checkInRecordMapper.selectCount(
                new LambdaQueryWrapper<CheckInRecord>()
                        .eq(CheckInRecord::getOrderNo, dto.getOrderNo())
                        .eq(CheckInRecord::getStatus, CheckInStatus.CHECKED_IN.name())
        );
        if (existCount > 0) {
            throw new BusinessException("该订单已检票入园");
        }

        ScenicSpot spot = scenicSpotMapper.selectById(order.getScenicSpotId());
        if (spot != null && spot.getCurrentVisitors() >= spot.getMaxCapacity()) {
            throw new BusinessException("景区已达最大容量，暂停入园");
        }

        CheckInRecord record = new CheckInRecord();
        record.setOrderId(order.getId());
        record.setOrderNo(order.getOrderNo());
        record.setScenicSpotId(order.getScenicSpotId());
        record.setVisitorName(order.getVisitorName());
        record.setCheckInTime(LocalDateTime.now());
        record.setStatus(CheckInStatus.CHECKED_IN.name());
        record.setOperatorId(operatorId);
        record.setGateNo(dto.getGateNo());

        checkInRecordMapper.insert(record);

        order.setStatus(OrderStatus.USED.name());
        orderMapper.updateById(order);

        if (spot != null) {
            spot.setCurrentVisitors(spot.getCurrentVisitors() + 1);
            scenicSpotMapper.updateById(spot);
        }

        log.info("检票入园: orderNo={}, visitor={}", order.getOrderNo(), order.getVisitorName());
        return record;
    }

    @Transactional(rollbackFor = Exception.class)
    public void checkOut(Long recordId) {
        CheckInRecord record = checkInRecordMapper.selectById(recordId);
        if (record == null) {
            throw new BusinessException("检票记录不存在");
        }

        CheckInStatus currentStatus = CheckInStatus.fromValue(record.getStatus());
        if (currentStatus != CheckInStatus.CHECKED_IN) {
            throw new BusinessException("该游客已出园");
        }

        record.setStatus(CheckInStatus.CHECKED_OUT.name());
        record.setCheckOutTime(LocalDateTime.now());
        checkInRecordMapper.updateById(record);

        ScenicSpot spot = scenicSpotMapper.selectById(record.getScenicSpotId());
        if (spot != null && spot.getCurrentVisitors() > 0) {
            spot.setCurrentVisitors(spot.getCurrentVisitors() - 1);
            scenicSpotMapper.updateById(spot);
        }

        log.info("检票出园: recordId={}, visitor={}", recordId, record.getVisitorName());
    }

    public IPage<CheckInRecord> listRecords(int page, int size, Long scenicSpotId,
                                             String status, LocalDate date) {
        return checkInRecordMapper.selectRecordPage(new Page<>(page, size), scenicSpotId, status, date);
    }

    public Map<String, Object> todayStatistics() {
        Map<String, Object> raw = checkInRecordMapper.todayStatistics(LocalDate.now());
        Map<String, Object> result = new HashMap<>();
        result.put("totalCheckIn", getLongOrDefault(raw, "totalCheckIn", "total_check_in", 0L));
        result.put("inPark", getLongOrDefault(raw, "inPark", "currently_in", 0L));
        result.put("checkedOut", getLongOrDefault(raw, "checkedOut", "checked_out", 0L));
        return result;
    }

    private long getLongOrDefault(Map<String, Object> map, String key1, String key2, long def) {
        Object v = map != null ? (map.get(key1) != null ? map.get(key1) : map.get(key2)) : null;
        if (v == null) return def;
        if (v instanceof Number) return ((Number) v).longValue();
        try {
            return Long.parseLong(String.valueOf(v));
        } catch (NumberFormatException e) {
            return def;
        }
    }
}
