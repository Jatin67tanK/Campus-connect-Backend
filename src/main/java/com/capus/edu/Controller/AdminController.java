package com.capus.edu.Controller;

import com.capus.edu.DTO.*;
import com.capus.edu.Service.*;
import com.capus.edu.Util.JwtUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Map;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/admin")
@AllArgsConstructor
public class AdminController {

    private final JwtUtils jwtUtils;
    private final StudentService studentService;
    private final TokenBlacklistService blacklistService;
    private final AdminService adminService;
    private final DepartmentService departmentService;
    private final FacultyService facultyService;
    private final ClassesMasterService classesMasterService;
    private final SubjectService subjectService;
    private final HodService hodService;
    private final NoticeService noticeService;

    // ═══════════════════════════════════════════════
    // Notice
    // ═══════════════════════════════════════════════
    @GetMapping("/notices")
    public ResponseEntity<ResponseDTO> getAll() {
        return ResponseEntity.ok(noticeService.getAllNotices());
    }

    @PostMapping("/notice")
    public ResponseEntity<ResponseDTO> create(
            @RequestBody NoticeDTO dto,
            Principal principal) {
        return ResponseEntity.ok(noticeService.createNotice(dto, principal.getName()));
    }

    @PutMapping("/notice/{id}")
    public ResponseEntity<ResponseDTO> update(
            @PathVariable Long id,
            @RequestBody NoticeDTO dto) {
        return ResponseEntity.ok(noticeService.updateNotice(id, dto));
    }

    @DeleteMapping("/notice/{id}")
    public ResponseEntity<ResponseDTO> delete(@PathVariable Long id) {
        return ResponseEntity.ok(noticeService.deleteNotice(id));
    }

    // ═══════════════════════════════════════════════
    // DASHBOARD
    // ═══════════════════════════════════════════════

