package com.bookexchange.backendjava.controller;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void uploadSizeExceeded_ReturnsPayloadTooLarge() {
        var response = handler.handleUploadSizeExceeded(new MaxUploadSizeExceededException(10));

        assertEquals(HttpStatus.PAYLOAD_TOO_LARGE, response.getStatusCode());
        assertEquals(413, response.getBody().get("status"));
        assertEquals("PayloadTooLarge", response.getBody().get("error"));
    }
}
