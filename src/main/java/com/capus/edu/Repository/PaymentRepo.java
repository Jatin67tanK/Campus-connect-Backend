package com.capus.edu.Repository;


import com.capus.edu.Model.Fee;
import com.capus.edu.Model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PaymentRepo extends JpaRepository<Payment, Long> {
    List<Payment> findByFee(Fee fee);
}
