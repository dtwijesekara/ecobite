package com.ecobite.foodservice.exception;

import java.time.LocalDateTime;

/** Same JSON shape every EcoBite service returns for errors. */
public record ErrorResponse(int status, String message, LocalDateTime timestamp) {
}
