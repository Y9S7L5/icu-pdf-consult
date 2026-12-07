package com.digixmed.pdf.utils;

import java.util.Calendar;
import java.util.Date;

/**
 * 日期工具（仅保留调阅链路使用的方法；原实现含更多日期辅助方法，需要时可从原 jar 源码补充）。
 */
public final class DateConstant {

    private DateConstant() {
    }

    /** 取日期的小时数（0-23） */
    public static int getHourFlag(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        return calendar.get(Calendar.HOUR_OF_DAY);
    }

    /** 清除时分秒毫秒，保留年月日 */
    public static Date getDateClearHMS(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTime();
    }

    /** 按天增减（addDay 可为负数） */
    public static Date getDate8AddDay(Date date, int addDay) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.DAY_OF_MONTH, addDay);
        return calendar.getTime();
    }
}
