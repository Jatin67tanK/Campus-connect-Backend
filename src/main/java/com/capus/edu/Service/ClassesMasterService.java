package com.capus.edu.Service;

import com.capus.edu.DTO.ClassesMasterDTO;
import com.capus.edu.DTO.ResponseDTO;
import com.capus.edu.Exceptions.NotFoundException;
import com.capus.edu.Model.ClassesMaster;
import com.capus.edu.Model.Course;
import com.capus.edu.Repository.ClassesMasterRepo;
import com.capus.edu.Repository.CourseRepo;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@AllArgsConstructor
public class ClassesMasterService {

    private final ClassesMasterRepo classesRepo;
    private final CourseRepo courseRepo;
    // ✅ Create Class
    public ResponseDTO createClass(ClassesMasterDTO dto) {
        List<String> error = new ArrayList<>();

        if (classesRepo.existsByCourse_CourseIdAndSemesterAndSection(dto.getCourseId(), dto.getSemester(), dto.getSection())) {
            error.add("Class already exists with same Course + Semester + Section");
            return ResponseDTO.error("Failde to Add",error);
        }
        ClassesMaster cls = new ClassesMaster();
        Optional<Course> byId = courseRepo.findById(dto.getCourseId());
        cls.setCourse(byId.get());
        cls.setSemester(dto.getSemester());
        cls.setSection(dto.getSection());
        cls.setMaxCapacity(dto.getMaxCapacity());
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
        Optional<Course> byId = courseRepo.findById(dto.getCourseId());
        // Check duplicate for new values
        if (!cls.getCourse().equals(byId.get()) ||
                !cls.getSemester().equals(dto.getSemester()) ||
                !cls.getSection().equals(dto.getSection())) {

            if (classesRepo.existsByCourse_CourseIdAndSemesterAndSection(dto.getCourseId(), dto.getSemester(), dto.getSection())) {
                return ResponseDTO.error("Another class already exists with same Course + Semester + Section",null);
            }
        }

        cls.setCourse(byId.get());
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

