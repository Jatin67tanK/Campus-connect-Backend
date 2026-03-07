package com.capus.edu.Service;

import com.capus.edu.DTO.FeedbackDTO;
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
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;
@Service
@AllArgsConstructor
public class StudentService {

    private final StudentRepo studentRepo;
    private final UserRepo userRepo;
    private final ClassesMasterRepo classMasterRepo;
    private final EmailService emailService;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Transactional
    public ResponseDTO createStudent(StudentDTO dto) {

        // ── 1. CLASS EXISTS (no ghost admissions) ──────────────────────────────
        ClassesMaster classMaster = classMasterRepo.findById(dto.getClassId())
                .orElseThrow(() -> new NotFoundException("Class not found. Cannot admit student to a non-existent class."));

        // ── 2. CLASS CAPACITY CHECK ────────────────────────────────────────────
        long currentCount = studentRepo.countByClassMaster(classMaster);
        if (currentCount >= classMaster.getMaxCapacity()) {
            return ResponseDTO.error(
                    "Class is full. Max capacity of " + classMaster.getMaxCapacity() +
                            " reached for " + classMaster.getCourse().getCourseName() +
                            " Sem " + classMaster.getSemester() +
                            " Section " + classMaster.getSection(), null
            );
        }

        // ── 3. EMAIL UNIQUENESS ────────────────────────────────────────────────
        if (studentRepo.existsByEmail(dto.getEmail())) {
            return ResponseDTO.error("Email already registered: " + dto.getEmail(), null);
        }

        if (userRepo.existsByEmail(dto.getEmail())) {
            return ResponseDTO.error("Email already registered: " + dto.getEmail(), null);
        }

        // ── 4. PHONE UNIQUENESS ────────────────────────────────────────────────
        if (studentRepo.existsByPhone(dto.getPhone())) {
            return ResponseDTO.error("Phone already registered: " + dto.getPhone(), null);
        }

        // ── 5. GENERATE USERNAME + PASSWORD ───────────────────────────────────
        String username = generateUsername(dto.getFirstName(), dto.getLastName(), dto.getPhone());
        String rawPassword = generatePassword(dto.getFirstName(), dto.getLastName(), dto.getPhone());

        // Username collision: append random suffix if taken
        if (userRepo.existsByUsername(username)) {
            username = username + (int)(Math.random() * 90 + 10); // e.g. mj4523
        }

        // ── 6. ROLL NUMBER (resets per class) ─────────────────────────────────
        // Count active + inactive students in THIS specific class
        Integer rollNo = (int) currentCount + 1;

        // ── 7. STUDENT ID (year + 3-digit sequence) ───────────────────────────
        Long studentId = generateStudentId();

        // ── 8. SAVE USER ──────────────────────────────────────────────────────
        User user = new User();
        user.setUsername(username);
        user.setEmail(dto.getEmail());
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setRole(Role.STUDENT);
        user = userRepo.save(user);

        // ── 9. SAVE STUDENT PROFILE ───────────────────────────────────────────
        StudentProfile student = new StudentProfile();
        student.setStudentId(studentId);
        student.setUser(user);
        student.setClassMaster(classMaster);
        student.setRollNo(rollNo);
        student.setFirstName(dto.getFirstName());
        student.setLastName(dto.getLastName());
        student.setFatherName(dto.getFatherName());
        student.setMotherName(dto.getMotherName());
        student.setEmail(dto.getEmail());
        student.setPhone(dto.getPhone());
        student.setActive(true);
        studentRepo.save(student);

        // ── 10. RETURN CREDENTIALS ────────────────────────────────────────────
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("studentId", studentId);
        result.put("rollNo", rollNo);
        result.put("username", username);
        result.put("password", rawPassword);
        result.put("course", classMaster.getCourse().getCourseName());
        result.put("semester", classMaster.getSemester());
        result.put("section", classMaster.getSection());

        // ── 11. SEND ADMISSION EMAIL ──────────────────────────────────────────
//        emailService.sendStudentAdmissionEmail(
//                dto.getEmail(),
//                dto.getFirstName() + " " + dto.getLastName(),
//                result
//        );

        return ResponseDTO.success("Student created successfully", result);
    }

    @Transactional
    public void deactivateStudent(Long studentId) {
        StudentProfile student = studentRepo.findById(studentId)
                .orElseThrow(() -> new NotFoundException("Student not found"));
        student.setActive(false);
        studentRepo.save(student);
    }

    public ResponseDTO getStudentById(Long studentId) {
        StudentProfile student = studentRepo.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        return ResponseDTO.success("Student fetched successfully", student);
    }

    public ResponseDTO getStudentsByClass(Long classId, Boolean active) {
        ClassesMaster classMaster = classMasterRepo.findById(classId)
                .orElseThrow(() -> new RuntimeException("Class not found"));
        return ResponseDTO.success("Students fetched", studentRepo.findByClassMasterAndActive(classMaster, active));
    }

