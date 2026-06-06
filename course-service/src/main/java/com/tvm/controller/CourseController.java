package com.tvm.controller;

import com.tvm.dto.CourseDTO;
import com.tvm.dto.ModuleRequestDTO;
import com.tvm.dto.ModuleResponseDTO;
import com.tvm.security.TokenValidator;
import com.tvm.service.CourseService;
import com.tvm.service.ModuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/courses")

public class CourseController {

    @Autowired
    private CourseService courseService;
    @Autowired
    private TokenValidator tokenValidator;

//    private static final Set<String> ALLOWED_ROLES = Set.of("ROLE_ADMIN", "ROLE_INSTRUCTOR");


    @PostMapping
    public ResponseEntity<CourseDTO> createCourse(@RequestHeader("Authorization") String tokenHeader,
                                                  @RequestBody CourseDTO dto) {
        tokenValidator.validateWithRoles(tokenHeader, Set.of("ROLE_ADMIN", "ROLE_INSTRUCTOR"));
        return ResponseEntity.ok(courseService.createCourse(dto));
    }

    @GetMapping
    public ResponseEntity<List<CourseDTO>> getAllCourses(@RequestHeader("Authorization") String tokenHeader) {
        tokenValidator.validateWithRoles(tokenHeader, Set.of("ROLE_ADMIN", "ROLE_INSTRUCTOR"));
        return ResponseEntity.ok(courseService.getAllCourses());
    }

    @PutMapping("/{id}")
    public ResponseEntity<CourseDTO> update(@PathVariable Long id,
                                            @RequestBody CourseDTO dto,
                                            @RequestHeader("Authorization") String tokenHeader) {
        tokenValidator.validateWithRoles(tokenHeader, Set.of("ROLE_ADMIN", "ROLE_INSTRUCTOR"));
        return ResponseEntity.ok(courseService.updateCourse(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id,
                                       @RequestHeader("Authorization") String tokenHeader) {
        tokenValidator.validateWithRoles(tokenHeader, Set.of("ROLE_ADMIN", "ROLE_INSTRUCTOR"));
        courseService.deleteCourse(id);
        return ResponseEntity.noContent().build();
    }
    // CourseController.java

    @GetMapping("/{id}")

    public ResponseEntity<CourseDTO> getCourseById(@PathVariable Long id) {
        return ResponseEntity.ok(courseService.getCourseById(id));
    }

}
