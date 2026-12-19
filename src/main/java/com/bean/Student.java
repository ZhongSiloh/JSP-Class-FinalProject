package com.bean;

public class Student {
    private String id;
    private String name;
    private String gender;
    private String studentId;

    public Student(String id, String name, String gender, String studentId) {
        this.id = id;
        this.name = name;
        this.gender = gender;
        this.studentId = studentId;
    }

    public Student() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }
}
