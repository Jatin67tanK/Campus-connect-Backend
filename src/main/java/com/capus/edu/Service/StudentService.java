package com.capus.edu.Service;

import com.capus.edu.DTO.*;
import com.capus.edu.Exceptions.NotFoundException;
import com.capus.edu.Model.*;
import com.capus.edu.Repository.*;
import com.capus.edu.mapper.StudentMapper;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.mapstruct.factory.Mappers;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class StudentService {

    private final StudentRepo         studentRepo;
    private final UserRepo            userRepo;
    private final FeeRepo             feeRepo;
    private final ClassesMasterRepo   classMasterRepo;
    private final AttendanceRepo      attendanceRepo;
    private final AssignmentRepo      assignmentRepo;
    private final StudyMaterialRepo   studyMaterialRepo;
    private final ResultRepo          resultRepo;
    private final FeedbackRepo        feedbackRepo;
    private final PaymentRepo         paymentRepo;
    private final TimetableRepo       timetableRepo;
    private final NoticeRepo          noticeRepo;
    private final EmailService        emailService;
    private final StudentMapper studentMapper = Mappers.getMapper(StudentMapper.class);

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // ── HELPER: resolve student from JWT username ─────────────────────────
    private StudentProfile resolveStudent(String username) {
        User user = userRepo.findByUsername(username);
        return studentRepo.findByUser(user)
                .orElseThrow(() -> new NotFoundException("Student profile not found"));
    }

    // ═════════════════════════════════════════════════════════════════════
    // PROFILE
    // ═════════════════════════════════════════════════════════════════════
    public ResponseDTO getStudentProfile(String username) {
        // 1. Find entity using your existing resolveStudent logic
        StudentProfile student = resolveStudent(username);

        // 2. Map directly to StudentDTO using MapStruct
        StudentDTO response = studentMapper.toDto(student);
        return ResponseDTO.success("Profile fetched successfully", response);
    }
    // ═════════════════════════════════════════════════════════════════════
    // DASHBOARD
    // ═════════════════════════════════════════════════════════════════════
    public ResponseDTO getDashboard(String username) {
        StudentProfile student = resolveStudent(username);

        Map<String, Object> dashboard = new LinkedHashMap<>();

        // ── Attendance summary ────────────────────────────────────────────
        List<Attendance> allAttendance = attendanceRepo.findByStudent(student);
        long totalClasses    = allAttendance.size();
        long presentClasses  = allAttendance.stream()
                .filter(a -> "PRESENT".equalsIgnoreCase(a.getAttendanceStatus().name()))
                .count();
        double attendancePct = totalClasses > 0
                ? Math.round((presentClasses * 100.0 / totalClasses) * 10.0) / 10.0
                : 0.0;
        dashboard.put("attendancePercent", attendancePct);
        dashboard.put("totalClasses",      totalClasses);
        dashboard.put("presentClasses",    presentClasses);

        // ── Fee status ────────────────────────────────────────────────────
        Optional<Fee> feeOpt = feeRepo.findByStudent(student).stream().findFirst();
        feeOpt.ifPresent(fee -> {
            dashboard.put("feeStatus",  fee.getFeeStatus().name());
            dashboard.put("feeAmount",  fee.getFeeAmount());
        });
        if (feeOpt.isEmpty()) {
            dashboard.put("feeStatus", "N/A");
            dashboard.put("feeAmount", 0.0);
        }

        // ── Latest notice ─────────────────────────────────────────────────
        noticeRepo.findAll().stream()
                .max(Comparator.comparing(Notice::getCreatedAt,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .ifPresent(n -> {
                    dashboard.put("latestNoticeTitle",   n.getNoticeTitle());
                    dashboard.put("latestNoticeCreated", n.getCreatedAt());
                });

        // ── Results summary ───────────────────────────────────────────────
        long resultCount = resultRepo.countByStudent(student);
        dashboard.put("resultsEntered", resultCount > 0);

        // ── Assignments count ─────────────────────────────────────────────
        ClassesMaster cls = student.getClassMaster();
        if (cls != null) {
            long assignmentCount = assignmentRepo.countBySubjectClassMaster(cls);
            dashboard.put("assignmentCount", assignmentCount);
        } else {
            dashboard.put("assignmentCount", 0);
        }

        // ── Student info ──────────────────────────────────────────────────
        dashboard.put("studentName", student.getFirstName() + " " + student.getLastName());
        dashboard.put("course",      cls != null ? cls.getCourse().getCourseName() : "N/A");
        dashboard.put("semester",    cls != null ? cls.getSemester() : 0);

        return ResponseDTO.success("Dashboard fetched", dashboard);
    }

    // ═════════════════════════════════════════════════════════════════════
    // ATTENDANCE
    // ═════════════════════════════════════════════════════════════════════
    public ResponseDTO getAttendance(String username) {
        StudentProfile student = resolveStudent(username);
        List<Attendance> records = attendanceRepo.findByStudent(student);

        // Group by subject
        Map<Long, List<Attendance>> bySubject = records.stream()
                .collect(Collectors.groupingBy(a -> a.getSubject().getSubjectId()));

        List<Map<String, Object>> subjectStats = bySubject.entrySet().stream()
                .map(entry -> {
                    List<Attendance> list = entry.getValue();
                    long total    = list.size();
                    long attended = list.stream()
                            .filter(a -> "PRESENT".equalsIgnoreCase(a.getAttendanceStatus().name()))
                            .count();
                    double pct = total > 0
                            ? Math.round((attended * 100.0 / total) * 10.0) / 10.0
                            : 0.0;

                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("subjectId",   entry.getKey());
                    row.put("subjectName", list.get(0).getSubject().getSubjectName());
                    row.put("total",       total);
                    row.put("attended",    attended);
                    row.put("percent",     pct);
                    row.put("status",      pct < 75 ? "Short" : "Presentable");
                    return row;
                })
                .collect(Collectors.toList());

        // Overall
        long totalAll   = records.size();
        long presentAll = records.stream()
                .filter(a -> "PRESENT".equalsIgnoreCase(a.getAttendanceStatus().name()))
                .count();
        double overallPct = totalAll > 0
                ? Math.round((presentAll * 100.0 / totalAll) * 10.0) / 10.0
                : 0.0;

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("overallPercent", overallPct);
        result.put("overallStatus",  overallPct >= 75 ? "Good Standing" : "Low Attendance");
        result.put("subjects",       subjectStats);

        return ResponseDTO.success("Attendance fetched", result);
    }

    // ═════════════════════════════════════════════════════════════════════
    // FEES
    // ═════════════════════════════════════════════════════════════════════
    public ResponseDTO getFees(String username) {
        StudentProfile student = resolveStudent(username);
        List<Fee> fees = feeRepo.findByStudent(student);

        if (fees.isEmpty()) {
            return ResponseDTO.error("No fee record found for this student", null);
        }

        Fee fee = fees.get(0);

        // Total paid from payments
        List<Payment> payments = paymentRepo.findByFee(fee);
        double totalPaid = payments.stream()
                .mapToDouble(p -> p.getPaidAmount() != null ? p.getPaidAmount() : 0.0)
                .sum();
        double pending = fee.getFeeAmount() != null
                ? Math.max(0, fee.getFeeAmount() - totalPaid)
                : 0.0;

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("feeId",           fee.getFeeId());
        result.put("feeAmount",       fee.getFeeAmount());
        result.put("feeStatus",       fee.getFeeStatus().name());
        result.put("transactionType", fee.getTransactionType());
        result.put("totalPaid",       totalPaid);
        result.put("pendingAmount",   pending);
        result.put("course",          student.getClassMaster() != null
                ? student.getClassMaster().getCourse().getCourseName() : "N/A");
        result.put("semester",        student.getClassMaster() != null
                ? student.getClassMaster().getSemester() : 0);

        return ResponseDTO.success("Fee details fetched", result);
    }

    // ═════════════════════════════════════════════════════════════════════
    // ASSIGNMENTS
    // ═════════════════════════════════════════════════════════════════════
    public ResponseDTO getAssignments(String username) {
        StudentProfile student = resolveStudent(username);
        ClassesMaster cls = student.getClassMaster();

        if (cls == null) return ResponseDTO.error("No class assigned", null);

        List<Assignment> assignments = assignmentRepo.findBySubjectClassMaster(cls);

        // One line replaces the manual stream mapping!
        List<AssignmentDTO> result = assignments.stream()
                .map(studentMapper::toAssignmentDto)
                .collect(Collectors.toList());

        return ResponseDTO.success("Assignments fetched", result);
    }
    // ═════════════════════════════════════════════════════════════════════
    // STUDY MATERIALS
    // ═════════════════════════════════════════════════════════════════════
    public ResponseDTO getMaterials(String username) {
        StudentProfile student = resolveStudent(username);
        ClassesMaster cls = student.getClassMaster();
        if (cls == null) return ResponseDTO.error("No class assigned", null);

        List<MaterialDTO> result = studyMaterialRepo.findBySubjectClassMaster(cls)
                .stream()
                .map(studentMapper::toMaterialDto)
                .collect(Collectors.toList());

        return ResponseDTO.success("Study materials fetched", result);
    }
    // ═════════════════════════════════════════════════════════════════════
    // RESULTS
    // ═════════════════════════════════════════════════════════════════════
    public ResponseDTO getResults(String username) {
        StudentProfile student = resolveStudent(username);
        List<Result> results = resultRepo.findByStudent(student);

        // 1. Map entities to DTOs first
        List<ResultDTO> dtos = results.stream()
                .map(studentMapper::toResultDto)
                .collect(Collectors.toList());

        // 2. Group by semester using the DTOs
        Map<Integer, List<ResultDTO>> bySemester = dtos.stream()
                .collect(Collectors.groupingBy(ResultDTO::getSemester));

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("studentName", student.getFirstName() + " " + student.getLastName());
        response.put("results", bySemester);

        return ResponseDTO.success("Results fetched", response);
    }
    // ═════════════════════════════════════════════════════════════════════
    // FEEDBACK
    // ═════════════════════════════════════════════════════════════════════
    @Transactional
    public ResponseDTO submitFeedback(String username, FeedbackDTO dto) {
        StudentProfile student = resolveStudent(username);

        FeedbackComplaint feedback = new FeedbackComplaint();
        feedback.setStudent(student);
        feedback.setType(dto.getType());
        feedback.setMessage(dto.getMessage());
        feedback.setReadStatus("Unread");
        feedbackRepo.save(feedback);

        return ResponseDTO.success("Feedback submitted successfully", null);
    }

    public ResponseDTO getFeedbackHistory(String username) {
        StudentProfile student = resolveStudent(username);
        List<FeedbackComplaint> history = feedbackRepo.findByStudent(student);

        List<Map<String, Object>> result = history.stream().map(f -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("feedbackId",  f.getFeedbackId());
            row.put("type",        f.getType());
            row.put("message",     f.getMessage());
            row.put("submittedAt", f.getSubmittedAt());
            row.put("readStatus",  f.getReadStatus());
            return row;
        }).collect(Collectors.toList());

        return ResponseDTO.success("Feedback history fetched", result);
    }

    // ═════════════════════════════════════════════════════════════════════
    // PAYMENT RECEIPTS
    // ═════════════════════════════════════════════════════════════════════
    public ResponseDTO getReceipts(String username) {
        // 1. Resolve student and their fees
        StudentProfile student = resolveStudent(username);
        List<Fee> fees = feeRepo.findByStudent(student);

        if (fees.isEmpty()) {
            return ResponseDTO.success("No receipts found", Collections.emptyList());
        }

        // 2. Fetch payments for the primary fee record
        Fee fee = fees.get(0);
        List<Payment> payments = paymentRepo.findByFee(fee);

        // 3. MAPPER USAGE: Transform the list in one go
        List<PaymentReceiptDTO> result = payments.stream()
                .map(studentMapper::toReceiptDto)
                .collect(Collectors.toList());

        return ResponseDTO.success("Receipts fetched successfully", result);
    }
    // ═════════════════════════════════════════════════════════════════════
    // NOTICES
    // ═════════════════════════════════════════════════════════════════════
    public ResponseDTO getNotices() {
        return ResponseDTO.success("Notices fetched", noticeRepo.findAll());
    }

    // ═════════════════════════════════════════════════════════════════════
    // TIMETABLE
    // ═════════════════════════════════════════════════════════════════════
    public ResponseDTO getMyTimetable(String username) {
        StudentProfile student = resolveStudent(username);
        ClassesMaster cls = student.getClassMaster();

        if (cls == null) {
            return ResponseDTO.error("No class assigned to this student", null);
        }

        List<Timetable> entries = timetableRepo.findByClassMaster(cls);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("course",   cls.getCourse().getCourseName());
        result.put("semester", cls.getSemester());
        result.put("section",  cls.getSection());
        result.put("entries",  entries);

        return ResponseDTO.success("Timetable fetched", result);
    }

    // ═════════════════════════════════════════════════════════════════════
    // ADMIN METHODS (unchanged)
    // ═════════════════════════════════════════════════════════════════════

    @Transactional
    public ResponseDTO createStudent(StudentDTO dto) {
        // 1. Validate Class
        ClassesMaster classMaster = classMasterRepo.findById(dto.getClassId())
                .orElseThrow(() -> new NotFoundException("Class not found."));

        // 2. Capacity Check
        long currentCount = studentRepo.countByClassMaster(classMaster);
        if (currentCount >= classMaster.getMaxCapacity()) {
            return ResponseDTO.error("Class is full.", null);
        }

        // 3. Email & Phone Uniqueness Check
        if (studentRepo.existsByEmail(dto.getEmail()) || userRepo.existsByEmail(dto.getEmail())) {
            return ResponseDTO.error("Email already registered: " + dto.getEmail(), null);
        }
        if (studentRepo.existsByPhone(dto.getPhone())) {
            return ResponseDTO.error("Phone already registered: " + dto.getPhone(), null);
        }

        // 4. MAPPER USAGE: This handles firstName, lastName, phone, email, address, etc.
        StudentProfile student = studentMapper.toEntity(dto);

        // 5. Generate User Credentials
        String baseUsername = generateUsername(dto.getFirstName(), dto.getLastName(), dto.getPhone());
        String username = baseUsername;
        int attempt = 0;
        while (userRepo.existsByUsername(username)) {
            attempt++;
            username = baseUsername + attempt;
        }

        String rawPassword = generatePassword(dto.getFirstName(), dto.getLastName(), dto.getPhone());

        // 6. Setup User Entity
        User user = new User();
        user.setUsername(username);
        user.setEmail(dto.getEmail());
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setRole(Role.STUDENT);
        user.setActive(true);
        user = userRepo.save(user);

        // 7. Manual Association & ID Setup (Fields MapStruct couldn't know)
        student.setStudentId(generateStudentId());
        student.setUser(user);
        student.setClassMaster(classMaster);
        student.setRollNo((int) currentCount + 1);

        // NOTE: firstName, lastName, fatherName, etc., are ALREADY SET by studentMapper.toEntity(dto)

        studentRepo.save(student);

        // 8. Prepare Result & Send Email
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("studentId", student.getStudentId());
        result.put("rollNo",    student.getRollNo());
        result.put("username",  username);
        result.put("password",rawPassword);
        result.put("course",    classMaster.getCourse().getCourseName());
        result.put("semester",  classMaster.getSemester());
        result.put("section",   classMaster.getSection());

        Map<String, Object> emailDetails = new LinkedHashMap<>(result);
        emailDetails.put("password", rawPassword);
        emailService.sendStudentAdmissionEmail(dto.getEmail(), dto.getFirstName() + " " + dto.getLastName(), emailDetails);

        // 9. Fee Record Creation
        Fee fee = new Fee();
        fee.setStudent(student);
        fee.setFeeAmount(classMaster.getCourse().getFeeAmount());
        fee.setFeeStatus(FeeStatus.PENDING);
        feeRepo.save(fee);

        return ResponseDTO.success("Student created successfully", result);
    }

    public ResponseDTO getStudentById(Long studentId) {
        StudentProfile student = studentRepo.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        return ResponseDTO.success("Student fetched successfully", student);
    }

    public ResponseDTO getStudentsByClass(Long classId, Boolean active) {
        ClassesMaster classMaster = classMasterRepo.findById(classId)
                .orElseThrow(() -> new RuntimeException("Class not found"));
        return ResponseDTO.success("Students fetched",
                studentRepo.findByClassMasterAndActive(classMaster, active));
    }

    public ResponseDTO getActiveStudents() {
        return ResponseDTO.success("Active students", studentRepo.findByActiveTrue());
    }

    public ResponseDTO getAllStudents(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("studentId").descending());
        Page<StudentProfile> studentPage = studentRepo.findAll(pageable);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("students",       studentPage.getContent());
        result.put("currentPage",    studentPage.getNumber());
        result.put("totalPages",     studentPage.getTotalPages());
        result.put("totalElements",  studentPage.getTotalElements());
        result.put("pageSize",       studentPage.getSize());

        return ResponseDTO.success("All Students", result);
    }

    public ResponseDTO toggleStudentStatus(Long studentId) {
        StudentProfile student = studentRepo.findById(studentId)
                .orElseThrow(() -> new NotFoundException("Student not found"));
        student.setActive(!student.getActive());
        studentRepo.save(student);
        return ResponseDTO.success(
                "Student status updated to " + (student.getActive() ? "Active" : "Inactive"), null);
    }

    @Transactional
    public void deactivateStudent(Long studentId) {
        StudentProfile student = studentRepo.findById(studentId)
                .orElseThrow(() -> new NotFoundException("Student not found"));
        student.setActive(false);
        studentRepo.save(student);
    }

    @Transactional
    public void updateStudent(Long studentId, StudentDTO dto) {
        // 1. Fetch existing student
        StudentProfile student = studentRepo.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        // 2. Email Validations (Same as before)
        if (studentRepo.existsByEmailAndStudentIdNot(dto.getEmail(), studentId)) {
            throw new RuntimeException("Email '" + dto.getEmail() + "' is already in use.");
        }

        User user = student.getUser();

        // 3. Fetch Class Details
        ClassesMaster newClass = classMasterRepo.findById(dto.getClassId())
                .orElseThrow(() -> new RuntimeException("Class not found"));

        // 4. MAPPER USAGE: (Now ignores nulls because of the strategy we added above)
        studentMapper.updateEntityFromDto(dto, student);

        // 5. Update Manual Associations & User Details
        student.setClassMaster(newClass);
        user.setEmail(dto.getEmail());

        String rawPassword = generatePassword(dto.getFirstName(), dto.getLastName(), dto.getPhone());
        user.setPassword(passwordEncoder.encode(rawPassword));

        // 6. Save (Flush changes to DB)
        userRepo.save(user);
        StudentProfile savedStudent = studentRepo.save(student);

        // 7. Prepare Email Data (Pulling from SAVED entity to ensure IDs aren't null)
        Map<String, Object> emailDetails = new LinkedHashMap<>();
        emailDetails.put("studentId", savedStudent.getStudentId());
        emailDetails.put("rollNo",    savedStudent.getRollNo());
        emailDetails.put("username",  dto.getFirstName() + " " + dto.getLastName());
        emailDetails.put("email",     dto.getEmail());
        emailDetails.put("password",  rawPassword);
        emailDetails.put("course",    newClass.getCourse().getCourseName());
        emailDetails.put("semester",  newClass.getSemester());
        emailDetails.put("section",   newClass.getSection() != null ? newClass.getSection() : "N/A");

        // 8. Send Email
        emailService.sendStudentAdmissionEmail(
                dto.getEmail(),
                dto.getFirstName() + " " + dto.getLastName(),
                emailDetails
        );
    } // ── HELPERS ───────────────────────────────────────────────────────────

    private String generateUsername(String firstName, String lastName, String phone) {
        String f = !firstName.isEmpty() ? firstName.substring(0, 1) : "x";
        String l = !lastName.isEmpty() ? lastName.substring(0, 1)  : "x";
        String p = phone.length()     >= 2 ? phone.substring(phone.length() - 2) : phone;
        return (f + l + p).toLowerCase();
    }

    private String generatePassword(String firstName, String lastName, String phone) {
        String f = firstName.length() >= 2 ? firstName.substring(0, 2)                 : firstName;
        String l = lastName.length()  >= 2 ? lastName.substring(lastName.length() - 2) : lastName;
        String p = phone.length()     >= 4 ? phone.substring(phone.length() - 4)       : phone;
        return f + l + "@" + p;
    }

    private Long generateStudentId() {
        int  year  = java.time.Year.now().getValue();
        long total = studentRepo.count() + 1;
        return Long.parseLong(year + String.format("%03d", total));
    }
}