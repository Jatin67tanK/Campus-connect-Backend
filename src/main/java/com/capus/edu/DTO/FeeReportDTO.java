package com.capus.edu.DTO;

public class FeeReportDTO {
    private String roll;
    private String name;
    private String amount;
    private String status;
    private String receipt;

    public FeeReportDTO(String roll, String name, String amount, String status, String receipt) {
        this.roll = roll;
        this.name = name;
        this.amount = amount;
        this.status = status;
        this.receipt = receipt;
    }

    // Getters and Setters
    public String getRoll() { return roll; }
    public String getName() { return name; }
    public String getAmount() { return amount; }
    public String getStatus() { return status; }
    public String getReceipt() { return receipt; }
}