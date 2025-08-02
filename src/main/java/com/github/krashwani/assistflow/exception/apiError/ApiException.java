package com.github.krashwani.assistflow.exception.apiError;

import com.github.krashwani.assistflow.exception.core.BaseAppException;
import com.github.krashwani.assistflow.exception.enums.ErrorCode;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class ApiException extends BaseAppException {
    private final HttpStatus httpStatus;

    public ApiException(ErrorCode errorCode, String message, HttpStatus status) {
        super(errorCode, message);
        this.httpStatus = status;
    }
}
