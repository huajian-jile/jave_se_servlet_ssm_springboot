package org.example.ssm.mapper;

import org.apache.ibatis.annotations.*;
import org.example.ssm.model.ScoreUpsert;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Mapper
public interface ScoreMapper {
    @Select("""
            select e.id as examId,
                   e.exam_name as examName,
                   es.id as examSubjectId,
                   es.subject_name as subjectName,
                   s.id as studentId,
                   s.student_no as studentNo,
                   s.name as studentName,
                   sc.score_value as scoreValue
            from exam e
            join exam_subject es on es.exam_id = e.id
            join student s on 1=1
            left join exam_score sc
              on sc.exam_subject_id = es.id
             and sc.student_id = s.id
            where e.id = #{examId}
            order by es.subject_name, s.student_no
            """)
    List<Map<String, Object>> listByExam(@Param("examId") long examId);

    @Insert("""
            insert into exam_score (exam_subject_id, student_id, score_value)
            values (#{examSubjectId}, #{studentId}, #{scoreValue})
            on duplicate key update score_value = values(score_value)
            """)
    int upsert(ScoreUpsert s);

    @Delete("delete from exam_score where exam_subject_id = #{examSubjectId} and student_id = #{studentId}")
    int delete(@Param("examSubjectId") long examSubjectId, @Param("studentId") long studentId);

    @Select("""
            select e.id as examId, e.exam_name as examName
            from exam e
            order by e.id desc
            """)
    List<Map<String, Object>> listExams();

    @Select("""
            select es.id as examSubjectId, es.subject_name as subjectName, es.full_score as fullScore, es.weight as weight
            from exam_subject es
            where es.exam_id = #{examId}
            order by es.subject_name
            """)
    List<Map<String, Object>> listSubjects(@Param("examId") long examId);
}

