package com.capus.edu.Repository;

import com.capus.edu.Model.ClassesMaster;
import com.capus.edu.Model.FacultyProfile;
import com.capus.edu.Model.Timetable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TimetableRepo extends JpaRepository<Timetable, Long> {

    List<Timetable> findByClassMaster(ClassesMaster classMaster);

    List<Timetable> findByClassMasterAndDay(ClassesMaster classMaster, String day);

    // Clash detection — same class, same day, same time slot
    boolean existsByClassMasterAndDayAndTimeSlot(
            ClassesMaster classMaster, String day, String timeSlot);

    // Clash detection on edit — exclude self
    boolean existsByClassMasterAndDayAndTimeSlotAndTimetableIdNot(
            ClassesMaster classMaster, String day, String timeSlot, Long timetableId);

    // Faculty clash — same faculty, same day, same time
    boolean existsByFacultyAndDayAndTimeSlot(
            FacultyProfile faculty, String day, String timeSlot);
}