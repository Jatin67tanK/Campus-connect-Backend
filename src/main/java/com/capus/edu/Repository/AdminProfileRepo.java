package com.capus.edu.Repository;

import com.capus.edu.Model.AdminProfile;
import org.hibernate.sql.ast.tree.expression.JdbcParameter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AdminProfileRepo extends JpaRepository<AdminProfile, Long> {
}
