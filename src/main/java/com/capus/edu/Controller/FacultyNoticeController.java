package com.capus.edu.Controller;

import com.capus.edu.DTO.ResponseDTO;
import com.capus.edu.Service.NoticeService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/faculty/notices")
@AllArgsConstructor
public class FacultyNoticeController {

    private final NoticeService noticeService;

    // ── GET ALL NOTICES ────────────────────────────────────────────────
    @GetMapping
    public ResponseEntity<ResponseDTO> getAllNotices() {
        return ResponseEntity.ok(noticeService.getAllNotices());
    }
}