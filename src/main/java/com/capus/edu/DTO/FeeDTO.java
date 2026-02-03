package com.capus.edu.DTO;


import com.capus.edu.Model.FeeStatus;

public class FeeDTO {
    private Long feeId;
    private Double feeAmount;
    private FeeStatus feeStatus;

    // getters & setters
    public Long getFeeId() { return feeId; }
    public void setFeeId(Long feeId) { this.feeId = feeId; }
    public Double getFeeAmount() { return feeAmount; }
    public void setFeeAmount(Double feeAmount) { this.feeAmount = feeAmount; }
    public FeeStatus getFeeStatus() { return feeStatus; }
    public void setFeeStatus(FeeStatus feeStatus) { this.feeStatus = feeStatus; }
}

