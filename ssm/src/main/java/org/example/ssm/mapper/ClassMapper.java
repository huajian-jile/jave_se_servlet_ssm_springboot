package org.example.ssm.mapper;

import org.apache.ibatis.annotations.*;
import org.example.ssm.model.ClassInfo;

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

    @Update("""
            update class_info
            set class_name = #{className},
                grade = #{grade},
                head_teacher = #{headTeacher},
                room_location = #{roomLocation},
                capacity = #{capacity},
                status = #{status}
            where id = #{id}
            """)
    int update(ClassInfo c);

    @Delete("delete from class_info where id = #{id}")
    int delete(@Param("id") long id);
}

