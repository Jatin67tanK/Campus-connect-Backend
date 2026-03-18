package com.capus.edu.DTO;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;

@Getter
@Setter
public class PaymentReceiptDTO {
    private Long paymentId;
    private String receiptNumber;
    private String transactionId;
    private Double paidAmount;
    private LocalDate paymentDate;
    private String semesterLabel; // Custom mapping like "Semester 6"
}