package com.capus.edu.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FeeStatusDTO {
    private String feeStatus;       // "PAID" or "PENDING"
    private String transactionType; // "Cash", "Online", "Cheque", "Select"
}