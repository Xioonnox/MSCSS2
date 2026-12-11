package com.musicschool.model;

public class Student extends Person {
    public Student() { }
    public Student(String name, String phone, String email) { super(name, phone, email); }
    public Student(int id, String name, String phone, String email) { super(id, name, phone, email); }

    @Override
    public String getRole() { return "Student"; }
}
