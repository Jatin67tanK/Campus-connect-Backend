package com.capus.edu.mapper;

import com.capus.edu.DTO.NoticeDTO;
import com.capus.edu.Model.Notice;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(
        componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface NoticeMapper {

    // Entity -> DTO (For fetching)
    NoticeDTO toDto(Notice notice);

    // DTO -> Entity (For creation)
    @Mapping(target = "noticeId", ignore = true)
    @Mapping(target = "admin", ignore = true)     // Set manually in service
    @Mapping(target = "createdAt", ignore = true) // Handled by @PrePersist
    Notice toEntity(NoticeDTO dto);

    // DTO -> Existing Entity (For updates)
    @Mapping(target = "noticeId", ignore = true)
    @Mapping(target = "admin", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    void updateEntityFromDto(NoticeDTO dto, @MappingTarget Notice notice);
}