package com.overtime.system.util;

import com.overtime.system.common.BusinessException;
import com.overtime.system.common.ErrorCode;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

/**
 * 时间格式统一处理。
 *
 * <p>历史原因：调休单用「日期 + HH:mm」，加班单用「完整日期时间字符串」，
 * 且加班单的时间曾出现 {@code 2026-06-09T09:00:00} 与 {@code 2026-06-09 09:00} 两种写法。
 * 这里统一收口，写入库时一律规范为 {@code yyyy-MM-dd'T'HH:mm:ss}，避免前端解析差异。
 */
public final class TimeFormats {

    /** 对外输出的标准日期时间格式 */
    private static final DateTimeFormatter DATE_TIME_OUTPUT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    private static final Pattern HH_MM = Pattern.compile("^([01]\\d|2[0-3]):[0-5]\\d$");

    private TimeFormats() {
    }

    public static boolean isHourMinute(String value) {
        return value != null && HH_MM.matcher(value.trim()).matches();
    }

    /**
     * 把 "HH:mm" 规范化为两位时分；格式非法抛业务异常。
     */
    public static String normalizeHourMinute(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, fieldName + " 不能为空");
        }
        String trimmed = value.trim();
        if (!HH_MM.matcher(trimmed).matches()) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, fieldName + " 必须为 HH:mm 格式，例如 09:00");
        }
        return trimmed;
    }

    /**
     * 解析日期时间字符串，兼容 "2026-06-09T09:00:00"、"2026-06-09 09:00"、纯 "09:00" 三种写法。
     *
     * @param fallbackDate 纯时间字符串所依附的日期
     */
    public static LocalDateTime parseDateTime(String value, LocalDate fallbackDate, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, fieldName + " 不能为空");
        }
        String trimmed = value.trim();

        if (HH_MM.matcher(trimmed).matches()) {
            if (fallbackDate == null) {
                throw new BusinessException(ErrorCode.PARAM_INVALID,
                        fieldName + " 只提供了时间，缺少对应日期");
            }
            return LocalDateTime.of(fallbackDate, LocalTime.parse(trimmed));
        }

        String normalized = trimmed.replace(' ', 'T');
        if (normalized.length() == 16) {
            normalized = normalized + ":00";
        }
        try {
            return LocalDateTime.parse(normalized);
        } catch (DateTimeParseException ex) {
            throw new BusinessException(ErrorCode.PARAM_INVALID,
                    fieldName + " 格式不正确，应为 yyyy-MM-dd HH:mm 或 HH:mm");
        }
    }

    public static String formatDateTime(LocalDateTime dateTime) {
        return dateTime == null ? null : DATE_TIME_OUTPUT.format(dateTime);
    }
}
