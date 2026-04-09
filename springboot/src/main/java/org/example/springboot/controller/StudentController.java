package org.example.springboot.controller;

import org.example.springboot.mapper.StudentMapper;
import org.example.springboot.model.Student;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/students")
public class StudentController {
    private final StudentMapper mapper;

    public StudentController(StudentMapper mapper) {
        this.mapper = mapper;
    }

    @GetMapping
    public List<Student> list() {
        return mapper.list();
    }

    @PostMapping
    public int create(@RequestBody Student s) {
        return mapper.insert(s);
    }
}

