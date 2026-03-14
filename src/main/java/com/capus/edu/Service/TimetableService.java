package com.capus.edu.Service;

import com.capus.edu.DTO.ResponseDTO;
import com.capus.edu.DTO.TimetableDTO;
import com.capus.edu.Exceptions.NotFoundException;
import com.capus.edu.Model.ClassesMaster;
import com.capus.edu.Model.FacultyProfile;
import com.capus.edu.Model.Subject;
import com.capus.edu.Model.Timetable;
import com.capus.edu.Repository.ClassesMasterRepo;
import com.capus.edu.Repository.FacultyRepo;
import com.capus.edu.Repository.SubjectRepo;
import com.capus.edu.Repository.TimetableRepo;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class TimetableService {

    private final TimetableRepo timetableRepo;
    private final ClassesMasterRepo classMasterRepo;
    private final SubjectRepo subjectRepo;
    private final FacultyRepo facultyRepo;

    // ── GET ALL (optional filters) ─────────────────────────────────────────
    public ResponseDTO getAll(Long classId, String day) {
        if (classId != null && day != null && !day.isEmpty()) {
            ClassesMaster classMaster = classMasterRepo.findById(classId)
                    .orElseThrow(() -> new NotFoundException("Class not found"));
            return ResponseDTO.success("Timetable fetched",
                    timetableRepo.findByClassMasterAndDay(classMaster, day));
        }

        if (classId != null) {
            ClassesMaster classMaster = classMasterRepo.findById(classId)
                    .orElseThrow(() -> new NotFoundException("Class not found"));
            return ResponseDTO.success("Timetable fetched",
                    timetableRepo.findByClassMaster(classMaster));
        }

        return ResponseDTO.success("Timetable fetched", timetableRepo.findAll());
    }

    // ── CREATE ─────────────────────────────────────────────────────────────
    @Transactional
    public ResponseDTO create(TimetableDTO dto) {
        ClassesMaster classMaster = classMasterRepo.findById(dto.getClassId())
                .orElseThrow(() -> new NotFoundException("Class not found"));

        Subject subject = subjectRepo.findById(dto.getSubjectId())
                .orElseThrow(() -> new NotFoundException("Subject not found"));

        FacultyProfile faculty = facultyRepo.findById(dto.getFacultyId())
                .orElseThrow(() -> new NotFoundException("Faculty not found"));

        // ── CLASH CHECK 1: same class, same day, same slot ─────────────────
        if (timetableRepo.existsByClassMasterAndDayAndTimeSlot(
                classMaster, dto.getDay(), dto.getTimeSlot())) {
            return ResponseDTO.error(
                    "Time slot '" + dto.getTimeSlot() + "' on " + dto.getDay() +
                            " is already occupied for this class.", null);
        }

        // ── CLASH CHECK 2: faculty already assigned elsewhere at same time ──
        if (timetableRepo.existsByFacultyAndDayAndTimeSlot(
                faculty, dto.getDay(), dto.getTimeSlot())) {
            return ResponseDTO.error(
                    "Faculty is already assigned to another class at this time slot.", null);
        }

        Timetable entry = new Timetable();
        entry.setClassMaster(classMaster);
        entry.setSubject(subject);
        entry.setFaculty(faculty);
        entry.setDay(dto.getDay());
        entry.setTimeSlot(dto.getTimeSlot());
        entry.setRoom(dto.getRoom());

        timetableRepo.save(entry);
        return ResponseDTO.success("Timetable entry added", null);
    }

    // ── UPDATE ─────────────────────────────────────────────────────────────
    @Transactional
    public ResponseDTO update(Long timetableId, TimetableDTO dto) {
        Timetable entry = timetableRepo.findById(timetableId)
                .orElseThrow(() -> new NotFoundException("Timetable entry not found"));

        ClassesMaster classMaster = classMasterRepo.findById(dto.getClassId())
                .orElseThrow(() -> new NotFoundException("Class not found"));

        Subject subject = subjectRepo.findById(dto.getSubjectId())
                .orElseThrow(() -> new NotFoundException("Subject not found"));

        FacultyProfile faculty = facultyRepo.findById(dto.getFacultyId())
                .orElseThrow(() -> new NotFoundException("Faculty not found"));

        // ── CLASH CHECK (exclude self) ──────────────────────────────────────
        if (timetableRepo.existsByClassMasterAndDayAndTimeSlotAndTimetableIdNot(
                classMaster, dto.getDay(), dto.getTimeSlot(), timetableId)) {
            return ResponseDTO.error(
                    "Time slot '" + dto.getTimeSlot() + "' on " + dto.getDay() +
                            " is already occupied for this class.", null);
        }

        entry.setClassMaster(classMaster);
        entry.setSubject(subject);
        entry.setFaculty(faculty);
        entry.setDay(dto.getDay());
        entry.setTimeSlot(dto.getTimeSlot());
        entry.setRoom(dto.getRoom());

        timetableRepo.save(entry);
        return ResponseDTO.success("Timetable entry updated", null);
    }

    // ── DELETE ─────────────────────────────────────────────────────────────
    @Transactional
    public ResponseDTO delete(Long timetableId) {
        Timetable entry = timetableRepo.findById(timetableId)
                .orElseThrow(() -> new NotFoundException("Timetable entry not found"));
        timetableRepo.delete(entry);
        return ResponseDTO.success("Timetable entry deleted", null);
    }

    public ResponseDTO getById(Long timetableId) {
        Timetable entry = timetableRepo.findById(timetableId)
                .orElseThrow(() -> new NotFoundException("Timetable entry not found"));
        return ResponseDTO.success("Timetable entry fetched", entry);
    }
}