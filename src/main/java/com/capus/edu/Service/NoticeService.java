package com.capus.edu.Service;

import com.capus.edu.DTO.NoticeDTO;
import com.capus.edu.DTO.ResponseDTO;
import com.capus.edu.Exceptions.NotFoundException;
import com.capus.edu.Model.Notice;
import com.capus.edu.Model.User;
import com.capus.edu.Repository.NoticeRepo;
import com.capus.edu.Repository.UserRepo;
import com.capus.edu.mapper.NoticeMapper;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class NoticeService {

    private final NoticeRepo noticeRepo;
    private final UserRepo userRepo;
    private final NoticeMapper noticeMapper; // Injecting the new mapper

    // ── GET ALL ───────────────────────────────────────────────────────────
    public ResponseDTO getAllNotices() {
        // Convert list of entities to list of DTOs
        var notices = noticeRepo.findAll().stream()
                .map(noticeMapper::toDto)
                .toList();
        return ResponseDTO.success("Notices fetched", notices);
    }

    // ── CREATE ────────────────────────────────────────────────────────────
    public ResponseDTO createNotice(NoticeDTO dto, String username) {
        User admin = userRepo.findByUsername(username);

        // MAPPER: Handles title, content, and all attachment fields
        Notice notice = noticeMapper.toEntity(dto);
        notice.setAdmin(admin);

        noticeRepo.save(notice);
        return ResponseDTO.success("Notice created successfully", null);
    }

    // ── UPDATE ────────────────────────────────────────────────────────────
    public ResponseDTO updateNotice(Long noticeId, NoticeDTO dto) {
        Notice notice = noticeRepo.findById(noticeId)
                .orElseThrow(() -> new NotFoundException("Notice not found"));

        // MAPPER: Updates fields while respecting NullValuePropertyMappingStrategy
        noticeMapper.updateEntityFromDto(dto, notice);

        noticeRepo.save(notice);
        return ResponseDTO.success("Notice updated successfully", null);
    }

    // ── DELETE ────────────────────────────────────────────────────────────
    public ResponseDTO deleteNotice(Long noticeId) {
        if (!noticeRepo.existsById(noticeId)) {
            throw new NotFoundException("Notice not found");
        }
        noticeRepo.deleteById(noticeId);
        return ResponseDTO.success("Notice deleted successfully", null);
    }
}