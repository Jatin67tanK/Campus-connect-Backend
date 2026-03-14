package com.capus.edu.Service;

import com.capus.edu.DTO.FeeStatusDTO;
import com.capus.edu.DTO.ResponseDTO;
import com.capus.edu.Exceptions.NotFoundException;
import com.capus.edu.Model.Fee;
import com.capus.edu.Model.FeeStatus;
import com.capus.edu.Repository.FeeRepo;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class FeeService {

    private final FeeRepo feeRepo;

    // ── GET ALL FEES ───────────────────────────────────────────────────────
    public ResponseDTO getAllFees() {
        return ResponseDTO.success("Fees fetched", feeRepo.findAll());
    }

    // ── UPDATE FEE STATUS + TRANSACTION TYPE ──────────────────────────────
    public ResponseDTO updateFeeStatus(Long feeId, FeeStatusDTO dto) {
        Fee fee = feeRepo.findById(feeId)
                .orElseThrow(() -> new NotFoundException("Fee record not found"));

        fee.setFeeStatus(FeeStatus.valueOf(dto.getFeeStatus()));
        fee.setTransactionType(
                "Select".equals(dto.getTransactionType()) ? null : dto.getTransactionType()
        );

        feeRepo.save(fee);
        return ResponseDTO.success("Fee status updated", null);
    }
}