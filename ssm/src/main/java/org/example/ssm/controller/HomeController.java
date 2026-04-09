package org.example.ssm.controller;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {
    @GetMapping(value = "/", produces = MediaType.TEXT_HTML_VALUE)
    public String home() {
        return """
                <!doctype html>
                <html lang="zh-CN">
                <head><meta charset="utf-8"/><title>SSM</title></head>
                <body>
                  <h2>SSM（Spring + SpringMVC + MyBatis）已启动</h2>
                  <ul>
                    <li><a href="/api/students" target="_blank">GET /api/students</a></li>
                    <li><a href="/api/classes" target="_blank">GET /api/classes</a></li>
                    <li><a href="/api/teachers" target="_blank">GET /api/teachers</a></li>
                    <li><a href="/api/scores/exams" target="_blank">GET /api/scores/exams</a></li>
                  </ul>
                  <p>提示：教师相关需先执行 <code>sql/upgrade_add_teacher_module.sql</code>。</p>
                </body>
                </html>
                """;
    }
}

