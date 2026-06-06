package com.example.Exam_Service.client;

import com.example.Exam_Service.dto.CourseDTO;
import com.example.Exam_Service.dto.ModuleDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "course-service", url = "${course-service.url}") // or use service discovery name
public interface CourseClient {

    @GetMapping("/api/courses/{id}")
    CourseDTO getCourseById(@PathVariable("id") Long id);

    @GetMapping("/api/modules/single/{id}")
    ModuleDTO getModuleById(@PathVariable("id") Long id);
}