package com.capus.edu.Service;

import com.capus.edu.Repository.NoticeRepo;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class NoticeService {
    private final NoticeRepo noticeRepo;



}
