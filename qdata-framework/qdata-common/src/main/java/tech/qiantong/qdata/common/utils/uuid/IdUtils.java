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

package tech.qiantong.qdata.common.utils.uuid;

import java.security.SecureRandom;

/**
 * ID generator tool class
 *
 * @author qdata
 */
public class IdUtils
{
    private static final SecureRandom RANDOM = new SecureRandom();

    /**
     * Get random UUID
     *
     * @return random UUID
     */
    public static String randomUUID()
    {
        return UUID.randomUUID().toString();
    }

    /**
     * Simplified UUID, with horizontal lines removed
     *
     * @return Simplified UUID, with horizontal lines removed
     */
    public static String simpleUUID()
    {
        return UUID.randomUUID().toString(true);
    }

    /**
     * Get a random UUID and use ThreadLocalRandom with better performance to generate UUID
     *
     * @return random UUID
     */
    public static String fastUUID()
    {
        return UUID.fastUUID().toString();
    }

    /**
     * Simplified UUID, remove the horizontal lines, use ThreadLocalRandom with better performance to generate UUID
     *
     * @return Simplified UUID, with horizontal lines removed
     */
    public static String fastSimpleUUID()
    {
        return UUID.fastUUID().toString(true);
    }



    /**
     * Generate a long integer artificial ID, combining the current timestamp and random number part to ensure high uniqueness
     *
     * @return artificial ID of type long
     */
    public static long generateArtificialId() {
        // Get the current timestamp (milliseconds)
        long timestamp = System.currentTimeMillis();
        // Randomly generate a number from 0-999, making sure it is a three-digit number (if there are less than 3 digits, add 0 on the left, but just add the values directly)
        int randomDigits = RANDOM.nextInt(1000);
        // Expand the timestamp by 1000 times and add a random number to ensure that the ID is a long integer number
        return timestamp * 1000 + randomDigits;
    }
}
