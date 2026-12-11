package com.musicschool.exception;

/** Thrown when a scheduling rule (clash, capacity, duplicate) is violated. */
public class ScheduleConflictException extends Exception {
    public ScheduleConflictException(String message) { super(message); }
}
