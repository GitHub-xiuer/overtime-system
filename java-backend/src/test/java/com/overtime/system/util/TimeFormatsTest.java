package com.overtime.system.util;

import com.overtime.system.common.BusinessException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TimeFormatsTest {

    @Test
    @DisplayName("兼容 ISO、空格分隔与纯时间三种写法")
    void shouldParseMultipleFormats() {
        LocalDate day = LocalDate.of(2026, 12, 1);

        assertEquals(LocalDateTime.of(2026, 12, 1, 9, 0),
                TimeFormats.parseDateTime("2026-12-01T09:00:00", null, "开始时间"));
        assertEquals(LocalDateTime.of(2026, 12, 1, 9, 0),
                TimeFormats.parseDateTime("2026-12-01 09:00", null, "开始时间"));
        assertEquals(LocalDateTime.of(2026, 12, 1, 9, 0),
                TimeFormats.parseDateTime("09:00", day, "开始时间"));
    }

    @Test
    @DisplayName("纯时间缺少日期时应报错")
    void shouldRejectTimeWithoutDate() {
        assertThrows(BusinessException.class,
                () -> TimeFormats.parseDateTime("09:00", null, "开始时间"));
    }

    @Test
    @DisplayName("非法格式应报错")
    void shouldRejectInvalidFormat() {
        assertThrows(BusinessException.class,
                () -> TimeFormats.parseDateTime("not-a-time", null, "开始时间"));
    }

    @Test
    @DisplayName("输出统一为 yyyy-MM-dd'T'HH:mm:ss")
    void shouldFormatStandardOutput() {
        assertEquals("2026-12-01T09:00:00",
                TimeFormats.formatDateTime(LocalDateTime.of(2026, 12, 1, 9, 0)));
    }

    @Test
    @DisplayName("HH:mm 校验")
    void shouldValidateHourMinute() {
        assertEquals("08:30", TimeFormats.normalizeHourMinute("08:30", "开始时间"));
        assertThrows(BusinessException.class,
                () -> TimeFormats.normalizeHourMinute("8:30", "开始时间"));
        assertThrows(BusinessException.class,
                () -> TimeFormats.normalizeHourMinute("25:00", "开始时间"));
    }
}
