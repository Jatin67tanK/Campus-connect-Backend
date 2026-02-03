package com.capus.edu.Service;

import com.capus.edu.DTO.ClassesMasterDTO;
import com.capus.edu.DTO.ResponseDTO;
import com.capus.edu.Exceptions.NotFoundException;
import com.capus.edu.Model.ClassesMaster;
import com.capus.edu.Repository.ClassesMasterRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ClassesMasterService {

    @Autowired
    private ClassesMasterRepo classesRepo;

    // ✅ Create Class
    public ResponseDTO createClass(ClassesMasterDTO dto) {
        List<String> error = new ArrayList<>();

        if (classesRepo.existsByCourseAndSemesterAndSection(dto.getCourse(), dto.getSemester(), dto.getSection())) {
            error.add("Class already exists with same Course + Semester + Section");
            return ResponseDTO.error("Failde to Add",null,error);
        }
        ClassesMaster cls = new ClassesMaster();
        cls.setCourse(dto.getCourse());
        cls.setSemester(dto.getSemester());
        cls.setSection(dto.getSection());
        classesRepo.save(cls);
        return ResponseDTO.success("Class created successfully", cls);
    }

    // ✅ Get all classes
    public ResponseDTO getAllClasses() {
        List<ClassesMaster> classesList = classesRepo.findAll();
        return ResponseDTO.success("Classes fetched successfully", classesList);
    }

    // ✅ Update class
    public ResponseDTO updateClass(Long classId, ClassesMasterDTO dto) {
        ClassesMaster cls = classesRepo.findById(classId)
                .orElseThrow(() -> new NotFoundException("Class not found with ID: " + classId));

        // Check duplicate for new values
        if (!cls.getCourse().equals(dto.getCourse()) ||
                !cls.getSemester().equals(dto.getSemester()) ||
                !cls.getSection().equals(dto.getSection())) {

            if (classesRepo.existsByCourseAndSemesterAndSection(dto.getCourse(), dto.getSemester(), dto.getSection())) {
                return ResponseDTO.error("Another class already exists with same Course + Semester + Section");
            }
        }

        cls.setCourse(dto.getCourse());
        cls.setSemester(dto.getSemester());
        cls.setSection(dto.getSection());
        classesRepo.save(cls);

        return ResponseDTO.success("Class updated successfully", cls);
    }

    // ✅ Delete class
    public ResponseDTO deleteClass(Long classId) {
        ClassesMaster cls = classesRepo.findById(classId)
                .orElseThrow(() -> new NotFoundException("Class not found with ID: " + classId));
        classesRepo.delete(cls);
        return ResponseDTO.success("Class deleted successfully", null);
    }
}

