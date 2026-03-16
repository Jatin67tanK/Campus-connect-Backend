package com.capus.edu.Service;

import java.util.Map;

public interface EmailService {
    void sendStudentAdmissionEmail(String toEmail, String studentName,
                                   Map<String, Object> details);

    void sendFacultyAdmissionEmail(String toEmail, String fullName,
                                   String username, String rawPassword);
}