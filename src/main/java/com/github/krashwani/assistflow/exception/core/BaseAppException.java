package com.github.krashwani.assistflow.exception.core;

import com.github.krashwani.assistflow.exception.enums.ErrorCode;

public abstract class BaseAppException extends RuntimeException implements AppException {

    private final ErrorCode errorCode;

    public BaseAppException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public BaseAppException(ErrorCode errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    @Override
    public ErrorCode getErrorCode() {
        return errorCode;
    }

    @Override
    public Throwable getCause() {
        return super.getCause();
    }

    @Override
    public String toString() {
        return "Exception[" + errorCode + "]: " + getMessage();
    }

}

