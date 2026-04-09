package org.example.springboot.controller;

import org.example.springboot.mapper.ClassMapper;
import org.example.springboot.model.ClassInfo;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/classes")
public class ClassController {
    private final ClassMapper mapper;

    public ClassController(ClassMapper mapper) {
        this.mapper = mapper;
    }

    @GetMapping
    public List<ClassInfo> list() {
        return mapper.list();
    }

    @PostMapping
    public int create(@RequestBody ClassInfo c) {
        return mapper.insert(c);
    }
}

