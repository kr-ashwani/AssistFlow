package com.github.krashwani.assistflow.exception.core;

import com.github.krashwani.assistflow.exception.enums.ErrorCode;

interface AppException {
    ErrorCode getErrorCode();
    String getMessage();
    Throwable getCause();
}