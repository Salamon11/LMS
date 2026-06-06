package com.tvm.service;

import com.tvm.DTO.*;
import com.tvm.model.Enrollment;
import com.tvm.model.Role;
import com.tvm.model.StudentInfo;
import com.tvm.repository.EnrollmentRepository;
import com.tvm.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class StudentService {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private EnrollmentRepository enrollRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    //register student
    public String registerStudent(StudentDTO dto) {

        //used to get last student id
        String lastId = studentRepository.findLastStudentId();
        int nextIdNumber = 1;

        if (lastId != null && lastId.startsWith("stu")) {
            String numberPart = lastId.substring(3);
            try {
                nextIdNumber = Integer.parseInt(numberPart) + 1;
            } catch (NumberFormatException e) {
                nextIdNumber = 1;
            }
        }
        String newStudentId = "stu" + nextIdNumber;

        StudentInfo student = new StudentInfo();
        student.setStudentId(newStudentId);
        student.setStudentName(dto.getStudentName());
        student.setPassword(dto.getPassword());
        student.setEmail(dto.getEmail());
        student.setPhoneNumber(dto.getPhone_number());
        student.setGender(dto.getGender());
        student.setDob(dto.getDob());
        student.setRole(dto.getRole());

        studentRepository.save(student); // saves both due to cascade

        return "Student registered with ID: " + newStudentId;
    }

    //fetch student details -- STEP 2
    public StudentDTO mapToStudentDTO(StudentInfo student) {
        StudentDTO dto = new StudentDTO();
        dto.setStudentId(student.getStudentId());
        dto.setStudentName(student.getStudentName());
        dto.setEmail(student.getEmail());
        dto.setPassword(student.getPassword());
        dto.setPhone_number(student.getPhoneNumber());
        dto.setGender(student.getGender());
        dto.setDob(student.getDob());
        dto.setStatus(student.getStatus());
        dto.setRole(student.getRole());

        return dto;
    }

    //fetch student details -- STEP 1
    public Optional<StudentInfo> getStudent(String id) {
        return studentRepository.findById(id);
    }

    //fetch enroll details -- STEP - 2
    public EnrollDTO mapToEnrollDTO(Enrollment enrollment)
    {
        EnrollDTO dto = new EnrollDTO();
        dto.setEnrollment_id(enrollment.getEnrollmentId());
        dto.setStudent_id(enrollment.getStudent().getStudentId());
        dto.setCourse_id(enrollment.getCourseId());
        dto.setEnrollment_date(enrollment.getEnrollmentDate());
        dto.setStatus(enrollment.getStatus());

        return dto;
    }

    //fetch enroll details -- STEP : 1
    public Optional<Enrollment> getEnrollStu(String id) {
        return enrollRepository.findByStudent_StudentId(id);
    }

    //login check for student/instructor
    public LoginDTO login(LoginDTO loginDTO) {
        String email = loginDTO.getEmail();
        String rawPassword = loginDTO.getPassword();

        // 1. Check for admin
        String sql = "SELECT password FROM admin WHERE email = ?";
        try {
            String storedPassword = jdbcTemplate.queryForObject(sql, String.class, email);

            if (rawPassword.equals(storedPassword)) {
                LoginDTO dto = new LoginDTO();
                dto.setEmail(email);
                dto.setRole(Role.ADMIN);
                return dto;
            }
        } catch (EmptyResultDataAccessException e) {
            // No instructor found
        }

        // 2. Check Student
        Optional<StudentInfo> studentOpt = studentRepository.findByEmail(email);
        if (studentOpt.isPresent()) {
            StudentInfo student = studentOpt.get();

            // Compare plain passwords
            if (rawPassword.equals(student.getPassword())) {
                LoginDTO dto = new LoginDTO();
                dto.setEmail(student.getEmail());
                dto.setRole(Role.STUDENT);
                return dto;
            }
            return null; // wrong password
        }

        // 3. Check Instructor using JDBC
        String sql1 = "SELECT password FROM instructor_info WHERE email = ?";
        try {
            String storedPassword = jdbcTemplate.queryForObject(sql1, String.class, email);

            if (rawPassword.equals(storedPassword)) {
                LoginDTO dto = new LoginDTO();
                dto.setEmail(email);
                dto.setRole(Role.INSTRUCTOR);
                return dto;
            }
        } catch (EmptyResultDataAccessException e) {
            // No instructor found
        }

        // 4. No match found
        return null;
    }

    //update details for student
    public void stuUpd(String id, StudentUpdateDTO studentUpdDTO) {
        StudentInfo student=studentRepository.findById(id).
                orElseThrow(()->new RuntimeException("Student not found"));
        student.setEmail(studentUpdDTO.getEmail());
        student.setPassword(studentUpdDTO.getPassword());
        student.setPhoneNumber(studentUpdDTO.getPhone_number());
        studentRepository.save(student);
    }

    //delete student details by id
    public String delStu(String id) {
        boolean result = studentRepository.existsById(id);

        if (!result) {
            return "Student not found";
        }

        studentRepository.deleteById(id);
        return "Student deleted successfully";
    }

    //update details for instructor by using JDBCTemplate
    public String instUpd(String id, InstructorUpdateDTO instructorUpdateDTO) {
        String sql = "UPDATE instructor_info SET email = ?, password = ?, phone_number = ?, experience = ? WHERE instructor_id = ?";

        int count = jdbcTemplate.update(
                sql,
                instructorUpdateDTO.getEmail(),
                instructorUpdateDTO.getPassword(),
                instructorUpdateDTO.getPhone_number(),
                instructorUpdateDTO.getExperience(),
                id
        );

        if (count > 0) {
            return "Instructor updated successfully";
        }
        return "Instructor not found";
    }

    //delete instructor details by using JDBCTemplate
    public String delInst(String id) {

        String sql="DELETE FROM instructor_info WHERE instructor_id=?";
        int count=jdbcTemplate.update(sql,id);

        if(count>0){
            return "Instructor deleted successfully";
        }
        return "Instructor not found";
    }

    //stored data in enrollment
    public String enrollCourse(String stuId, String courseId) {
        String sql = "select status from student_info where student_id=?";
        String status = jdbcTemplate.queryForObject(sql, String.class, stuId);

        if (!"ACTIVE".equalsIgnoreCase(status)) {
            return "Enrollment failed: Student is not approved";
        }

        // used to get last enrollment id
        String lastEnrollId = enrollRepository.findLastEnrollId();
        int nextEnrollId = 1;

        if (lastEnrollId != null && lastEnrollId.startsWith("enr")) {
            String num = lastEnrollId.substring(3);
            try {
                nextEnrollId = Integer.parseInt(num) + 1;
            } catch (NumberFormatException e) {
                nextEnrollId = 1;
            }
        }

        String newEnrollId = "enr" + nextEnrollId;

        LocalDateTime localDateTime = LocalDateTime.now();

        // Insert into enrollment table
        String insert = "insert into enrollment(enrollment_id, enrollment_date, student_id, status,course_id) values (?,?, ?, ?, ?)";
        jdbcTemplate.update(insert, newEnrollId, localDateTime, stuId, "PENDING",courseId); // ✅ correct order

        return "Enrolled successfully";
    }

    //fetch instructor by id
    public Map<String, Object> instGet(String id) {
        String sql = "select * from instructor_info where instructor_id=?";
        return jdbcTemplate.queryForMap(sql, id);
    }

    //fetch all student
    public List<StudentInfo> getAllStu() {
        return studentRepository.findAll();
    }

    //fetch all available enrolled
    public List<Enrollment> getAllEnroll() {
        return enrollRepository.findAll();
    }

    //fetch enrolled student by using student id
    public Optional<Enrollment> getEnroll(String id) {
        return enrollRepository.findByStudent_StudentId(id);
    }

    //update student status -- for admin
    public String updStatus(String id, String status) {

        String sql = "SELECT status FROM student_info WHERE student_id = ?";
        String oldStatus = jdbcTemplate.queryForObject(sql, String.class, id);
        System.out.println("Status from DB: " + oldStatus);

        String sql1 = "UPDATE student_info SET status= ? WHERE student_id = ?";
        int count = jdbcTemplate.update(sql1,status,id);

        if (count > 0) {
            return "Student status successfully: "+oldStatus+" to "+status;
        }
        return "Student not found";
    }

    //update enrolled student status -- for admin
    public String updEnrStatus(String id, String status) {

        String sql = "SELECT status FROM enrollment WHERE enrollment_id = ?";
        String oldStatus = jdbcTemplate.queryForObject(sql, String.class, id);
        System.out.println("Status from DB: " + oldStatus);

        String sql1 = "UPDATE enrollment SET status= ? WHERE enrollment_id = ?";
        int count = jdbcTemplate.update(sql1,status,id);

        if (count > 0) {
            return "Enrollment status successfully: "+oldStatus+" to "+status;
        }
        return "Enrollment Id not found";
    }

}
