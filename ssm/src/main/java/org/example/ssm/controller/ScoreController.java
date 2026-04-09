package org.example.ssm.controller;

import org.example.ssm.mapper.ScoreMapper;
import org.example.ssm.model.ScoreUpsert;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/scores")
public class ScoreController {
    private final ScoreMapper mapper;

    public ScoreController(ScoreMapper mapper) {
        this.mapper = mapper;
    }

    @GetMapping("/exams")
    public List<Map<String, Object>> exams() {
        return mapper.listExams();
    }

    @GetMapping("/subjects")
    public List<Map<String, Object>> subjects(@RequestParam long examId) {
        return mapper.listSubjects(examId);
    }

    @GetMapping
    public List<Map<String, Object>> listByExam(@RequestParam long examId) {
        return mapper.listByExam(examId);
    }

    @PostMapping
    public int upsert(@RequestBody ScoreUpsert s) {
        return mapper.upsert(s);
    }

    @DeleteMapping
    public int delete(@RequestParam long examSubjectId, @RequestParam long studentId) {
        return mapper.delete(examSubjectId, studentId);
    }
}

