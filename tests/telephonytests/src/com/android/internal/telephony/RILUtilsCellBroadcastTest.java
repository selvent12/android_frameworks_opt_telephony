/*
 * Copyright (C) 2026 The LineageOS Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.internal.telephony;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

@RunWith(JUnit4.class)
public class RILUtilsCellBroadcastTest {
    private static final int GSM_MESSAGE_LENGTH = 88;

    private static byte[] message(int length, int first) {
        byte[] data = new byte[length];
        for (int i = 0; i < length; i++) {
            data[i] = (byte) (first + i);
        }
        return data;
    }

    /** The header of the Samsung RIL: message length and coordinates length, little-endian. */
    private static byte[] withHeader(byte[] message, int coordinatesLength) {
        byte[] data = new byte[4 + message.length + coordinatesLength];
        data[0] = (byte) message.length;
        data[1] = (byte) (message.length >> 8);
        data[2] = (byte) coordinatesLength;
        data[3] = (byte) (coordinatesLength >> 8);
        System.arraycopy(message, 0, data, 4, message.length);
        for (int i = 0; i < coordinatesLength; i++) {
            data[4 + message.length + i] = 0x55;
        }
        return data;
    }

    @Test
    public void testGsmMessageWithHeader() {
        byte[] message = message(GSM_MESSAGE_LENGTH, 0x40);
        assertArrayEquals(message,
                RILUtils.removeSamsungCellBroadcastHeader(withHeader(message, 0)));
    }

    @Test
    public void testCoordinatesAreLeftOut() {
        byte[] message = message(GSM_MESSAGE_LENGTH, 0x40);
        assertArrayEquals(message,
                RILUtils.removeSamsungCellBroadcastHeader(withHeader(message, 12)));
    }

    @Test
    public void testUmtsMessageWithHeader() {
        byte[] message = message(90, 0x01);
        assertArrayEquals(message,
                RILUtils.removeSamsungCellBroadcastHeader(withHeader(message, 0)));
    }

    @Test
    public void testNullAndShortData() {
        assertNull(RILUtils.removeSamsungCellBroadcastHeader(null));
        byte[] data = message(9, 0);
        assertSame(data, RILUtils.removeSamsungCellBroadcastHeader(data));
    }

    @Test
    public void testMessageWithoutHeaderIsUnchanged() {
        byte[] message = message(GSM_MESSAGE_LENGTH, 0x40);
        assertSame(message, RILUtils.removeSamsungCellBroadcastHeader(message));
    }

    @Test
    public void testWrongLengthsAreUnchanged() {
        byte[] tooShort = withHeader(message(5, 1), 20);
        assertSame(tooShort, RILUtils.removeSamsungCellBroadcastHeader(tooShort));
        byte[] wrongLength = withHeader(message(GSM_MESSAGE_LENGTH, 0x40), 0);
        wrongLength[0]++;
        assertSame(wrongLength, RILUtils.removeSamsungCellBroadcastHeader(wrongLength));
    }
}
