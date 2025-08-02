package com.github.krashwani.assistflow.exception.domain;

import com.github.krashwani.assistflow.exception.apiError.ApiException;
import com.github.krashwani.assistflow.exception.enums.ErrorCode;
import org.springframework.http.HttpStatus;

public class TicketAssignmentException extends ApiException {
    public TicketAssignmentException(String message) {
        super(ErrorCode.ASSIGNMENT_FAILURE, message, HttpStatus.UNPROCESSABLE_ENTITY);
    }
}

