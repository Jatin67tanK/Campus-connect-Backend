package com.capus.edu.Service;

import com.capus.edu.DTO.AdminDashboardDTO;
import com.capus.edu.DTO.CreateAdminDTO;
import com.capus.edu.DTO.ResponseDTO;
import com.capus.edu.Model.AdminProfile;
import com.capus.edu.Model.FeeStatus;
import com.capus.edu.Model.Role;
import com.capus.edu.Model.User;
import com.capus.edu.Repository.*;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class AdminService {

    private final StudentRepo studentRepo;
    private final FacultyProfileRepo facultyRepo;
    private final FeeRepo feeRepo;
    private final UserRepo userRepo;
    private final NoticeRepo noticeRepo;
    private final PasswordEncoder passwordEncoder;
    private final AdminProfileRepo adminProfileRepo;

    @Transactional
    public void createAdmin(CreateAdminDTO dto) {

        User user = new User();
        user.setUsername(dto.username);
        user.setEmail(dto.email);
        user.setPassword(passwordEncoder.encode(dto.password));
        user.setRole(Role.ADMIN);
        userRepo.save(user);

        AdminProfile profile = new AdminProfile();
        profile.setUser(user);
        profile.setFullName(dto.fullName);
        profile.setPhone(dto.phone);

        adminProfileRepo.save(profile);
    }


    public ResponseDTO getDashboardData() {

        long studentCount = studentRepo.count();
        long facultyCount = facultyRepo.count();
        long pendingFees = feeRepo.countByFeeStatus(FeeStatus.PENDING);
        long noticeCount = noticeRepo.count();

        AdminDashboardDTO dashboard = new AdminDashboardDTO(
                studentCount,
                facultyCount,
                pendingFees,
                noticeCount
        );

        return ResponseDTO.success("Dashboard data fetched successfully", dashboard);
    }
}
