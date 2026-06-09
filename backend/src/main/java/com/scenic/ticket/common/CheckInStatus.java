// -*- coding: utf-8 -*-
package com.scenic.ticket.common;

import lombok.Getter;

/**
 * 检票记录状态枚举
 */
@Getter
public enum CheckInStatus {

    CHECKED_IN("CHECKED_IN", "已入园"),
    CHECKED_OUT("CHECKED_OUT", "已出园");

    private final String code;
    private final String description;

    CheckInStatus(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public static CheckInStatus fromCode(String code) {
        for (CheckInStatus status : values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("未知的检票状态: " + code);
    }

    public boolean isCheckedIn() {
        return this == CHECKED_IN;
    }

    public boolean isCheckedOut() {
        return this == CHECKED_OUT;
    }
}
