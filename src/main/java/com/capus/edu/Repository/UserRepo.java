package com.capus.edu.Repository;

import com.capus.edu.Model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepo extends JpaRepository<User, Long> {
    boolean existsByUsername(String username);


    User findByUsername(String username);

    User findByEmail(String email);

    boolean existsByEmail(String email);
}

