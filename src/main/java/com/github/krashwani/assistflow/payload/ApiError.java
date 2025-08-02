package com.github.krashwani.assistflow.payload;

import com.github.krashwani.assistflow.exception.enums.ErrorCode;

record ApiError(ErrorCode code, String message) {
}
