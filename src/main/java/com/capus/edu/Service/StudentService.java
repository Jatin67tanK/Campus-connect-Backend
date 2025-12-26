package com.capus.edu.Service;

import com.capus.edu.DTO.ResponseDTO;
import com.capus.edu.DTO.StudentDTO;
import com.capus.edu.Exceptions.NotFoundException;
import com.capus.edu.Model.ClassesMaster;
import com.capus.edu.Model.Role;
import com.capus.edu.Model.StudentProfile;
import com.capus.edu.Model.User;
import com.capus.edu.Repository.ClassesMasterRepo;
import com.capus.edu.Repository.StudentRepo;
import com.capus.edu.Repository.UserRepo;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class StudentService {

    @Autowired
    StudentRepo studentRepo;

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private ClassesMasterRepo classMasterRepo;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Transactional
    public void deactivateStudent(Long studentId) {
        StudentProfile student = studentRepo.findById(studentId)
                .orElseThrow(() -> new NotFoundException("Student not found"));

        student.setActive(false);
        studentRepo.save(student);
    }

    @Transactional
    public ResponseDTO createStudent(StudentDTO dto) {

        //  Generate username and password
        String username = generateUsername(dto.getFirstName(), dto.getLastName(), dto.getPhone());
        String rawPassword = generatePassword(dto.getFirstName(), dto.getLastName(), dto.getPhone());

        if (userRepo.existsByUsername(username)) {
            return ResponseDTO.error("Username already exists: " + username, null);
        }

        //  Save User
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setRole(Role.STUDENT);
        user = userRepo.save(user);

        //  Fetch Class
        ClassesMaster classesMaster = classMasterRepo.findById(dto.getClassId())
                .orElseThrow(() -> new NotFoundException("Class not found"));

        //  Section-wise Roll Number
        Integer rollNo = generateRollNo(classesMaster);

        // Generate studentId like YYYYNNN
        Long studentId = generateStudentId();

        // Save Student
        StudentProfile student = new StudentProfile();
        student.setStudentId(studentId);
        student.setUser(user);
        student.setClassMaster(classesMaster);
        student.setRollNo(rollNo);
        student.setFirstName(dto.getFirstName());
        student.setLastName(dto.getLastName());
        student.setFatherName(dto.getFatherName());
        student.setMotherName(dto.getMotherName());
        student.setEmail(dto.getEmail());
        student.setPhone(dto.getPhone());
        student.setActive(true);
        studentRepo.save(student);

        return ResponseDTO.success(
                "Student created successfully",
                "Username: " + username + ", Roll No: " + rollNo + ", StudentId: " + studentId
        );
    }

    // Section-wise Roll Number
    private Integer generateRollNo(ClassesMaster classMaster) {
        long count = studentRepo.countByClassMaster(classMaster);
        return (int) count + 1;
    }
    private String generatePassword(String firstName, String lastName, String phone) {
        return firstName.substring(0, 2) + lastName.substring(lastName.length() - 2) + "@" + phone.substring(phone.length() - 4);
    }

    private String generateUsername(String firstName, String lastName, String phone) {
        return (firstName.substring(0, 1) + lastName.substring(0, 1) + phone.substring(phone.length() - 2)).toLowerCase();
    }

    private Long generateStudentId() {
        int year = java.time.Year.now().getValue();

        // Count total students to get sequence
        long totalStudents = studentRepo.count() + 1; // 1 for first student

        String idStr = year + String.format("%03d", totalStudents);
        return Long.parseLong(idStr);
    }

    public ResponseDTO getStudentById(Long studentId) {

        StudentProfile student = studentRepo.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        return ResponseDTO.success("Student fetched successfully", student);
    }

    public ResponseDTO getStudentsByClass(Long classId, Boolean active) {

        ClassesMaster classMaster = classMasterRepo.findById(classId)
                .orElseThrow(() -> new RuntimeException("Class not found"));

        return ResponseDTO.success(
                "Students fetched successfully",
                studentRepo.findByClassMasterAndActive(classMaster, active)
        );
    }

    public ResponseDTO getActiveStudents() {
        return ResponseDTO.success(
                "Active students list",
                studentRepo.findByActiveTrue()
        );
    }

}
