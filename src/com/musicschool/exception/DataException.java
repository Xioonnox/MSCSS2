package com.musicschool.exception;

/** Thrown when data cannot be read, written or saved (duplicate, record in use, file error). */
public class DataException extends Exception {
    public DataException(String message) { super(message); }
    public DataException(String message, Throwable cause) { super(message, cause); }
}
