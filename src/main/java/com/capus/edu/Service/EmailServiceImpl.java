package com.capus.edu.Service;

import com.capus.edu.Service.EmailService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class EmailServiceImpl implements EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Override
    public void sendStudentAdmissionEmail(String toEmail, String studentName,
                                          Map<String, Object> details) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("🎓 Admission Successful – Welcome to " + details.get("course"));
            helper.setText(buildAdmissionEmailBody(studentName, details), true);

            mailSender.send(message);

        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send admission email: " + e.getMessage());
        }
    }

    @Override
    public void sendFacultyAdmissionEmail(String toEmail, String fullName,
                                          String username, String rawPassword) {
        String subject = "Welcome to Campus Edu – Faculty Account Created";

        String body = """
                Dear %s,

                Your faculty account has been created successfully.

                ──────────────────────────────
                Username : %s
                Password : %s
                ──────────────────────────────

                Please log in and change your password immediately.
                Login at: http://localhost:3000/faculty/login

                Regards,
                Campus Edu Administration
                """.formatted(fullName, username, rawPassword);

        send(toEmail, subject, body);
    }

    private void send(String toEmail, String subject, String body) {
        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setTo(toEmail);
        mail.setSubject(subject);
        mail.setText(body);
        mailSender.send(mail);
    }

    private String buildAdmissionEmailBody(String studentName, Map<String, Object> details) {
        return """
                <html>
                <body style="font-family: Arial, sans-serif; padding: 20px; color: #333;">

                    <h2 style="color: #4CAF50;">🎓 Admission Confirmation</h2>
                    <p>Dear <strong>%s</strong>,</p>
                    <p>Congratulations! You have been successfully admitted. Below are your details:</p>

                    <table border="1" cellpadding="8" cellspacing="0"
                           style="border-collapse: collapse; width: 100%%;">
                        <tr style="background-color: #f2f2f2;">
                            <th align="left">Field</th>
                            <th align="left">Details</th>
                        </tr>
                        <tr><td>Student ID</td><td>%s</td></tr>
                        <tr><td>Roll No</td><td>%s</td></tr>
                        <tr><td>Username</td><td>%s</td></tr>
                        <tr><td>Password</td><td><strong>%s</strong></td></tr>
                        <tr><td>Course</td><td>%s</td></tr>
                        <tr><td>Semester</td><td>%s</td></tr>
                        <tr><td>Section</td><td>%s</td></tr>
                    </table>

                    <p style="color: red;">⚠️ Please change your password after first login.</p>
                    <p>Best Regards,<br><strong>Admission Office</strong></p>

                </body>
                </html>
                """.formatted(
                studentName,
                details.get("studentId"),
                details.get("rollNo"),
                details.get("username"),
                details.get("password"),
                details.get("course"),
                details.get("semester"),
                details.get("section")
        );
    }


}