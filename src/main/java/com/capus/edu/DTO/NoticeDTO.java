package com.capus.edu.DTO;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NoticeDTO {
    private String noticeTitle;
    private String noticeContent;
    private String attachmentUrl;    // optional
    private String attachmentType;   // "PDF", "IMAGE", "LINK"
    private String attachmentName;   // display label
}