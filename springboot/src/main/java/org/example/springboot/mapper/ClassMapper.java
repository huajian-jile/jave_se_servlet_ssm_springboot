package org.example.springboot.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.example.springboot.model.ClassInfo;

import java.util.List;

@Mapper
public interface ClassMapper {
    @Select("""
            select id,
                   class_name as className,
                   grade,
                   head_teacher as headTeacher,
                   room_location as roomLocation,
                   capacity,
                   status
            from class_info
            order by grade, class_name
            """)
    List<ClassInfo> list();

    @Insert("""
            insert into class_info (class_name, grade, head_teacher, room_location, capacity, status)
            values (#{className}, #{grade}, #{headTeacher}, #{roomLocation}, #{capacity}, '在读')
            """)
    int insert(ClassInfo c);
}

