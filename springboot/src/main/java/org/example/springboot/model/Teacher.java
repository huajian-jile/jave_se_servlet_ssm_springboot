package org.example.springboot.model;

import java.sql.Date;

public class Teacher {
    private Long id;
    private String teacherNo;
    private String name;
    private String gender;
    private String deptGroup;
    private String title;
    private Date hireDate;
    private String phone;
    private String status;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTeacherNo() { return teacherNo; }
    public void setTeacherNo(String teacherNo) { this.teacherNo = teacherNo; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getDeptGroup() { return deptGroup; }
    public void setDeptGroup(String deptGroup) { this.deptGroup = deptGroup; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public Date getHireDate() { return hireDate; }
    public void setHireDate(Date hireDate) { this.hireDate = hireDate; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}

