package com.capus.edu.Controller;

import com.capus.edu.DTO.ResponseDTO;
import com.capus.edu.DTO.TimetableDTO;
import com.capus.edu.Service.TimetableService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
@AllArgsConstructor
public class TimetableController {

    private final TimetableService timetableService;

    @GetMapping("/timetable")
    public ResponseEntity<ResponseDTO> getAll(
            @RequestParam(required = false) Long classId,
            @RequestParam(required = false) String day) {
        return ResponseEntity.ok(timetableService.getAll(classId, day));
    }

    @PostMapping("/timetable")
    public ResponseEntity<ResponseDTO> create(@RequestBody TimetableDTO dto) {
        return ResponseEntity.ok(timetableService.create(dto));
    }

    @GetMapping("/timetable/{id}")
    public ResponseEntity<ResponseDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(timetableService.getById(id));
    }

    @DeleteMapping("/timetable/{id}")
    public ResponseEntity<ResponseDTO> delete(@PathVariable Long id) {
        return ResponseEntity.ok(timetableService.delete(id));
    }
}