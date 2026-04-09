package org.example.springboot.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.example.springboot.model.Teacher;

import java.util.List;

@Mapper
public interface TeacherMapper {
    @Select("""
            select id,
                   teacher_no as teacherNo,
                   name,
                   gender,
                   dept_group as deptGroup,
                   title,
                   hire_date as hireDate,
                   phone,
                   status
            from teacher
            order by id desc
            limit 200
            """)
    List<Teacher> list();

    @Insert("""
            insert into teacher (teacher_no, name, gender, dept_group, title, phone, status)
            values (#{teacherNo}, #{name}, #{gender}, #{deptGroup}, #{title}, #{phone}, '在职')
            """)
    int insert(Teacher t);
}

