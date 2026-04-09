package org.example.ssm.controller;

import org.example.ssm.mapper.ClassMapper;
import org.example.ssm.model.ClassInfo;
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

    @PutMapping("/{id}")
    public int update(@PathVariable long id, @RequestBody ClassInfo c) {
        c.setId(id);
        return mapper.update(c);
    }

    @DeleteMapping("/{id}")
    public int delete(@PathVariable long id) {
        return mapper.delete(id);
    }
}


