package org.example.ssm.controller;

import org.example.ssm.mapper.TeacherMapper;
import org.example.ssm.model.Teacher;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/teachers")
public class TeacherController {
    private final TeacherMapper mapper;

    public TeacherController(TeacherMapper mapper) {
        this.mapper = mapper;
    }

    @GetMapping
    public List<Teacher> list() {
        return mapper.list();
    }

    @PostMapping
    public int create(@RequestBody Teacher t) {
        if (t.getStatus() == null || t.getStatus().isBlank()) t.setStatus("在职");
        if (t.getGender() == null || t.getGender().isBlank()) t.setGender("男");
        return mapper.insert(t);
    }

    @PutMapping("/{id}")
    public int update(@PathVariable long id, @RequestBody Teacher t) {
        t.setId(id);
        return mapper.update(t);
    }

    @DeleteMapping("/{id}")
    public int delete(@PathVariable long id) {
        return mapper.delete(id);
    }
}

