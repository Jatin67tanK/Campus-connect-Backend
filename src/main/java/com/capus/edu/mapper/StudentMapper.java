package com.capus.edu.mapper;

import com.capus.edu.DTO.*;
import com.capus.edu.Model.*;
import org.mapstruct.*;

@Mapper(
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface StudentMapper {



    // 🔄 1. Get Profile: Entity -> DTO
    // Flattens the nested objects into your existing StudentDTO fields
    @Mapping(source = "user.username", target = "username")
    @Mapping(source = "classMaster.course.courseName", target = "course")
    @Mapping(source = "classMaster.semester", target = "semester")
    @Mapping(source = "classMaster.section", target = "section")
    StudentDTO toDto(StudentProfile student);

    // ✨ 2. Create: DTO -> Entity
//    @Mapping(target = "gender", constant = "Not Specified")
    @Mapping(target = "classMaster", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "studentId", ignore = true)
    @Mapping(target = "active", constant = "true")
    @Mapping(target = "rollNo", ignore = true)
    @Mapping(target = "enrollmentNo", ignore = true)
    StudentProfile toEntity(StudentDTO dto);

    // 🆙 3. Update: DTO -> Existing Entity
    @Mapping(target = "classMaster", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "studentId", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "rollNo", ignore = true)
    @Mapping(target = "enrollmentNo", ignore = true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE) // Add this!
    void updateEntityFromDto(StudentDTO dto, @MappingTarget StudentProfile entity);

    // --- Assignment Mapping ---
    @Mapping(source = "assignmentTitle", target = "title")
    @Mapping(source = "subject.subjectId", target = "subjectId")
    @Mapping(source = "subject.subjectName", target = "subjectName")
    @Mapping(source = "uploadedBy.facultyName", target = "facultyName")
    // Complex Logic for className using Java Expression
    @Mapping(target = "className",
            expression = "java(a.getSubject().getClassMaster() != null && a.getSubject().getClassMaster().getCourse() != null ? " +
                    "a.getSubject().getClassMaster().getCourse().getCourseName() + \" Sem \" + a.getSubject().getClassMaster().getSemester() : \"N/A\")")
    AssignmentDTO toAssignmentDto(Assignment a);

    // --- Material Mapping ---
    @Mapping(source = "materialTitle", target = "title")
    @Mapping(source = "subject.subjectName", target = "subjectName")
    @Mapping(source = "uploadedBy.facultyName", target = "facultyName")
    MaterialDTO toMaterialDto(StudyMaterial material);

    // --- Result Mapping ---
    @Mapping(source = "subject.subjectName", target = "subjectName")
    @Mapping(source = "subject.subjectId", target = "subjectCode")
    ResultDTO toResultDto(Result result);
    // --- Payment Mapping ---
    @Mapping(source = "paymentId", target = "paymentId")
    @Mapping(source = "receiptNumber", target = "receiptNumber")
    @Mapping(source = "transactionId", target = "transactionId")
    @Mapping(source = "paidAmount", target = "paidAmount")
    @Mapping(source = "paymentDate", target = "paymentDate")
    // Navigates: Payment -> Fee -> Student -> ClassMaster -> Semester
    @Mapping(target = "semesterLabel",
            expression = "java(payment.getFee().getStudent().getClassMaster() != null ? " +
                    "\"Semester \" + payment.getFee().getStudent().getClassMaster().getSemester() : \"N/A\")")
    PaymentReceiptDTO toReceiptDto(Payment payment);


    // Map DTO to Entity for Creation
    @Mapping(target = "assignmentId", ignore = true)
    @Mapping(target = "subject", ignore = true)      // Set manually after DB lookup
    @Mapping(target = "uploadedBy", ignore = true)   // Set manually from logged-in user
    @Mapping(target = "filePath", ignore = true)     // Set manually after file save
    @Mapping(target = "createdAt", ignore = true)    // Handled by @PrePersist
    Assignment toEntity(AssignmentCreateDTO dto);

    // Map Entity back to DTO for Response
    @Mapping(source = "assignmentTitle", target = "title")
    @Mapping(source = "subject.subjectId", target = "subjectId")
    @Mapping(source = "subject.subjectName", target = "subjectName")
    @Mapping(source = "uploadedBy.facultyName", target = "facultyName")
    AssignmentDTO toDto(Assignment assignment);
}
