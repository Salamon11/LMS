package com.tvm.controller;

import com.tvm.Client.CourseClient;
import com.tvm.DTO.*;
import com.tvm.exception.UserNotFoundException;
import com.tvm.model.Enrollment;
import com.tvm.model.Role;
import com.tvm.model.StudentInfo;
import com.tvm.repository.EnrollmentRepository;
import com.tvm.repository.StudentRepository;
import com.tvm.security.TokenValidator;
import com.tvm.service.StudentService;
import com.tvm.Client.CourseClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.batch.BatchProperties;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@RestController
public class UserController {

    @Autowired
    private StudentService studentService;

    @Autowired
    StudentRepository studentRepository;

    @Autowired
    EnrollmentRepository enrollmentRepository;

    @Autowired
    private CourseClient courseClient;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    TokenValidator tokenValidator;

    //student register -- used for student only
    @PostMapping("/student/register")
    public ResponseEntity<String> register(@RequestBody StudentDTO dto) {
        return ResponseEntity.ok(studentService.registerStudent(dto));
    }

    //login check for student/instructor -- both student and instructor
    @PostMapping("/loginCheck")
    public ResponseEntity<LoginDTO> login(@RequestBody LoginDTO loginDTO) {
        System.out.println("1");
        LoginDTO loginResponse = studentService.login(loginDTO);
        System.out.println("2");
        if (loginResponse == null) {
            System.out.println("3");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        System.out.println("4");
        return ResponseEntity.ok(loginResponse);
    }

    @GetMapping("/user/by-email")
    public ResponseEntity<LoginDTO> getUserByEmail(@RequestParam String email) {

        System.out.println(email+"welcome");

        LoginDTO dto = new LoginDTO();

        try {
            String sql = "SELECT email, password, role FROM admin WHERE email = ?";
            LoginDTO adminDto = jdbcTemplate.queryForObject(sql, new Object[]{email}, (rs, rowNum) -> {

                dto.setEmail(rs.getString("email"));
                dto.setPassword(rs.getString("password"));
                dto.setRole(Role.valueOf(rs.getString("role"))); // assuming you have a Role enum
                return dto;
            });
            return ResponseEntity.ok(adminDto);
        } catch (EmptyResultDataAccessException e) {
            // No admin found, proceed to check student
        }

        try {
            String sql1 = "SELECT email, password, role FROM instructor_info WHERE email = ?";
            LoginDTO adminDto = jdbcTemplate.queryForObject(sql1, new Object[]{email}, (rs, rowNum) -> {

                dto.setEmail(rs.getString("email"));
                dto.setPassword(rs.getString("password"));
                dto.setRole(Role.valueOf(rs.getString("role"))); // assuming you have a Role enum
                return dto;
            });
            return ResponseEntity.ok(adminDto);
        } catch (EmptyResultDataAccessException e) {
            // No admin found, proceed to check student
        }


        StudentInfo user = studentRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        dto.setEmail(user.getEmail());
        dto.setPassword(user.getPassword()); // hashed
        dto.setRole(user.getRole());

        return ResponseEntity.ok(dto);
    }


    // STUDENT only
    @PostMapping("/student/enroll/{stu_id}/{course_id}")
    public ResponseEntity<String> enrollStudent(
            @RequestHeader("Authorization") String tokenHeader,
            @PathVariable String stu_id, @PathVariable String course_id) {

        tokenValidator.validateWithRoles(tokenHeader, Set.of("ROLE_STUDENT"));
        String result = studentService.enrollCourse(stu_id, course_id);
        return ResponseEntity.ok(result);
    }

    // ADMIN, INSTRUCTOR
    @GetMapping("/enrollStu")
    public ResponseEntity<List<Enrollment>> allEnroll(@RequestHeader("Authorization") String tokenHeader) {
        tokenValidator.validateWithRoles(tokenHeader, Set.of("ROLE_ADMIN", "ROLE_INSTRUCTOR"));
        return ResponseEntity.ok(studentService.getAllEnroll());
    }

    // STUDENT, INSTRUCTOR, ADMIN
    @GetMapping("/user/enrollStu/{id}")
    public ResponseEntity<?> getEnroll(
            @RequestHeader("Authorization") String tokenHeader,
            @PathVariable String id) {

        tokenValidator.validateWithRoles(tokenHeader, Set.of("ROLE_STUDENT", "ROLE_ADMIN", "ROLE_INSTRUCTOR"));

        Optional<Enrollment> optionalEnroll = studentService.getEnrollStu(id);
        if (optionalEnroll.isEmpty()) {
            return ResponseEntity.status(404).body("Student not found with ID: " + id);
        }
        EnrollDTO dto = studentService.mapToEnrollDTO(optionalEnroll.get());
        return ResponseEntity.ok(dto);
    }

    // STUDENT, INSTRUCTOR, ADMIN
    @GetMapping("/user/{id}")
    public ResponseEntity<?> getOneStu(
            @RequestHeader("Authorization") String tokenHeader,
            @PathVariable String id) {

        tokenValidator.validateWithRoles(tokenHeader, Set.of("ROLE_STUDENT", "ROLE_ADMIN", "ROLE_INSTRUCTOR"));

        Optional<StudentInfo> optionalStudent = studentService.getStudent(id);
        if (optionalStudent.isEmpty()) {
            return ResponseEntity.status(404).body("Student not found with ID: " + id);
        }

        StudentDTO dto = studentService.mapToStudentDTO(optionalStudent.get());
        return ResponseEntity.ok(dto);
    }

    // INSTRUCTOR, ADMIN
    @GetMapping("/allStudent")
    public ResponseEntity<List<StudentInfo>> allStu(@RequestHeader("Authorization") String tokenHeader) {
        tokenValidator.validateWithRoles(tokenHeader, Set.of("ROLE_ADMIN", "ROLE_INSTRUCTOR"));
        return ResponseEntity.ok(studentService.getAllStu());
    }

    // STUDENT only
    @PutMapping("/student/updStudent/{id}")
    public ResponseEntity<String> stuUpdate(
            @RequestHeader("Authorization") String tokenHeader,
            @PathVariable String id,
            @RequestBody StudentUpdateDTO studentUpdDTO) {

        tokenValidator.validateWithRoles(tokenHeader, Set.of("ROLE_STUDENT"));

        try {
            studentService.stuUpd(id, studentUpdDTO);
            return ResponseEntity.ok("Student updated successfully");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Student not found");
        }
    }

    // ADMIN only
    @DeleteMapping("/admin/delStudent/{id}")
    public ResponseEntity<String> delStudent(
            @RequestHeader("Authorization") String tokenHeader,
            @PathVariable String id) {

        tokenValidator.validateWithRoles(tokenHeader, Set.of("ROLE_ADMIN"));

        try {
            String result = studentService.delStu(id);
            if (result.equals("Student deleted successfully")) {
                return ResponseEntity.ok(result);
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Student not found");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Something went wrong");
        }
    }

    // ADMIN only
    @GetMapping("/admin/allInstructor")
    public ResponseEntity<?> allInstructor(@RequestHeader("Authorization") String tokenHeader) {
        tokenValidator.validateWithRoles(tokenHeader, Set.of("ROLE_ADMIN"));

        String sql = "SELECT * FROM instructor_info";
        List<Map<String, Object>> instructors = jdbcTemplate.queryForList(sql);

        if (instructors.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No instructors found");
        }

        return ResponseEntity.ok(instructors);
    }

    // ADMIN only
    @PutMapping("/admin/updStuStatus/{id}/{status}")
    public ResponseEntity<?> updStuStatus(
            @RequestHeader("Authorization") String tokenHeader,
            @PathVariable String id,
            @PathVariable String status) {

        tokenValidator.validateWithRoles(tokenHeader, Set.of("ROLE_ADMIN"));

        try {
            String updateStatus = studentService.updStatus(id, status);
            return ResponseEntity.ok(updateStatus);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Student ID not found");
        }
    }

    // ADMIN only
    @PutMapping("/admin/updEnrStatus/{id}/{status}")
    public ResponseEntity<?> updEnrStatus(
            @RequestHeader("Authorization") String tokenHeader,
            @PathVariable String id,
            @PathVariable String status) {

        tokenValidator.validateWithRoles(tokenHeader, Set.of("ROLE_ADMIN"));

        try {
            String updateStatus = studentService.updEnrStatus(id, status);
            return ResponseEntity.ok(updateStatus);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Enrolled ID not found");
        }
    }

    // INSTRUCTOR, ADMIN
    @GetMapping("/{id}")
    public ResponseEntity<?> getOneInst(
            @RequestHeader("Authorization") String tokenHeader,
            @PathVariable String id) {

        tokenValidator.validateWithRoles(tokenHeader, Set.of("ROLE_ADMIN", "ROLE_INSTRUCTOR"));

        try {
            Map<String, Object> instructor = studentService.instGet(id);
            return ResponseEntity.ok(instructor);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Instructor ID not found");
        }
    }

    // INSTRUCTOR only
    @PutMapping("/instructor/updInstructor/{id}")
    public ResponseEntity<String> instUpdate(
            @RequestHeader("Authorization") String tokenHeader,
            @PathVariable String id,
            @RequestBody InstructorUpdateDTO instructorUpdateDTO) {

        tokenValidator.validateWithRoles(tokenHeader, Set.of("ROLE_INSTRUCTOR"));

        try {
            String result = studentService.instUpd(id, instructorUpdateDTO);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Instructor ID not found");
        }
    }

    // ADMIN only
    @DeleteMapping("/admin/delInstructor/{id}")
    public ResponseEntity<String> delInstructor(
            @RequestHeader("Authorization") String tokenHeader,
            @PathVariable String id) {

        tokenValidator.validateWithRoles(tokenHeader, Set.of("ROLE_ADMIN"));

        try {
            String result = studentService.delInst(id);
            if (result.equals("Instructor deleted successfully")) {
                return ResponseEntity.ok(result);
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(result);
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Something went wrong");
        }
    }

    // INSTRUCTOR, ADMIN, STUDENT
    @GetMapping("/all")
    public ResponseEntity<List<CourseDTO>> fetchAllCourses(@RequestHeader("Authorization") String tokenHeader) {
        tokenValidator.validateWithRoles(tokenHeader, Set.of("ROLE_STUDENT","ROLE_ADMIN", "ROLE_INSTRUCTOR"));
        return ResponseEntity.ok(courseClient.getAllCourses());
    }

    // INSTRUCTOR, ADMIN, STUDENT
    @GetMapping("/getCourse/{id}")
    public ResponseEntity<CourseDTO> fetchCourseById(
            @RequestHeader("Authorization") String tokenHeader,
            @PathVariable("id") String courseId) {

        tokenValidator.validateWithRoles(tokenHeader, Set.of("ROLE_STUDENT","ROLE_ADMIN", "ROLE_INSTRUCTOR"));
        return ResponseEntity.ok(courseClient.getCourseById(courseId));
    }

    // STUDENT, ADMIN, INSTRUCTOR
    @GetMapping("/api/enrollments/status")
    public ResponseEntity<String> getEnrollmentStatus(
            @RequestHeader("Authorization") String tokenHeader,
            @RequestParam String studentId,
            @RequestParam String courseId) {

        tokenValidator.validateWithRoles(tokenHeader, Set.of("ROLE_STUDENT", "ROLE_ADMIN", "ROLE_INSTRUCTOR"));

        Optional<Enrollment> enrollment = enrollmentRepository
                .findByStudent_StudentIdAndCourseId(studentId, courseId);

        if (enrollment.isPresent()) {
            return ResponseEntity.ok(enrollment.get().getStatus());
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Enrollment not found for given student and course.");
        }
    }

    // STUDENT
    @GetMapping("/student-name/{studentId}")
    public ResponseEntity<String> getStudentName(
            @RequestHeader("Authorization") String tokenHeader,
            @PathVariable String studentId) {

        tokenValidator.validateWithRoles(tokenHeader, Set.of("STUDENT"));
        StudentInfo student = studentRepository.findByStudentId(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        return ResponseEntity.ok(student.getStudentName());
    }

    // STUDENT
    @GetMapping("/email-name/{studentId}")
    public ResponseEntity<String> getEmailName(
            @RequestHeader("Authorization") String tokenHeader,
            @PathVariable String studentId) {

        tokenValidator.validateWithRoles(tokenHeader, Set.of("ROLE_STUDENT"));
        return studentRepository.findByStudentId(studentId)
                .map(student -> ResponseEntity.ok(student.getEmail()))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).body("Email not found"));
    }

    // ALL ROLES (for homepage view)
    @GetMapping("/courses")
    public ResponseEntity<List<CourseDTO>> viewCourses(@RequestHeader("Authorization") String tokenHeader) {
        tokenValidator.validateWithRoles(tokenHeader, Set.of("ROLE_ADMIN", "ROLE_INSTRUCTOR", "ROLE_STUDENT"));
        return ResponseEntity.ok(courseClient.getAllCourses());
    }
}


