package org.example.ssm.controller;

import org.example.ssm.mapper.StudentMapper;
import org.example.ssm.model.Student;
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

    @PutMapping("/{id}")
    public int update(@PathVariable long id, @RequestBody Student s) {
        s.setId(id);
        return mapper.update(s);
    }

    @DeleteMapping("/{id}")
    public int delete(@PathVariable long id) {
        return mapper.delete(id);
    }
}