    @GetMapping("/dashboard")
    public ResponseDTO getDashboard(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return new ResponseDTO("ERROR", "Unauthorized", null);
        }
        String token = authHeader.substring(7);
        if (blacklistService.isBlacklisted(token)) {
            return new ResponseDTO("ERROR", "Token is invalidated", null);
        }
        return adminService.getDashboardData();
    }

    // ═══════════════════════════════════════════════
    // DEPARTMENT ENDPOINTS
    // ═══════════════════════════════════════════════
    @GetMapping("/hods")
    public ResponseEntity<ResponseDTO> getAllHods() {
        return ResponseEntity.ok(hodService.getAllHods());
    }

    @PostMapping("/department")
    public ResponseEntity<ResponseDTO> createDepartment(@Valid @RequestBody DepartmentDTO dto) {
        return ResponseEntity.ok(departmentService.createDepartment(dto));
    }

    @GetMapping("/departments")
    public ResponseEntity<ResponseDTO> getAllDepartments() {
        return ResponseEntity.ok(departmentService.getAllDepartments());
    }

    @GetMapping("/department/{id}")
    public ResponseEntity<ResponseDTO> getDepartmentById(@PathVariable Long id) {
        return ResponseEntity.ok(departmentService.getDepartmentById(id));
    }

    @PutMapping("/department/{id}")
    public ResponseEntity<ResponseDTO> updateDepartment(@PathVariable Long id, @Valid @RequestBody DepartmentDTO dto) {
        return ResponseEntity.ok(departmentService.updateDepartment(id, dto));
    }

    @DeleteMapping("/department/{id}")
    public ResponseEntity<ResponseDTO> deleteDepartment(@PathVariable Long id) {
        return ResponseEntity.ok(departmentService.deleteDepartment(id));
    }

    // ═══════════════════════════════════════════════
    // COURSE ENDPOINTS
    // ═══════════════════════════════════════════════

    @PostMapping("/course")
    public ResponseEntity<ResponseDTO> createCourse(@Valid @RequestBody CourseDTO dto) {
        return ResponseEntity.ok(departmentService.createCourse(dto));
    }

    @GetMapping("/courses")
    public ResponseEntity<ResponseDTO> getAllCourses() {
        return ResponseEntity.ok(departmentService.getAllCourses());
    }

    @GetMapping("/courses/by-department/{departmentId}")
    public ResponseEntity<ResponseDTO> getCoursesByDepartment(@PathVariable Long departmentId) {
        return ResponseEntity.ok(departmentService.getCoursesByDepartment(departmentId));
    }

    @PutMapping("/course/{courseId}")
    public ResponseEntity<ResponseDTO> updateCourse(@PathVariable Long courseId, @Valid @RequestBody CourseDTO dto) {
        return ResponseEntity.ok(departmentService.updateCourse(courseId, dto));
    }

    @DeleteMapping("/course/{courseId}")
    public ResponseEntity<ResponseDTO> deleteCourse(@PathVariable Long courseId) {
        return ResponseEntity.ok(departmentService.deleteCourse(courseId));
    }

    // ═══════════════════════════════════════════════
    // STUDENT ENDPOINTS
    // ═══════════════════════════════════════════════

    @PostMapping("/create-student")
    public ResponseEntity<ResponseDTO> createStudent(@Valid @RequestBody StudentDTO studentDTO) {
        return ResponseEntity.ok(studentService.createStudent(studentDTO));
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<ResponseDTO> getStudent(@PathVariable Long studentId) {
        return ResponseEntity.ok(studentService.getStudentById(studentId));
    }

    @GetMapping("/students/active")
    public ResponseEntity<ResponseDTO> getActiveStudents() {
        return ResponseEntity.ok(studentService.getActiveStudents());
    }

    @GetMapping("/students/all")
    public ResponseEntity<ResponseDTO> getAllStudents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(studentService.getAllStudents(page, size));
    }

    @GetMapping("/students/by-class/{classId}")
    public ResponseEntity<ResponseDTO> getStudentsByClass(
            @PathVariable Long classId,
            @RequestParam(defaultValue = "true") Boolean active) {
        return ResponseEntity.ok(studentService.getStudentsByClass(classId, active));
    }

    @PutMapping("/student/{id}")
    public ResponseDTO updateStudent(@PathVariable Long id, @RequestBody StudentDTO dto) {
        try {
            // We pass the ID and the DTO to the service layer
            studentService.updateStudent(id, dto);
            return ResponseDTO.success("Student updated successfully", null);
        } catch (Exception e) {
            return ResponseDTO.error("Failed to update student: " + e.getMessage(),null);
        }
    }

    // ═══════════════════════════════════════════════
    // VERIFY ROLE (utility)
    // ═══════════════════════════════════════════════

    @GetMapping("/verify-role")
    public ResponseEntity<?> verifyRole(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(401).body("No token provided");
        }
        String token = authHeader.substring(7);
        try {
            String role = jwtUtils.getRoleFromToken(token);
            return ResponseEntity.ok(Map.of("role", role));
        } catch (Exception e) {
            return ResponseEntity.status(401).body("Invalid token");
        }
    }

    @GetMapping("/classes/by-course/{courseId}")
    public ResponseDTO getClassesByCourse(@PathVariable Long courseId) {
        return departmentService.getClassesByCourse(courseId);
    }

    @PutMapping("/student/{studentId}/toggle-status")
    public ResponseDTO toggleStudentStatus(@PathVariable Long studentId) {
        return studentService.toggleStudentStatus(studentId);
    }

        @GetMapping("/faculties")
        public ResponseDTO getAllFaculties() {
            return facultyService.getAllFaculties();
        }
    @GetMapping("/classes")
    public ResponseEntity<ResponseDTO> getAllClasses() {
        return ResponseEntity.ok(classesMasterService.getAllClasses());
    }
        @PostMapping("/create-faculty")
        public ResponseDTO createFaculty(@RequestBody FacultyDTO dto) {
            return facultyService.createFaculty(dto);
        }
    @PutMapping("/faculty/{facultyId}")
    public ResponseDTO updateFaculty(@PathVariable Long facultyId, @RequestBody FacultyDTO dto) {
        return facultyService.updateFaculty(facultyId, dto);
    }

    @PutMapping("/faculty/{facultyId}/toggle-status")
    public ResponseDTO toggleFacultyStatus(@PathVariable Long facultyId) {
        return facultyService.toggleFacultyStatus(facultyId);
    }
    @GetMapping("/subjects")
    public ResponseDTO getAllSubjects() {
        return subjectService.getAllSubjects();
    }

    @PostMapping("/subject")
    public ResponseDTO createSubject(@RequestBody SubjectDTO dto) {
        return subjectService.createSubject(dto);
    }

    @PutMapping("/subject/{subjectId}")
    public ResponseDTO updateSubject(@PathVariable Long subjectId, @RequestBody SubjectDTO dto) {
        return subjectService.updateSubject(subjectId, dto);
    }

    @PutMapping("/subject/{subjectId}/toggle-status")
    public ResponseDTO toggleSubjectStatus(@PathVariable Long subjectId) {
        return subjectService.toggleSubjectStatus(subjectId);
    }
}