/*
 * This file is part of qData.
 *
 * Copyright (c) 2025-present Jiangsu Qiantong Technology Co., Ltd.
 *
 * Use, reproduction, modification, and distribution of this file are
 * subject to the terms of the LICENSE file in the project root directory.
 *
 * For both commercial and non-commercial use, you must comply with the
 * requirements in LICENSE to retain the qData logo, copyright notices,
 * license notices, and attribution information. Any removal, concealment,
 * obscuring, replacement, or modification of such marks or notices requires
 * a separate commercial license obtained in advance from
 * Jiangsu Qiantong Technology Co., Ltd.
 *
 * When reproducing, modifying, or distributing this file or derivative
 * source code, you must retain this file header notice in its entirety.
 *
 * This notice is a summary of the license terms. The LICENSE file governs
 * the specific rights and obligations.
 *
 * Commercial licensing inquiries: https://docs.qdata.tech/business/policy.html
 */

package tech.qiantong.qdata.spark.etl.utils.db.element;

import org.apache.commons.lang3.time.DateFormatUtils;
import org.apache.commons.lang3.time.FastDateFormat;
import tech.qiantong.qdata.spark.etl.utils.db.exception.DBException;

import java.io.UnsupportedEncodingException;
import java.text.ParseException;
import java.util.*;

public final class ColumnCast {

    public ColumnCast() {
        StringCast.init();
        DateCast.init();
        BytesCast.init();
    }

    public static Date string2Date(final StringDataColumn column)
            throws ParseException {
        return StringCast.asDate(column);
    }

    public static Date string2Date(final StringDataColumn column, String dateFormat)
            throws ParseException {
        return StringCast.asDate(column, dateFormat);
    }

    public static byte[] string2Bytes(final StringDataColumn column)
            throws UnsupportedEncodingException {
        return StringCast.asBytes(column);
    }

    public static String date2String(final DateDataColumn column) {
        return DateCast.asString(column);
    }

    public static String bytes2String(final BytesDataColumn column)
            throws UnsupportedEncodingException {
        return BytesCast.asString(column);
    }
}

class StringCast {
    static String datetimeFormat = "yyyy-MM-dd HH:mm:ss";

    static String dateFormat = "yyyy-MM-dd";

    static String timeFormat = "HH:mm:ss";

    static List<String> extraFormats = Collections.emptyList();

    static String timeZone = "GMT+8";

    static FastDateFormat dateFormatter;

    static FastDateFormat timeFormatter;

    static FastDateFormat datetimeFormatter;

    static TimeZone timeZoner;

    static String encoding = "UTF-8";

    static void init() {
        StringCast.datetimeFormat = "yyyy-MM-dd HH:mm:ss";
        StringCast.dateFormat = "yyyy-MM-dd";
        StringCast.timeFormat = "HH:mm:ss";
        StringCast.extraFormats = Arrays.asList("yyyyMMdd");

        StringCast.timeZone = "HH:mm:ss";
        StringCast.timeZoner = TimeZone.getTimeZone(StringCast.timeZone);

        StringCast.datetimeFormatter = FastDateFormat.getInstance(
                StringCast.datetimeFormat, StringCast.timeZoner);
        StringCast.dateFormatter = FastDateFormat.getInstance(
                StringCast.dateFormat, StringCast.timeZoner);
        StringCast.timeFormatter = FastDateFormat.getInstance(
                StringCast.timeFormat, StringCast.timeZoner);

        StringCast.encoding = "utf-8";
    }

    static Date asDate(final StringDataColumn column) throws ParseException {
        if (null == column.asString()) {
            return null;
        }

        try {
            return StringCast.datetimeFormatter.parse(column.asString());
        } catch (ParseException ignored) {
        }

        try {
            return StringCast.dateFormatter.parse(column.asString());
        } catch (ParseException ignored) {
        }

        ParseException e;
        try {
            return StringCast.timeFormatter.parse(column.asString());
        } catch (ParseException ignored) {
            e = ignored;
        }

        for (String format : StringCast.extraFormats) {
            try {
                return FastDateFormat.getInstance(format, StringCast.timeZoner).parse(column.asString());
            } catch (ParseException ignored) {
                e = ignored;
            }
        }
        throw e;
    }

    static Date asDate(final StringDataColumn column, String dateFormat) throws ParseException {
        ParseException e;
        try {
            return FastDateFormat.getInstance(dateFormat, StringCast.timeZoner).parse(column.asString());
        } catch (ParseException ignored) {
            e = ignored;
        }
        throw e;
    }

    static byte[] asBytes(final StringDataColumn column)
            throws UnsupportedEncodingException {
        if (null == column.asString()) {
            return null;
        }

        return column.asString().getBytes(StringCast.encoding);
    }
}

/**
 * For maintainability in the future, you can consider using apache's DateFormatUtils directly.
 * <p>
 * Chi Nan has fixed this problem, but for maintainability, we still use Apache’s built-in functions directly.
 */
class DateCast {

    static String datetimeFormat = "yyyy-MM-dd HH:mm:ss";

    static String dateFormat = "yyyy-MM-dd";

    static String timeFormat = "HH:mm:ss";

    static String timeZone = "GMT+8";

    static TimeZone timeZoner = TimeZone.getTimeZone(DateCast.timeZone);

    static void init() {
        DateCast.datetimeFormat = "yyyy-MM-dd HH:mm:ss";
        DateCast.timeFormat = "HH:mm:ss";
        DateCast.dateFormat = "yyyy-MM-dd";
        DateCast.timeZone = "GMT+8";
        DateCast.timeZoner = TimeZone.getTimeZone(DateCast.timeZone);
        return;
    }

    static String asString(final DateDataColumn column) {
        if (null == column.asDate()) {
            return null;
        }

        switch (column.getSubType()) {
            case DATE:
                return DateFormatUtils.format(column.asDate(), DateCast.dateFormat,
                        DateCast.timeZoner);
            case TIME:
                return DateFormatUtils.format(column.asDate(), DateCast.timeFormat,
                        DateCast.timeZoner);
            case DATETIME:
                return DateFormatUtils.format(column.asDate(),
                        DateCast.datetimeFormat, DateCast.timeZoner);
            default:
                throw DBException.asDataXException("Unsupported temporal type; only DATE/TIME/DATETIME are supported. This is a programming error; report it to the DataX development team.");
        }
    }
}

class BytesCast {
    static String encoding = "utf-8";

    static void init() {
        BytesCast.encoding = "utf-8";
        return;
    }

    static String asString(final BytesDataColumn column)
            throws UnsupportedEncodingException {
        if (null == column.asBytes()) {
            return null;
        }

        return new String(column.asBytes(), encoding);
    }
}
