package com.github.krashwani.assistflow.exception.internal;

import com.github.krashwani.assistflow.exception.core.BaseAppException;
import com.github.krashwani.assistflow.exception.enums.ErrorCode;

public class SystemException extends BaseAppException {

    public SystemException(ErrorCode errorCode, String message) {
        super(errorCode, message);
    }
}
