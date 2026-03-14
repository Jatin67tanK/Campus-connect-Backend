package com.capus.edu.DTO;


import com.capus.edu.Model.FeeStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class FeeDTO {
    private Long feeId;
    private Double feeAmount;
    private FeeStatus feeStatus;
    private String transactionType;

}

