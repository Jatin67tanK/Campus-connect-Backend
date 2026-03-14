package com.capus.edu.Repository;

import com.capus.edu.Model.Notice;
import com.capus.edu.Model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface NoticeRepo extends JpaRepository<Notice,Long> {
}
