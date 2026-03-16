package com.capus.edu.mapper;

import com.capus.edu.DTO.StudentDTO;
import com.capus.edu.Model.StudentProfile;
import org.mapstruct.Mapper;

@Mapper
public interface StudentMapper {
    StudentDTO toDto(StudentProfile student);
}
