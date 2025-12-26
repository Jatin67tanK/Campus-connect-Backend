package com.capus.edu.Util;

import com.capus.edu.Model.Role;
import com.capus.edu.Model.User;
import com.capus.edu.Repository.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DefaultUserLoader implements CommandLineRunner {

    @Autowired
    private UserRepo userRepository;

    @Override
    public void run(String... args) throws Exception {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        if(!userRepository.existsByUsername("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setEmail("admin@university.edu"); // ✅ add email
            admin.setPassword(encoder.encode("admin123"));
            admin.setRole(Role.ADMIN);
            userRepository.save(admin);
            System.out.println("Admin user created!");
        }

        if(!userRepository.existsByUsername("hod_cs")) {
            User hod = new User();
            hod.setUsername("hod_cs");
            hod.setEmail("hod@university.edu"); // ✅ add email
            hod.setPassword(encoder.encode("hod123"));
            hod.setRole(Role.HOD);
            userRepository.save(hod);
            System.out.println("HOD user created!");
        }
    }
}
