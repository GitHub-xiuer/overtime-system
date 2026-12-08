package com.overtime.system.util;

import com.overtime.system.common.BusinessException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class WorkHoursCalculatorTest {

    private static final LocalDate DAY_1 = LocalDate.of(2026, 12, 1);

    @Test
    @DisplayName("调休单天：不足 30 分钟按 0.5 小时向上取整")
    void leaveHoursShouldRoundUpToHalfHour() {
        assertEquals(8.5, WorkHoursCalculator.leaveHours(DAY_1, DAY_1, "08:30", "17:00"));
        assertEquals(0.5, WorkHoursCalculator.leaveHours(DAY_1, DAY_1, "09:00", "09:01"));
        assertEquals(0.5, WorkHoursCalculator.leaveHours(DAY_1, DAY_1, "09:00", "09:30"));
        assertEquals(1.0, WorkHoursCalculator.leaveHours(DAY_1, DAY_1, "09:00", "10:00"));
    }

    @Test
    @DisplayName("调休跨天：中间整天按 8 小时折算，首日按实际时长")
    void leaveHoursShouldCountFullDaysInBetween() {
        LocalDate day3 = LocalDate.of(2026, 12, 3);
        // 沿用原实现口径：(跨天数 - 1) * 8 + 首日实际时长
        // 12-01 08:30~17:00 = 8.5h，中间 2 个整天 = 16h，合计 24.5h
        assertEquals(24.5, WorkHoursCalculator.leaveHours(DAY_1, day3, "08:30", "17:00"));
    }

    @Test
    @DisplayName("调休结束日期早于开始日期应报错")
    void leaveHoursShouldRejectReversedRange() {
        LocalDate before = LocalDate.of(2026, 11, 30);
        assertThrows(BusinessException.class,
                () -> WorkHoursCalculator.leaveHours(DAY_1, before, "09:00", "18:00"));
    }

    @Test
    @DisplayName("加班时长按实际时间差计算，支持跨天")
    void overtimeHoursShouldSupportCrossDay() {
        LocalDateTime start = LocalDateTime.of(2026, 12, 1, 9, 0);
        LocalDateTime end = LocalDateTime.of(2026, 12, 1, 11, 20);
        assertEquals(2.5, WorkHoursCalculator.overtimeHours(start, end));

        LocalDateTime nightStart = LocalDateTime.of(2026, 12, 1, 22, 0);
        LocalDateTime nightEnd = LocalDateTime.of(2026, 12, 2, 2, 0);
        assertEquals(4.0, WorkHoursCalculator.overtimeHours(nightStart, nightEnd));
    }

    @Test
    @DisplayName("加班结束时间不晚于开始时间应报错")
    void overtimeHoursShouldRejectNonPositiveDuration() {
        LocalDateTime start = LocalDateTime.of(2026, 12, 1, 18, 0);
        LocalDateTime end = LocalDateTime.of(2026, 12, 1, 18, 0);
        assertThrows(BusinessException.class, () -> WorkHoursCalculator.overtimeHours(start, end));
    }
}
