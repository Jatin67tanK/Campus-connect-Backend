package com.capus.edu.Service;

import com.capus.edu.DTO.AssignmentDTO;
import com.capus.edu.DTO.ResponseDTO;
import com.capus.edu.DTO.StudyMaterialDTO;
import com.capus.edu.DTO.SubjectDTO;
import com.capus.edu.Exceptions.NotFoundException;
import com.capus.edu.Model.Assignment;
import com.capus.edu.Model.FacultyProfile;
import com.capus.edu.Model.StudyMaterial;
import com.capus.edu.Model.Subject;
import com.capus.edu.Repository.AssignmentRepo;
import com.capus.edu.Repository.FacultyProfileRepo;
import com.capus.edu.Repository.StudyMaterialRepo;
import com.capus.edu.Repository.SubjectRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class FacultyService {

    @Autowired
     FacultyProfileRepo facultyRepo;

    @Autowired
     SubjectRepo subjectRepo;

    @Autowired
     AssignmentRepo assignmentRepo;

    @Autowired
     StudyMaterialRepo studyMaterialRepo;

    // ✅ Fetch faculty profile
    public ResponseDTO getFacultyProfile(Long facultyId) {
        FacultyProfile faculty = facultyRepo.findById(facultyId)
                .orElseThrow(() -> new NotFoundException("Faculty not found with ID: " + facultyId));

        return ResponseDTO.success("Faculty profile fetched successfully", faculty);
    }

    // ✅ Fetch subjects assigned to faculty
    public List<SubjectDTO> getFacultySubjects(Long facultyId) {
        FacultyProfile faculty = facultyRepo.findById(facultyId)
                .orElseThrow(() -> new NotFoundException("Faculty not found"));

        // Fetch subjects correctly using property 'faculty'
        List<Subject> subjects = subjectRepo.findByFaculty(faculty);

        return subjects.stream()
                .map(s -> new SubjectDTO(
                        s.getSubjectId(),
                        s.getSubjectName(),
                        s.getClassMaster().getCourse() + "-" +
                                s.getClassMaster().getSemester() +
                                s.getClassMaster().getSection()
                ))
                .collect(Collectors.toList());
    }

    // ✅ Fetch assignments uploaded by faculty
    public ResponseDTO getAssignmentsByFaculty(Long facultyId) {
        FacultyProfile faculty = facultyRepo.findById(facultyId)
                .orElseThrow(() -> new NotFoundException("Faculty not found with ID: " + facultyId));

        List<AssignmentDTO> assignments = assignmentRepo.findByUploadedBy(faculty)
                .stream()
                .map(a -> new AssignmentDTO(
                        a.getAssignmentId(),
                        a.getAssignmentTitle(),
                        a.getFilePath(),
                        a.getSubject().getSubjectName()
                ))
                .collect(Collectors.toList());

        return ResponseDTO.success("Assignments fetched successfully", assignments);
    }

    // ✅ Fetch study materials uploaded by faculty
    public ResponseDTO getMaterialsByFaculty(Long facultyId) {
        FacultyProfile faculty = facultyRepo.findById(facultyId)
                .orElseThrow(() -> new NotFoundException("Faculty not found with ID: " + facultyId));

        List<StudyMaterialDTO> materials = studyMaterialRepo.findByUploadedBy(faculty)
                .stream()
                .map(m -> new StudyMaterialDTO(
                        m.getMaterialId(),
                        m.getMaterialTitle(),
                        m.getFilePath(),
                        m.getSubject().getSubjectName()
                ))
                .collect(Collectors.toList());

        return ResponseDTO.success("Study materials fetched successfully", materials);
    }

}
