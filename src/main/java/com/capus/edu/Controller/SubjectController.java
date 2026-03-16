package com.capus.edu.Controller;

import com.capus.edu.DTO.ResponseDTO;
import com.capus.edu.DTO.SubjectDTO;
import com.capus.edu.Service.SubjectService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
@AllArgsConstructor
public class SubjectController {

    private final SubjectService subjectService;

    // Get all subjects
    @GetMapping("/subjects")
    public ResponseEntity<ResponseDTO> getAllSubjects() {
        return ResponseEntity.ok(subjectService.getAllSubjects());
    }

    // Get subjects by class ID
    @GetMapping("/subjects/by-class/{classId}")
    public ResponseEntity<ResponseDTO> getSubjectsByClass(@PathVariable Long classId) {
        return ResponseEntity.ok(subjectService.getSubjectsByClass(classId));
    }

    // Get subjects by course ID
    @GetMapping("/subjects/by-course/{courseId}")
    public ResponseEntity<ResponseDTO> getSubjectsByCourse(@PathVariable Long courseId) {
        return ResponseEntity.ok(subjectService.getSubjectsByCourse(courseId));
    }

    // Create subject
    @PostMapping("/subject")
    public ResponseEntity<ResponseDTO> createSubject(@RequestBody SubjectDTO dto) {
        return ResponseEntity.ok(subjectService.createSubject(dto));
    }

    // Update subject
    @PutMapping("/subject/{subjectId}")
    public ResponseEntity<ResponseDTO> updateSubject(
            @PathVariable Long subjectId,
            @RequestBody SubjectDTO dto) {
        return ResponseEntity.ok(subjectService.updateSubject(subjectId, dto));
    }

    // Toggle subject status
    @PutMapping("/subject/{subjectId}/toggle-status")
    public ResponseEntity<ResponseDTO> toggleStatus(@PathVariable Long subjectId) {
        return ResponseEntity.ok(subjectService.toggleSubjectStatus(subjectId));
    }

    // Assign faculty to subject
    @PutMapping("/subject/{subjectId}/assign-faculty/{facultyId}")
    public ResponseEntity<ResponseDTO> assignFaculty(
            @PathVariable Long subjectId,
            @PathVariable Long facultyId) {
        return ResponseEntity.ok(subjectService.assignFaculty(subjectId, facultyId));
    }

    // Unassign faculty from subject
    @DeleteMapping("/subject/{subjectId}/unassign-faculty")
    public ResponseEntity<ResponseDTO> unassignFaculty(@PathVariable Long subjectId) {
        return ResponseEntity.ok(subjectService.unassignFaculty(subjectId));
    }

    // Delete subject
    @DeleteMapping("/subject/{subjectId}")
    public ResponseEntity<ResponseDTO> deleteSubject(@PathVariable Long subjectId) {
        return ResponseEntity.ok(subjectService.deleteSubject(subjectId));
    }

    // Get faculty available for a subject (based on class assignment)
    @GetMapping("/subject/{subjectId}/available-faculty")
    public ResponseEntity<ResponseDTO> getAvailableFaculty(@PathVariable Long subjectId) {
        return ResponseEntity.ok(subjectService.getAvailableFacultyForSubject(subjectId));
    }
}