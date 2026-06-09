// -*- coding: utf-8 -*-
package com.scenic.ticket.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

@Getter
public enum CheckInStatus {

    CHECKED_IN("CHECKED_IN", "在园"),
    CHECKED_OUT("CHECKED_OUT", "已出园");

    @EnumValue
    @JsonValue
    private final String code;
    private final String description;

    CheckInStatus(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public static CheckInStatus fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (CheckInStatus status : values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("未知检票状态: " + code);
    }
}
