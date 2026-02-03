package com.capus.edu.Controller;


import com.capus.edu.DTO.ClassesMasterDTO;
import com.capus.edu.DTO.ResponseDTO;
import com.capus.edu.Service.ClassesMasterService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/classes")
public class ClassesMasterController {

    @Autowired
    private ClassesMasterService classesService;

    @PostMapping("/create")
    public ResponseEntity<ResponseDTO> createClass(@Valid @RequestBody ClassesMasterDTO dto) {
        return ResponseEntity.ok(classesService.createClass(dto));
    }

    @GetMapping("/all")
    public ResponseEntity<ResponseDTO> getAllClasses() {
        return ResponseEntity.ok(classesService.getAllClasses());
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<ResponseDTO> updateClass(@PathVariable("id") Long classId,
                                                   @Valid @RequestBody ClassesMasterDTO dto) {
        return ResponseEntity.ok(classesService.updateClass(classId, dto));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<ResponseDTO> deleteClass(@PathVariable("id") Long classId) {
        return ResponseEntity.ok(classesService.deleteClass(classId));
    }
}
