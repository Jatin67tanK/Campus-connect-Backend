package com.capus.edu.Service;

import com.capus.edu.DTO.NoticeDTO;
import com.capus.edu.DTO.ResponseDTO;
import com.capus.edu.Exceptions.NotFoundException;
import com.capus.edu.Model.Notice;
import com.capus.edu.Model.User;
import com.capus.edu.Repository.NoticeRepo;
import com.capus.edu.Repository.UserRepo;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class NoticeService {

    private final NoticeRepo noticeRepo;
    private final UserRepo userRepo;

    // ── GET ALL ───────────────────────────────────────────────────────────
    public ResponseDTO getAllNotices() {
        return ResponseDTO.success("Notices fetched", noticeRepo.findAll());
    }

    // ── CREATE ────────────────────────────────────────────────────────────
    public ResponseDTO createNotice(NoticeDTO dto, String username) {
        User admin = userRepo.findByUsername(username);

        Notice notice = new Notice();
        notice.setNoticeTitle(dto.getNoticeTitle());
        notice.setNoticeContent(dto.getNoticeContent());
        notice.setAdmin(admin);
        notice.setAttachmentUrl(dto.getAttachmentUrl());
        notice.setAttachmentType(dto.getAttachmentType());
        notice.setAttachmentName(dto.getAttachmentName());

        noticeRepo.save(notice);
        return ResponseDTO.success("Notice created successfully", null);
    }

    // ── UPDATE ────────────────────────────────────────────────────────────
    public ResponseDTO updateNotice(Long noticeId, NoticeDTO dto) {
        Notice notice = noticeRepo.findById(noticeId)
                .orElseThrow(() -> new NotFoundException("Notice not found"));

        notice.setNoticeTitle(dto.getNoticeTitle());
        notice.setNoticeContent(dto.getNoticeContent());
        // null means remove attachment, non-null means update/keep
        notice.setAttachmentUrl(dto.getAttachmentUrl());
        notice.setAttachmentType(dto.getAttachmentType());
        notice.setAttachmentName(dto.getAttachmentName());

        noticeRepo.save(notice);
        return ResponseDTO.success("Notice updated successfully", null);
    }

    // ── DELETE ────────────────────────────────────────────────────────────
    public ResponseDTO deleteNotice(Long noticeId) {
        Notice notice = noticeRepo.findById(noticeId)
                .orElseThrow(() -> new NotFoundException("Notice not found"));
        noticeRepo.delete(notice);
        return ResponseDTO.success("Notice deleted successfully", null);
    }
}