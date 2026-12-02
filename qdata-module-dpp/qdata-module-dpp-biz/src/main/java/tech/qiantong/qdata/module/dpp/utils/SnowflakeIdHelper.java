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

package tech.qiantong.qdata.module.dpp.utils;
import tech.qiantong.qdata.common.exception.ServiceException;

public class SnowflakeIdHelper {



    private final long twepoch = 1420041600000L;

    private final long workerIdBits = 5L;

    private final long datacenterIdBits = 5L;

    private final long maxWorkerId = -1L ^ (-1L << workerIdBits);

    private final long maxDatacenterId = -1L ^ (-1L << datacenterIdBits);

    private final long sequenceBits = 12L;

    private final long workerIdShift = sequenceBits;

    private final long datacenterIdShift = sequenceBits + workerIdBits;

    private final long timestampLeftShift = sequenceBits + workerIdBits + datacenterIdBits;

    private final long sequenceMask = -1L ^ (-1L << sequenceBits);

    private long workerId = 0L;

    private long datacenterId = 0L;

    private long sequence = 0L;

    private long lastTimestamp = -1L;

    private static SnowflakeIdHelper instance;

    public static SnowflakeIdHelper getInstance(long workerId, long datacenterId){
        if(instance==null){
            instance=new SnowflakeIdHelper(workerId,datacenterId);
        }
        return instance;
    }



    //==============================Constructors=====================================
    public SnowflakeIdHelper(long workerId, long datacenterId) {
        if (workerId > maxWorkerId || workerId < 0) {
            throw new ServiceException("dpp.error.worker.id.invalid", String.format("worker Id can't be greater than %d or less than 0", maxWorkerId));
        }
        if (datacenterId > maxDatacenterId || datacenterId < 0) {
            throw new ServiceException("dpp.error.datacenter.id.invalid", String.format("datacenter Id can't be greater than %d or less than 0", maxDatacenterId));
        }
        this.workerId = workerId;
        this.datacenterId = datacenterId;
    }

    // ==============================Methods==========================================
    public synchronized long nextId() {
        long timestamp = timeGen();

        //If the current time is less than the timestamp of the last ID generation, it means the system clock has rolled back and an exception should be thrown at this point
        if (timestamp < lastTimestamp) {
            throw new RuntimeException(
                    String.format("Clock moved backwards.  Refusing to generate id for %d milliseconds", lastTimestamp - timestamp));
        }

        //If generated at the same time, perform millisecond-level sequencing
        if (lastTimestamp == timestamp) {
            sequence = (sequence + 1) & sequenceMask;
            //Millisecond sequence overflow
            if (sequence == 0) {
                //Block until the next millisecond to get a new timestamp
                timestamp = tilNextMillis(lastTimestamp);
            }
        }
        //Timestamp changed, reset millisecond sequence
        else {
            sequence = 0L;
        }

        //Timestamp of the last ID generation
        lastTimestamp = timestamp;

        //Shift and combine via OR operation to form a 64-bit ID
        return ((timestamp - twepoch) << timestampLeftShift) //
                | (datacenterId << datacenterIdShift) //
                | (workerId << workerIdShift) //
                | sequence;
    }

    protected long tilNextMillis(long lastTimestamp) {
        long timestamp = timeGen();
        while (timestamp <= lastTimestamp) {
            timestamp = timeGen();
        }
        return timestamp;
    }

    protected long timeGen() {
        return System.currentTimeMillis();
    }

    //==============================Test=============================================
//    public static void main(String[] args) {
//        SnowflakeIdHelper idWorker = new SnowflakeIdHelper(0, 1);
//        long cTime = System.currentTimeMillis();
//        for (int i = 0; i < 100; i++) {
//            long id = idWorker.nextId();
//            System.out.println(id);
//
//        }
//        long eTime = System.currentTimeMillis();
//
//        System.out.println(eTime-cTime);
//    }
}
