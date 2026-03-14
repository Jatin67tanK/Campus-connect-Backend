package com.capus.edu.Controller;

import com.capus.edu.DTO.FeeStatusDTO;
import com.capus.edu.DTO.ResponseDTO;
import com.capus.edu.Service.FeeService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
@AllArgsConstructor
public class FeeController {

    private final FeeService feeService;

    @GetMapping("/fees")
    public ResponseEntity<ResponseDTO> getAllFees() {
        return ResponseEntity.ok(feeService.getAllFees());
    }

    @PutMapping("/fee/{feeId}/status")
    public ResponseEntity<ResponseDTO> updateStatus(
            @PathVariable Long feeId,
            @RequestBody FeeStatusDTO dto) {
        return ResponseEntity.ok(feeService.updateFeeStatus(feeId, dto));
    }
}