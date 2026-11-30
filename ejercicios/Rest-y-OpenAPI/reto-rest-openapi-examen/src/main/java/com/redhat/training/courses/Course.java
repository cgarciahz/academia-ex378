package com.redhat.training.courses;

public class Course {

    public Long id;
    public String code;
    public String name;
    public int durationHours;

    public Course() {
    }

    public Course(Long id, String code, String name, int durationHours) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.durationHours = durationHours;
    }
}
