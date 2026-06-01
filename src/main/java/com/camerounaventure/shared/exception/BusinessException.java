package com.camerounaventure.shared.exception;

import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException {

    private final String code;
    private final int httpStatus;

    public BusinessException(String message, String code, int httpStatus) {
        super(message);
        this.code = code;
        this.httpStatus = httpStatus;
    }

    public BusinessException(String message, int httpStatus) {
        super(message);
        this.code = "BUSINESS_ERROR";
        this.httpStatus = httpStatus;
    }
}
