package com.example.scoreservice;

public class Score {
    private Long id;
    private String studentNo;
    private String courseNo;
    private Integer score;
    private String studentName;
    private String courseName;

    public Score() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getStudentNo() { return studentNo; }
    public void setStudentNo(String studentNo) { this.studentNo = studentNo; }
    public String getCourseNo() { return courseNo; }
    public void setCourseNo(String courseNo) { this.courseNo = courseNo; }
    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }
}