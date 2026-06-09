// -*- coding: utf-8 -*-
package com.scenic.ticket.enums;

/**
 * 检票记录状态
 */
public enum CheckInStatus {

    /** 已入园 */
    CHECKED_IN,
    /** 已出园 */
    CHECKED_OUT;

    public static CheckInStatus parseOrNull(String value) {
        if (value == null || value.isEmpty()) return null;
        try {
            return CheckInStatus.valueOf(value);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
