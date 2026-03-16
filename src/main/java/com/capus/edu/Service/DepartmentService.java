package com.capus.edu.Service;

import com.capus.edu.DTO.CourseDTO;
import com.capus.edu.DTO.DepartmentDTO;
import com.capus.edu.DTO.ResponseDTO;
import com.capus.edu.Exceptions.NotFoundException;
import com.capus.edu.Model.ClassesMaster;
import com.capus.edu.Model.Course;
import com.capus.edu.Model.Department;
import com.capus.edu.Model.HodProfile;
import com.capus.edu.Repository.ClassesMasterRepo;
import com.capus.edu.Repository.CourseRepo;
import com.capus.edu.Repository.DepartmentRepo;
import com.capus.edu.Repository.HodProfileRepo;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class DepartmentService {

    private final DepartmentRepo departmentRepo;
    private final CourseRepo courseRepo;
    private final ClassesMasterRepo classesMasterRepo;
    private final HodProfileRepo hodProfileRepo;

    // ══════════════════════════════════════════════════════════════════════
    // DEPARTMENT CRUD
    // ══════════════════════════════════════════════════════════════════════

    @Transactional
    public ResponseDTO createDepartment(DepartmentDTO dto) {
        if (departmentRepo.existsByDepartmentName(dto.getDepartmentName())) {
            return ResponseDTO.error("Department already exists: " + dto.getDepartmentName(), null);
        }

        Department dept = new Department();
        dept.setDepartmentName(dto.getDepartmentName());

        if (dto.getHodId() != null) {
            HodProfile hod = hodProfileRepo.findById(dto.getHodId())
                    .orElseThrow(() -> new NotFoundException("HOD not found with ID: " + dto.getHodId()));
            dept.setHod(hod);
        }

        departmentRepo.save(dept);
        return ResponseDTO.success("Department created successfully", dept);
    }

    public ResponseDTO getAllDepartments() {
        List<Department> departments = departmentRepo.findAll();
        return ResponseDTO.success("Departments fetched", departments);
    }

    public ResponseDTO getDepartmentById(Long id) {
        Department dept = departmentRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("Department not found"));
        return ResponseDTO.success("Department fetched", dept);
    }

    @Transactional
    public ResponseDTO updateDepartment(Long id, DepartmentDTO dto) {
        Department dept = departmentRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("Department not found"));

        if (!dept.getDepartmentName().equalsIgnoreCase(dto.getDepartmentName())
                && departmentRepo.existsByDepartmentName(dto.getDepartmentName())) {
            return ResponseDTO.error("Another department already exists with name: " + dto.getDepartmentName(), null);
        }

        dept.setDepartmentName(dto.getDepartmentName());

        if (dto.getHodId() != null) {
            HodProfile hod = hodProfileRepo.findById(dto.getHodId())
                    .orElseThrow(() -> new NotFoundException("HOD not found with ID: " + dto.getHodId()));
            dept.setHod(hod);
        } else {
            dept.setHod(null);
        }

        departmentRepo.save(dept);
        return ResponseDTO.success("Department updated successfully", dept);
    }

    @Transactional
    public ResponseDTO deleteDepartment(Long id) {
        Department dept = departmentRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("Department not found"));

        List<Course> courses = courseRepo.findByDepartment(dept);
        if (!courses.isEmpty()) {
            return ResponseDTO.error(
                    "Cannot delete department. " + courses.size() + " course(s) are linked to it. Remove courses first.", null
            );
        }

        departmentRepo.delete(dept);
        return ResponseDTO.success("Department deleted successfully", null);
    }

    // ══════════════════════════════════════════════════════════════════════
    // COURSE CRUD
    // ══════════════════════════════════════════════════════════════════════

    @Transactional
    public ResponseDTO createCourse(CourseDTO dto) {
        Department dept = departmentRepo.findById(dto.getDepartmentId())
                .orElseThrow(() -> new NotFoundException("Department not found"));

        if (courseRepo.existsByCourseNameAndDepartment(dto.getCourseName(), dept)) {
            return ResponseDTO.error("Course '" + dto.getCourseName() + "' already exists in this department", null);
        }

        Course course = new Course();
        course.setCourseName(dto.getCourseName());
        course.setDepartment(dept);
        course.setFeeAmount(dto.getFeeAmount() != null ? dto.getFeeAmount() : 0.0);
        courseRepo.save(course);

        return ResponseDTO.success("Course created successfully", course);
    }

    public ResponseDTO getAllCourses() {
        return ResponseDTO.success("All courses fetched", courseRepo.findAll());
    }

    public ResponseDTO getCoursesByDepartment(Long departmentId) {
        departmentRepo.findById(departmentId)
                .orElseThrow(() -> new NotFoundException("Department not found"));

        List<Course> courses = courseRepo.findByDepartment_DepartmentId(departmentId);
        return ResponseDTO.success("Courses fetched", courses);
    }

    @Transactional
    public ResponseDTO updateCourse(CourseDTO dto) {
        // ✅ Change: Find by ID instead of Name for stability
        Course course = courseRepo.findById(dto.getCourseId())
                .orElseThrow(() -> new NotFoundException("Course not found with ID: " + dto.getCourseId()));

        Department dept = departmentRepo.findById(dto.getDepartmentId())
                .orElseThrow(() -> new NotFoundException("Department not found"));

        // Check if new name already exists in the same department (excluding itself)
        if (!course.getCourseName().equalsIgnoreCase(dto.getCourseName())
                && courseRepo.existsByCourseNameAndDepartment(dto.getCourseName(), dept)) {
            return ResponseDTO.error("Course already exists in this department", null);
        }

        course.setCourseName(dto.getCourseName());
        course.setDepartment(dept);
        course.setFeeAmount(dto.getFeeAmount() != null ? dto.getFeeAmount() : course.getFeeAmount());

        courseRepo.save(course);

        return ResponseDTO.success("Course updated successfully", null);
    }
    // ✅ ADD THIS METHOD - WAS MISSING
    @Transactional
    public ResponseDTO deleteCourse(Long courseId) {
        Course course = courseRepo.findById(courseId)
                .orElseThrow(() -> new NotFoundException("Course not found"));

        // Check if any classes exist under this course
        List<ClassesMaster> classes = classesMasterRepo.findByCourse_CourseId(courseId);
        if (!classes.isEmpty()) {
            return ResponseDTO.error(
                    "Cannot delete course. " + classes.size() + " class(es) are linked to it. Remove classes first.",
                    null
            );
        }

        courseRepo.delete(course);
        return ResponseDTO.success("Course deleted successfully", null);
    }

    // ✅ ADD THIS METHOD - WAS MISSING
    public ResponseDTO getClassesByCourse(Long courseId) {
        Course course = courseRepo.findById(courseId)
                .orElseThrow(() -> new NotFoundException("Course not found"));

        List<ClassesMaster> classes = classesMasterRepo.findByCourse_CourseId(courseId);
        return ResponseDTO.success("Classes fetched", classes);
    }
}