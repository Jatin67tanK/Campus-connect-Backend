package com.capus.edu.Controller;

import com.capus.edu.DTO.ResponseDTO;
import com.capus.edu.Service.FeedBackService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
@AllArgsConstructor
public class FeedbackController {

    private final FeedBackService feedBackService;

    @GetMapping("/feedbacks")
    public ResponseEntity<ResponseDTO> getAll() {
        return ResponseEntity.ok(feedBackService.getAllFeedbacks());
    }

    @PutMapping("/feedback/{id}/read")
    public ResponseEntity<ResponseDTO> markAsRead(@PathVariable Long id) {
        return ResponseEntity.ok(feedBackService.markAsRead(id));
    }
}