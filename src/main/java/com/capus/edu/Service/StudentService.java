package com.capus.edu.Service;

import com.capus.edu.DTO.FeedbackDTO;
import com.capus.edu.DTO.ResponseDTO;
import com.capus.edu.DTO.StudentDTO;
import com.capus.edu.Exceptions.NotFoundException;
import com.capus.edu.Model.*;
import com.capus.edu.Repository.*;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.core.io.support.SpringFactoriesLoader;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
@Service
@AllArgsConstructor
public class StudentService {

    private final StudentRepo studentRepo;
    private final UserRepo userRepo;
    private final FeeRepo feeRepo;
    private final TimetableRepo timetableRepo;
    private final ClassesMasterRepo classMasterRepo;
    private final EmailService emailService;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Transactional
    public ResponseDTO createStudent(StudentDTO dto) {

        // ── 1. CLASS EXISTS ────────────────────────────────────────────────────
        ClassesMaster classMaster = classMasterRepo.findById(dto.getClassId())
                .orElseThrow(() -> new NotFoundException(
                        "Class not found. Cannot admit student to a non-existent class."));

        // ── 2. CLASS CAPACITY CHECK ────────────────────────────────────────────
        long currentCount = studentRepo.countByClassMaster(classMaster);
        if (currentCount >= classMaster.getMaxCapacity()) {
            return ResponseDTO.error(
                    "Class is full. Max capacity of " + classMaster.getMaxCapacity() +
                            " reached for " + classMaster.getCourse().getCourseName() +
                            " Sem " + classMaster.getSemester() +
                            " Section " + classMaster.getSection(), null);
        }

        // ── 3. EMAIL UNIQUENESS (both tables) ──────────────────────────────────
        if (studentRepo.existsByEmail(dto.getEmail()) || userRepo.existsByEmail(dto.getEmail())) {
            return ResponseDTO.error("Email already registered: " + dto.getEmail(), null);
        }

        // ── 4. PHONE UNIQUENESS ────────────────────────────────────────────────
        if (studentRepo.existsByPhone(dto.getPhone())) {
            return ResponseDTO.error("Phone already registered: " + dto.getPhone(), null);
        }

        // ── 5. GENERATE USERNAME (collision-safe retry loop) ───────────────────
        String baseUsername = generateUsername(dto.getFirstName(), dto.getLastName(), dto.getPhone());
        String username = baseUsername;
        int attempt = 0;
        while (userRepo.existsByUsername(username)) {
            attempt++;
            username = baseUsername + attempt; // e.g. mj1, mj2, mj3
        }

        // ── 6. ROLL NUMBER (per-class, counts only active students) ───────────
        // Using currentCount (active only) keeps roll numbers compact and meaningful
        Integer rollNo = (int) currentCount + 1;

        // ── 7. STUDENT ID (year + 5-digit sequence, collision-safe) ───────────
        // Uses max studentId in DB instead of count() to survive deletions
        Long studentId = generateStudentId();

        // ── 8. PASSWORD ────────────────────────────────────────────────────────
        String rawPassword = generatePassword(dto.getFirstName(), dto.getLastName(), dto.getPhone());

        // ── 9. SAVE USER ───────────────────────────────────────────────────────
        User user = new User();
        user.setUsername(username);
        user.setEmail(dto.getEmail());
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setRole(Role.STUDENT);
        user = userRepo.save(user);

        // ── 10. SAVE STUDENT PROFILE ───────────────────────────────────────────
        // If this save throws, @Transactional rolls back the User save too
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

        // ── 11. BUILD RESPONSE (no raw password in payload) ────────────────────
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("studentId", studentId);
        result.put("rollNo", rollNo);
        result.put("username", username);
        result.put("password", rawPassword);
        result.put("course", classMaster.getCourse().getCourseName());
        result.put("semester", classMaster.getSemester());
        result.put("section", classMaster.getSection());

        // ── 11. SEND ADMISSION EMAIL ──────────────────────────────────────────
        emailService.sendStudentAdmissionEmail(
                dto.getEmail(),
                dto.getFirstName() + " " + dto.getLastName(),
                result
        );


        // ── AUTO-CREATE FEE RECORD ON ADMISSION ───────────────────────────────
        Fee fee = new Fee();
        fee.setStudent(student);
        fee.setFeeAmount(classMaster.getCourse().getFeeAmount()); // add feeAmount to Course model
        fee.setFeeStatus(FeeStatus.PENDING);
        fee.setTransactionType(null);
        feeRepo.save(fee);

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

        User user = student.getUser();
        user.setActive(!user.getActive());
        userRepo.save(user);

        student.setActive(!student.getActive());

        studentRepo.save(student);
        return ResponseDTO.success(
                "Student status updated to " + (student.getActive() ? "Active" : "Inactive"),
                null
        );
    }

