package com.bookexchange.common.exception;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class ProblemDetails {

    private Instant timestamp;
    private int status;
    private String code;
    private String message;
    private String path;
}
