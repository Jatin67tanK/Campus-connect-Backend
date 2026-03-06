package com.capus.edu.Service;

import com.capus.edu.DTO.*;
import com.capus.edu.Model.*;
import com.capus.edu.Repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HodService {

    private final StudentRepo studentRepo;
    private final FacultyProfileRepo facultyRepo;
    private final AdminProfileRepo adminProfileRepo;
    private final HodProfileRepo hodProfileRepo;
    private final UserRepo userRepo;
    private final FeeRepo feeRepo;
    private final FeedbackRepo feedbackRepo;
    private final NoticeRepo noticeRepo;
    private final PasswordEncoder passwordEncoder;

    // ================= Dashboard Stats =================
    public ResponseDTO getDashboardStats() {
       try {
            DashboardStatsDTO stats = new DashboardStatsDTO();
            stats.setTotalStudents(studentRepo.count());
            stats.setTotalFaculty(facultyRepo.count());
            stats.setTotalAdmins(adminProfileRepo.count());//need more

            Map<String, Long> fees = new HashMap<>();
            fees.put("PAID", feeRepo.countByFeeStatus(FeeStatus.PAID));
            fees.put("PENDING", feeRepo.countByFeeStatus(FeeStatus.PENDING));
            stats.setFeeStatusCounts(fees);

            stats.setUnreadFeedback(feedbackRepo.count()); // Assuming all feedback needs attention

            return ResponseDTO.success("Stats fetched", stats);
        } catch (Exception e) {
           e.printStackTrace(); // 👈 This will print the EXACT line causing the 500 error
           return ResponseDTO.error("Internal Server Error: " + e.getMessage(), null);
       }
    }

    // ================= Admin Management =================
    @Transactional
    public ResponseDTO createAdmin(AdminCreateDTO dto) {
        // 1. Check if Email already exists
        if (userRepo.existsByEmail(dto.getEmail())) {
            return ResponseDTO.error("Email already exists",null);
        }

        // 2. Generate and Check Username
        String generatedUsername = dto.getUsername() != null ? dto.getUsername() : dto.getEmail().split("@")[0];
        if (userRepo.existsByUsername(generatedUsername)) {
            // Add a random number if username exists to prevent 500 crash
            generatedUsername += System.currentTimeMillis() % 1000;
        }

        try {
            // 3. Create and Save User
            User user = new User();
            user.setEmail(dto.getEmail());
            user.setUsername(generatedUsername);
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
            user.setRole(Role.ADMIN);
//            user.setStatus(""); // Ensure status is set
            user = userRepo.save(user);

            // 4. Create and Save Admin Profile
            AdminProfile profile = new AdminProfile();
            profile.setUser(user);
            profile.setIsactive(true);
            profile.setFullName(dto.getName());
            adminProfileRepo.save(profile);

            // 5. Return meaningful data for the React Table
            Map<String, Object> responseData = new HashMap<>();
            responseData.put("id", profile.getAdminId());
            responseData.put("name", profile.getFullName());
            responseData.put("username", user.getUsername());
//            responseData.put("status", user.ge());
            responseData.put("date", LocalDateTime.now());

            return ResponseDTO.success("Admin created successfully", responseData);

        } catch (Exception e) {
            // Log the actual error in console so you can see why it failed
            System.err.println("Error saving admin: " + e.getMessage());
            return ResponseDTO.error("Server error: " + e.getMessage(),null);
        }
    }


    public ResponseDTO getAllAdmins() {
        return ResponseDTO.success("Admins fetched", adminProfileRepo.findAll());
    }

    // ================= Notice Board =================
    public ResponseDTO getAllNotices() {
        return ResponseDTO.success("Notices fetched", noticeRepo.findAll());
    }

    @Transactional
    public ResponseDTO deleteNotice(Long id) {
        noticeRepo.deleteById(id);
        return ResponseDTO.success("Notice deleted", null);
    }

    public ResponseDTO toggleStatus(Long profileId) {
        Optional<AdminProfile> profileOpt = adminProfileRepo.findById(profileId);

        if (profileOpt.isPresent()) {
            AdminProfile profile = profileOpt.get();
            // Flip the status: if true becomes false, if false becomes true
            profile.setIsactive(!profile.isIsactive());
            adminProfileRepo.save(profile);

            String status = profile.isIsactive() ? "Activated" : "Deactivated";
            return ResponseDTO.success("Admin " + status + " successfully", profile);
        }

        return ResponseDTO.error("Admin not found",null);
    }



    public ResponseDTO getFeeReports() {
        try {
            List<Fee> feeRecords = feeRepo.findAll();

            List<FeeReportDTO> reportData = feeRecords.stream()
                    .map(this::convertToFeeReportDTO)
                    .collect(Collectors.toList());

            return ResponseDTO.success("Fee reports fetched successfully", reportData);
        } catch (Exception e) {
            return ResponseDTO.error("Error generating fee report: " + e.getMessage(),null);
        }
    }

    private FeeReportDTO convertToFeeReportDTO(Fee f) {
        // 1. Get Student from the Fee entity
        StudentProfile s = f.getStudent();

        // 2. Handle potential null student to prevent 500 errors
        if (s == null) return null;

        String fullName = (s.getFirstName() != null ? s.getFirstName() : "") + " " +
                (s.getLastName() != null ? s.getLastName() : "");

        // 3. Map real database values
        return new FeeReportDTO(
                s.getRollNo() != null ? String.valueOf(s.getRollNo()) : "N/A",
                fullName.trim(),
                "₹" + (f.getFeeAmount() != null ? f.getFeeAmount() : 0.0), // Real Amount
                f.getFeeStatus() != null ? f.getFeeStatus().name() : "Unpaid", // Real Status
                (f.getFeeStatus().equals( FeeStatus.PAID.toString())) ? "REC-" + f.getFeeId() : "-" // Real Receipt ID
        );
    }
    public ResponseDTO getResultReports() {
        try {
            // 1. Fetch data
            List<StudentProfile> students = studentRepo.findAll();

            if (students == null) {
                return ResponseDTO.success("No students found", new ArrayList<>());
            }

            // 2. Map safely
            List<ResultReportDTO> reportData = students.stream().map(s -> {
                // Safe Roll Number
                String roll = (s.getRollNo() != null) ? String.valueOf(s.getRollNo()) : "N/A";

                // Safe Name
                String fName = (s.getFirstName() != null) ? s.getFirstName() : "";
                String lName = (s.getLastName() != null) ? s.getLastName() : "";
                String fullName = (fName + " " + lName).trim();

                // Safe Course/Class - CHECK YOUR ClassesMaster MODEL FIELD NAME
                // If it is s.getClassMaster().getClassName(), change it below:
                String courseName = "General";
                if (s.getClassMaster() != null) {
                    // Change getCourse() to getClassName() if that's what's in your model
                    courseName = s.getClassMaster().getCourse().toString();
                }

                // Safe Status
                String status = (s.getActive() != null && s.getActive()) ? "Entered" : "Not Entered";

                return new ResultReportDTO(roll, fullName, courseName, "Sem 5", status);
            }).collect(Collectors.toList());

            return ResponseDTO.success("Result reports fetched", reportData);

        } catch (Exception e) {
            // 💡 This will print the EXACT error in your IntelliJ/Eclipse console
            e.printStackTrace();
            return ResponseDTO.error("Backend Error: " + e.getMessage(),null);
        }
    }

    public ResponseDTO getAllHods() {
            return ResponseDTO.success("Fetchall", hodProfileRepo.findAll() );
    }
}