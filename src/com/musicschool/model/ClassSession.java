package com.musicschool.model;

import java.time.DayOfWeek;
import java.time.LocalTime;

/** A weekly recurring class held by a teacher in a room. */
public class ClassSession implements Schedulable {
    private int id;
    private String title;
    private int teacherId;
    private int roomId;
    private int instrumentId;
    private DayOfWeek day;
    private LocalTime start;
    private LocalTime end;
    private int maxStudents;
    private String teacherName;
    private String roomName;
    private String instrumentName;

    public ClassSession() { }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public int getTeacherId() { return teacherId; }
    public void setTeacherId(int teacherId) { this.teacherId = teacherId; }
    public int getRoomId() { return roomId; }
    public void setRoomId(int roomId) { this.roomId = roomId; }
    public int getInstrumentId() { return instrumentId; }
    public void setInstrumentId(int instrumentId) { this.instrumentId = instrumentId; }
    public int getMaxStudents() { return maxStudents; }
    public void setMaxStudents(int maxStudents) { this.maxStudents = maxStudents; }
    public String getTeacherName() { return teacherName; }
    public void setTeacherName(String teacherName) { this.teacherName = teacherName; }
    public String getRoomName() { return roomName; }
    public void setRoomName(String roomName) { this.roomName = roomName; }
    public String getInstrumentName() { return instrumentName; }
    public void setInstrumentName(String instrumentName) { this.instrumentName = instrumentName; }

    @Override public DayOfWeek getDay() { return day; }
    @Override public LocalTime getStart() { return start; }
    @Override public LocalTime getEnd() { return end; }
    public void setDay(DayOfWeek day) { this.day = day; }
    public void setStart(LocalTime start) { this.start = start; }
    public void setEnd(LocalTime end) { this.end = end; }

    @Override
    public String toString() { return title + " - " + day + " " + start; }
}
