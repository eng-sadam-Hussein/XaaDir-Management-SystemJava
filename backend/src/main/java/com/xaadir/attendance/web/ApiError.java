package com.xaadir.attendance.web;

import java.time.OffsetDateTime;
import java.util.Map;

public record ApiError(
    boolean success,
    int status,
    String error,
    String message,
    String path,
    Map<String, String> validationErrors,
    OffsetDateTime timestamp
) {}
