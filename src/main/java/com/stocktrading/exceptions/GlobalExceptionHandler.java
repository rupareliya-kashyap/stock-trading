package com.stocktrading.exceptions;

public class GlobalExceptionHandler {
    public static  void handleException(Exception exception) {
        System.err.println(
                "[ERROR] " + exception.getClass().getSimpleName()
        );

        System.err.println(
                "[MESSAGE] " + exception.getMessage()
        );
    }
}
