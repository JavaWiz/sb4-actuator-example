package com.javawiz.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

import java.io.IOException;

/**
 * Global exception handler to gracefully handle client disconnections
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Handle client disconnection errors - these are typically harmless
     * but can cause noise in logs. Log them at DEBUG level instead.
     */
    @ExceptionHandler(IOException.class)
    public ModelAndView handleIOException(IOException ex) {
        // Check if this is a client abort error
        if (ex.getMessage() != null &&
            (ex.getMessage().contains("aborted") ||
             ex.getMessage().contains("reset by peer") ||
             ex.getMessage().contains("Broken pipe"))) {
            // Log at debug level - client disconnected, nothing to worry about
            logger.debug("Client disconnected during response transmission: {}", ex.getMessage());
        } else {
            // Log other IO exceptions at error level
            logger.error("Unexpected IO error occurred", ex);
        }
        // Return null - response is already committed, nothing we can do
        return null;
    }
}

