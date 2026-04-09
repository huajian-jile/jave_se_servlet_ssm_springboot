package org.example.ssm.model;

import java.math.BigDecimal;

public class ScoreUpsert {
    private Long examSubjectId;
    private Long studentId;
    private BigDecimal scoreValue;

    public Long getExamSubjectId() { return examSubjectId; }
    public void setExamSubjectId(Long examSubjectId) { this.examSubjectId = examSubjectId; }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public BigDecimal getScoreValue() { return scoreValue; }
    public void setScoreValue(BigDecimal scoreValue) { this.scoreValue = scoreValue; }
}

