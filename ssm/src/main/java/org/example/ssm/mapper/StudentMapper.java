package org.example.ssm.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.ssm.model.Student;

import java.util.List;

@Mapper
public interface StudentMapper {
    List<Student> list();

    int insert(Student s);

    int update(Student s);

    int delete(@Param("id") long id);
}

