package com.capus.edu.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class FeeReportDTO {
    private String roll;
    private String name;
    private String amount;
    private String status;
    private String receipt;


}