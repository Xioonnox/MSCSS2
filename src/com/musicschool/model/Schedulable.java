package com.musicschool.model;

import java.time.DayOfWeek;
import java.time.LocalTime;

/** Anything that occupies a weekly time slot. */
public interface Schedulable {
    DayOfWeek getDay();
    LocalTime getStart();
    LocalTime getEnd();

    default boolean overlaps(Schedulable other) {
        return getDay() == other.getDay()
                && getStart().isBefore(other.getEnd())
                && other.getStart().isBefore(getEnd());
    }
}