    public ResponseDTO getActiveStudents() {
        return ResponseDTO.success("Active students", studentRepo.findByActiveTrue());
    }

    public ResponseDTO getAllStudents(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("studentId").descending());
        Page<StudentProfile> studentPage = studentRepo.findAll(pageable);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("students", studentPage.getContent());
        result.put("currentPage", studentPage.getNumber());
        result.put("totalPages", studentPage.getTotalPages());
        result.put("totalElements", studentPage.getTotalElements());
        result.put("pageSize", studentPage.getSize());

        return ResponseDTO.success("All Students", result);
    }

    // ── HELPERS ───────────────────────────────────────────────────────────────

    private String generateUsername(String firstName, String lastName, String phone) {
        String base = (firstName.substring(0, 1) + lastName.substring(0, 1) + phone.substring(phone.length() - 2)).toLowerCase();
        return base;
    }

    private String generatePassword(String firstName, String lastName, String phone) {
        return firstName.substring(0, 2) + lastName.substring(lastName.length() - 2) + "@" + phone.substring(phone.length() - 4);
    }

    private Long generateStudentId() {
        int year = java.time.Year.now().getValue();
        long total = studentRepo.count() + 1;
        return Long.parseLong(year + String.format("%03d", total));
    }

    // ── ADD THESE METHODS TO StudentService.java ──────────────────────────────

    public ResponseDTO getAttendance(Long id) {
        // Validate student exists first
        studentRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("Student not found"));
        return ResponseDTO.success("Attendance fetched", null); // TODO: implement when Attendance model is ready
    }

    public ResponseDTO getFees(Long id) {
        studentRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("Student not found"));
        return ResponseDTO.success("Fee details fetched", null); // TODO: implement when Fee model is ready
    }

    public ResponseDTO initiatePayment(Long id, Double amount) {
        studentRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("Student not found"));
        return ResponseDTO.success("Payment initiated for amount: " + amount, null);
    }

    public ResponseDTO verifyPayment(Long id, String transactionId) {
        studentRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("Student not found"));
        return ResponseDTO.success("Payment verified for TXN: " + transactionId, null);
    }

    public ResponseDTO getReceipt(Long id) {
        studentRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("Student not found"));
        return ResponseDTO.success("Receipt generated", null);
    }

    public ResponseDTO getAssignments(Long id) {
        studentRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("Student not found"));
        return ResponseDTO.success("Assignments fetched", null); // TODO: implement when Assignment model is ready
    }

    public ResponseDTO getMaterials(Long id) {
        studentRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("Student not found"));
        return ResponseDTO.success("Study materials fetched", null);
    }

    public ResponseDTO getResults(Long id) {
        studentRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("Student not found"));
        return ResponseDTO.success("Exam results fetched", null);
    }

    public ResponseDTO submitFeedback(Long id, FeedbackDTO dto) {
        studentRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("Student not found"));
        return ResponseDTO.success("Feedback submitted successfully", null);
    }

    public ResponseDTO getFeedback(Long id) {
        studentRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("Student not found"));
        return ResponseDTO.success("Feedback history fetched", null);
    }

    public ResponseDTO getFacultyInfo(Long id) {
        studentRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("Student not found"));
        return ResponseDTO.success("Faculty information fetched", null);
    }

    public ResponseDTO toggleStudentStatus(Long studentId) {
        StudentProfile student = studentRepo.findById(studentId)
                .orElseThrow(() -> new NotFoundException("Student not found"));
        student.setActive(!student.getActive());
        studentRepo.save(student);
        return ResponseDTO.success(
                "Student status updated to " + (student.getActive() ? "Active" : "Inactive"),
                null
        );
    }

    @Transactional
    public void updateStudent(Long studentId, StudentDTO dto) {
        // 1. Fetch the existing student
        StudentProfile student = studentRepo.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        // 2. 🔥 UNIQUE EMAIL CHECK
        // If the email in the DTO is already used by someone else, throw an error
        boolean emailExists = studentRepo.existsByEmailAndStudentIdNot(dto.getEmail(), studentId);
        if (emailExists) {
            throw new RuntimeException("Email '" + dto.getEmail() + "' is already in use by another student.");
        }

        // 3. Fetch the new ClassMaster
        ClassesMaster newClass = classMasterRepo.findById(dto.getClassId())
                .orElseThrow(() -> new RuntimeException("Class not found"));

        // 4. Update fields
        student.setFirstName(dto.getFirstName());
        student.setLastName(dto.getLastName());
        student.setFatherName(dto.getFatherName());
        student.setMotherName(dto.getMotherName());
        student.setEmail(dto.getEmail());
        student.setPhone(dto.getPhone());
        student.setAddress(dto.getAddress());
        student.setClassMaster(newClass);

        // 5. Save
        studentRepo.save(student);
    }
}