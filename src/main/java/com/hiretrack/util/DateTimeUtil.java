package com.hiretrack.util;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;

public final class DateTimeUtil {

    private DateTimeUtil() {
    }

    public static LocalDateTime toLocalDateTime(Timestamp ts) {
        return ts != null ? ts.toLocalDateTime() : null;
    }

    public static LocalDate toLocalDate(Date date) {
        return date != null ? date.toLocalDate() : null;
    }

    public static Date toSqlDate(LocalDate localDate) {
        return localDate != null ? Date.valueOf(localDate) : null;
    }
}
