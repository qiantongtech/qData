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

import org.apache.commons.lang3.ArrayUtils;
import tech.qiantong.qdata.spark.etl.utils.db.exception.DBException;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Date;

/**
 * Created by jingxing on 14-8-24.
 */
public class BytesDataColumn extends DataColumn {

    public BytesDataColumn() {
        this(null);
    }

    public BytesDataColumn(byte[] bytes) {
        super(ArrayUtils.clone(bytes), Type.BYTES, null == bytes ? 0
                : bytes.length);
    }

    @Override
    public byte[] asBytes() {
        if (null == this.getRawData()) {
            return null;
        }

        return (byte[]) this.getRawData();
    }

    @Override
    public String asString() {
        if (null == this.getRawData()) {
            return null;
        }

        try {
            return ColumnCast.bytes2String(this);
        } catch (Exception e) {
            throw DBException.asDataXException(String.format("Bytes[%s] cannot be converted to String.", this.toString()));
        }
    }

    @Override
    public Long asLong() {
        throw DBException.asDataXException("Bytes cannot be converted to Long.");
    }

    @Override
    public BigDecimal asBigDecimal() {
        throw DBException.asDataXException("Bytes cannot be converted to BigDecimal.");
    }

    @Override
    public BigInteger asBigInteger() {
        throw DBException.asDataXException("Bytes cannot be converted to BigInteger.");
    }

    @Override
    public Double asDouble() {
        throw DBException.asDataXException("Bytes cannot be converted to Long.");
    }

    @Override
    public Date asDate() {
        throw DBException.asDataXException("Bytes cannot be converted to Date.");
    }

    @Override
    public Date asDate(String dateFormat) {
        throw DBException.asDataXException("Bytes cannot be converted to Date.");
    }

    @Override
    public Boolean asBoolean() {
        throw DBException.asDataXException("Bytes cannot be converted to Boolean.");
    }
}
