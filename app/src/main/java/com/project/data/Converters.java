package com.project.data;


import androidx.room.TypeConverter;

import java.math.BigDecimal;
import java.util.Date;


public class Converters {

    @TypeConverter
    public static Date toDate(Long millis) {
        return millis == null ? null : new Date(millis);
    }

    @TypeConverter
    public static Long fromDate(Date date) {
        return date == null ? null : date.getTime();
    }

    @TypeConverter
    public static BigDecimal toBigDecimal(Long value) {
        return value == null ? null : BigDecimal.valueOf(value);
    }

    @TypeConverter
    public static Long fromBigDecimal(BigDecimal value) {
        return value == null ? null : value.longValue();
    }
}

