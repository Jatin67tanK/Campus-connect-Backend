package com.capus.edu.Controller;

import com.capus.edu.DTO.ResponseDTO;
import com.capus.edu.DTO.StudyMaterialCreateDTO;
import com.capus.edu.Service.FacultyStudyMaterialService;
import lombok.AllArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/faculty/study-materials")
@AllArgsConstructor
public class FacultyStudyMaterialController {

    private final FacultyStudyMaterialService materialService;

    // ── CREATE MATERIAL ────────────────────────────────────────────────
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ResponseDTO> createMaterial(
            Principal principal,
            @ModelAttribute StudyMaterialCreateDTO dto) {
        return ResponseEntity.ok(
                materialService.createMaterial(principal.getName(), dto));
    }

    // ── GET MY MATERIALS ───────────────────────────────────────────────
    @GetMapping("/my")
    public ResponseEntity<ResponseDTO> getMyMaterials(Principal principal) {
        return ResponseEntity.ok(
                materialService.getMyMaterials(principal.getName()));
    }

    // ── GET MATERIALS BY SUBJECT ───────────────────────────────────────
    @GetMapping("/subject/{subjectId}")
    public ResponseEntity<ResponseDTO> getMaterialsBySubject(
            @PathVariable Long subjectId) {
        return ResponseEntity.ok(
                materialService.getMaterialsBySubject(subjectId));
    }

    // ── DELETE MATERIAL ────────────────────────────────────────────────
    @DeleteMapping("/{materialId}")
    public ResponseEntity<ResponseDTO> deleteMaterial(
            @PathVariable Long materialId) {
        return ResponseEntity.ok(
                materialService.deleteMaterial(materialId));
    }
}