package org.example.springboot.model;

public class ClassInfo {
    private Long id;
    private String className;
    private String grade;
    private String headTeacher;
    private String roomLocation;
    private Integer capacity;
    private String status;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }
    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }
    public String getHeadTeacher() { return headTeacher; }
    public void setHeadTeacher(String headTeacher) { this.headTeacher = headTeacher; }
    public String getRoomLocation() { return roomLocation; }
    public void setRoomLocation(String roomLocation) { this.roomLocation = roomLocation; }
    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}

