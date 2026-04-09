package org.example.springboot.model;

public class Student {
    private Long id;
    private String studentNo;
    private String name;
    private String gender;
    private Long classId;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getStudentNo() { return studentNo; }
    public void setStudentNo(String studentNo) { this.studentNo = studentNo; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public Long getClassId() { return classId; }
    public void setClassId(Long classId) { this.classId = classId; }
}

