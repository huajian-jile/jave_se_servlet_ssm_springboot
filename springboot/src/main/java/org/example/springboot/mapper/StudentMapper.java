package org.example.springboot.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.example.springboot.model.Student;

import java.util.List;

@Mapper
public interface StudentMapper {
    @Select("""
            select id,
                   student_no as studentNo,
                   name,
                   gender,
                   class_id as classId
            from student
            order by id desc
            limit 200
            """)
    List<Student> list();

    @Insert("""
            insert into student (student_no, name, gender, enroll_year, class_id, status)
            values (#{studentNo}, #{name}, #{gender}, 2024, #{classId}, '在读')
            """)
    int insert(Student s);
}

