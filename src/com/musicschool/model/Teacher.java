package com.musicschool.model;

public class Teacher extends Person {
    private int instrumentId;
    private String instrumentName;

    public Teacher() { }
    public Teacher(String name, String phone, String email, int instrumentId) {
        super(name, phone, email);
        this.instrumentId = instrumentId;
    }
    public Teacher(int id, String name, String phone, String email, int instrumentId, String instrumentName) {
        super(id, name, phone, email);
        this.instrumentId = instrumentId;
        this.instrumentName = instrumentName;
    }

    @Override
    public String getRole() { return "Teacher"; }

    public int getInstrumentId() { return instrumentId; }
    public void setInstrumentId(int instrumentId) { this.instrumentId = instrumentId; }
    public String getInstrumentName() { return instrumentName; }

    @Override
    public String toString() { return getName() + " (" + instrumentName + ")"; }
}