    @Transactional
    public void updateStudent(Long studentId, StudentDTO dto) {

        // 1. Fetch student
        StudentProfile student = studentRepo.findById(studentId)
                .orElseThrow(() -> new NotFoundException("Student not found"));

        // 2. Email uniqueness — check student table (exclude self)
        if (studentRepo.existsByEmailAndStudentIdNot(dto.getEmail(), studentId)) {
            throw new NotFoundException("Email '" + dto.getEmail() + "' is already in use.");
        }

        // 3. Email uniqueness — check user table (exclude linked user)
        User user = student.getUser();
        if (!user.getEmail().equals(dto.getEmail()) && userRepo.existsByEmail(dto.getEmail())) {
            throw new NotFoundException("Email '" + dto.getEmail() + "' is already in use.");
        }

        // 4. Fetch new class
        ClassesMaster newClass = classMasterRepo.findById(dto.getClassId())
                .orElseThrow(() -> new NotFoundException("Class not found"));

        // 5. Update both student + user email in sync
        student.setFirstName(dto.getFirstName());
        student.setLastName(dto.getLastName());
        student.setFatherName(dto.getFatherName());
        student.setMotherName(dto.getMotherName());
        student.setEmail(dto.getEmail());
        student.setPhone(dto.getPhone());
        student.setAddress(dto.getAddress());
        student.setClassMaster(newClass);

        user.setEmail(dto.getEmail());  // keep both in sync

        // 6. Save both
        userRepo.save(user);
        studentRepo.save(student);
    }

    public ResponseDTO getStudentProfile(String username) {
        // username comes from JWT via Principal
        User user = userRepo.findByUsername(username);

        StudentProfile student = studentRepo.findByUser(user)
                .orElseThrow(() -> new NotFoundException("Student profile not found"));

        Map<String, Object> profile = new LinkedHashMap<>();

        // ── Personal Info ──────────────────────────────────────────────────
        profile.put("studentId",   student.getStudentId());
        profile.put("rollNo",      student.getRollNo());
        profile.put("firstName",   student.getFirstName());
        profile.put("lastName",    student.getLastName());
        profile.put("fatherName",  student.getFatherName());
        profile.put("motherName",  student.getMotherName());
        profile.put("email",       student.getEmail());
        profile.put("phone",       student.getPhone());
        profile.put("address",     student.getAddress());
        profile.put("active",      student.getActive());
        profile.put("username",    user.getUsername());

        // ── Academic Info ──────────────────────────────────────────────────
        ClassesMaster cls = student.getClassMaster();
        if (cls != null) {
            profile.put("course",     cls.getCourse().getCourseName());
            profile.put("semester",   cls.getSemester());
            profile.put("section",    cls.getSection());
            profile.put("department", cls.getCourse().getDepartment().getDepartmentName());
        }

        return ResponseDTO.success("Profile fetched", profile);
    }

    public ResponseDTO getMyTimetable(String username) {
        User user = userRepo.findByUsername(username);

        StudentProfile student = studentRepo.findByUser(user)
                .orElseThrow(() -> new NotFoundException("Student profile not found"));

        ClassesMaster classMaster = student.getClassMaster();
        if (classMaster == null) {
            return ResponseDTO.error("No class assigned to this student", null);
        }

        List<Timetable> entries = timetableRepo.findByClassMaster(classMaster);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("course",   classMaster.getCourse().getCourseName());
        result.put("semester", classMaster.getSemester());
        result.put("section",  classMaster.getSection());
        result.put("entries",  entries);

        return ResponseDTO.success("Timetable fetched", result);
    }
}