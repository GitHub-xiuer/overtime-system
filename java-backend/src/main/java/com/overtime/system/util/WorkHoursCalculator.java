package com.overtime.system.util;

import com.overtime.system.common.BusinessException;
import com.overtime.system.common.ErrorCode;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

/**
 * 工时计算。改造前前端与后端各写一份、且规则不一致，此处收敛为唯一实现。
 * 前端仅可调用同规则的 {@code utils/work-hours.js} 做实时预览，落库以本类结果为准。
 */
public final class WorkHoursCalculator {

    /** 标准工作日工时，跨天折算时使用 */
    public static final double STANDARD_HOURS_PER_DAY = 8.0;

    /** 最小计量粒度（分钟） */
    private static final int STEP_MINUTES = 30;

    private static final double STEP_HOURS = 0.5;

    private WorkHoursCalculator() {
    }

    /**
     * 调休时长：首尾两天按实际时间差、中间整天按标准工时折算，结果向上取整到 0.5 小时。
     *
     * @param startDate 起始日期（不能为空）
     * @param endDate   结束日期（为空时视为与起始日期同一天）
     */
    public static double leaveHours(LocalDate startDate, LocalDate endDate, String startTime, String endTime) {
        if (startDate == null) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "请假开始日期不能为空");
        }
        LocalTime start = LocalTime.parse(TimeFormats.normalizeHourMinute(startTime, "开始时间"));
        LocalTime end = LocalTime.parse(TimeFormats.normalizeHourMinute(endTime, "结束时间"));

        LocalDate endDateValue = endDate == null ? startDate : endDate;
        if (endDateValue.isBefore(startDate)) {
            throw new BusinessException(ErrorCode.TIME_RANGE_INVALID, "结束日期不能早于开始日期");
        }

        long daysDiff = ChronoUnit.DAYS.between(startDate, endDateValue) + 1;
        double firstDayHours = roundUpToStep(Duration.between(start, end).toMinutes());

        if (daysDiff > 1) {
            return (daysDiff - 1) * STANDARD_HOURS_PER_DAY + Math.max(firstDayHours, 0);
        }
        return Math.max(firstDayHours, 0);
    }

    /**
     * 加班时长：首尾时间直接取差，向上取整到 0.5 小时。
     * 使用完整日期时间，以支持跨天加班（例如 22:00 到次日 02:00）。
     */
    public static double overtimeHours(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "加班开始与结束时间不能为空");
        }
        long minutes = Duration.between(start, end).toMinutes();
        if (minutes <= 0) {
            throw new BusinessException(ErrorCode.TIME_RANGE_INVALID);
        }
        return roundUpToStep(minutes);
    }

    private static double roundUpToStep(long minutes) {
        return Math.ceil(minutes / (double) STEP_MINUTES) * STEP_HOURS;
    }
}
