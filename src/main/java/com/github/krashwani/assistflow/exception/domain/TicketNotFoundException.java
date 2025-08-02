package com.github.krashwani.assistflow.exception.domain;

import com.github.krashwani.assistflow.exception.apiError.ApiException;
import com.github.krashwani.assistflow.exception.enums.ErrorCode;
import org.springframework.http.HttpStatus;

public class TicketNotFoundException extends ApiException {
    public TicketNotFoundException(String message) {
        super(ErrorCode.RESOURCE_NOT_FOUND, message, HttpStatus.NOT_FOUND);
    }
}
