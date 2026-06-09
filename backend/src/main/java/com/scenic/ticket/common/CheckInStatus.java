package com.scenic.ticket.common;

public enum CheckInStatus {

    CHECKED_IN("在园", "success"),
    CHECKED_OUT("已出园", "info");

    private final String label;
    private final String tagType;

    CheckInStatus(String label, String tagType) {
        this.label = label;
        this.tagType = tagType;
    }

    public String getLabel() {
        return label;
    }

    public String getTagType() {
        return tagType;
    }

    public static CheckInStatus fromValue(String value) {
        if (value == null) {
            throw new BusinessException("检票状态不能为空");
        }
        for (CheckInStatus status : values()) {
            if (status.name().equals(value)) {
                return status;
            }
        }
        throw new BusinessException("未知的检票状态: " + value);
    }
}
