package com.capus.edu.DTO;


import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PaymentDTO {
    private Long paymentId;
    private String receiptNumber;
    private String transactionId;
    private LocalDate paymentDate;
    private Double paidAmount;

    // getters & setters


}
