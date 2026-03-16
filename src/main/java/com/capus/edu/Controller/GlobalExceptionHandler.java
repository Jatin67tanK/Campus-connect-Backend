package com.capus.edu.Controller;

import com.capus.edu.DTO.ResponseDTO;
import com.capus.edu.Exceptions.NotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.io.EOFException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // ── Handle Not Found Exceptions ────────────────────────────────────
    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ResponseDTO> handleNotFound(NotFoundException ex) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ResponseDTO.error(ex.getMessage(), null));
    }

    // ── Handle File Upload Size Exceeded ───────────────────────────────
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ResponseDTO> handleMaxSizeException(MaxUploadSizeExceededException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ResponseDTO.error("File size exceeds maximum limit", null));
    }

    // ── Handle EOF Exceptions (Silent) ─────────────────────────────────
    @ExceptionHandler(EOFException.class)
    public ResponseEntity<ResponseDTO> handleEOFException(EOFException ex) {
        // Just return a clean error - don't log it
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ResponseDTO.error("Connection closed unexpectedly", null));
    }

    // ── Handle Generic Runtime Exceptions ──────────────────────────────
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ResponseDTO> handleRuntimeException(RuntimeException ex) {
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ResponseDTO.error("An error occurred: " + ex.getMessage(), null));
    }

    // ── Handle All Other Exceptions ────────────────────────────────────
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ResponseDTO> handleGenericException(Exception ex) {
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ResponseDTO.error("Internal server error", null));
    }
}