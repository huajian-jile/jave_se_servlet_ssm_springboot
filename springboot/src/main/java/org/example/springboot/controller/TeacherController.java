package org.example.springboot.controller;

import org.example.springboot.mapper.TeacherMapper;
import org.example.springboot.model.Teacher;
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
        return mapper.insert(t);
    }
}

