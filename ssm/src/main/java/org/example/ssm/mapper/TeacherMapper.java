package org.example.ssm.mapper;

import org.apache.ibatis.annotations.*;
import org.example.ssm.model.Teacher;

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
            limit 500
            """)
    List<Teacher> list();

    @Insert("""
            insert into teacher (teacher_no, name, gender, dept_group, title, hire_date, phone, status)
            values (#{teacherNo}, #{name}, #{gender}, #{deptGroup}, #{title}, #{hireDate}, #{phone}, #{status})
            """)
    int insert(Teacher t);

    @Update("""
            update teacher
            set teacher_no = #{teacherNo},
                name = #{name},
                gender = #{gender},
                dept_group = #{deptGroup},
                title = #{title},
                hire_date = #{hireDate},
                phone = #{phone},
                status = #{status}
            where id = #{id}
            """)
    int update(Teacher t);

    @Delete("delete from teacher where id = #{id}")
    int delete(@Param("id") long id);
}

