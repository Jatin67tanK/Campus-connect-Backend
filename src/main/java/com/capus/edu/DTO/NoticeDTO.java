package com.capus.edu.DTO;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NoticeDTO {
    private String noticeTitle;
    private String noticeContent;
//    private Long adminId;   // only used on create, ignored on update
}