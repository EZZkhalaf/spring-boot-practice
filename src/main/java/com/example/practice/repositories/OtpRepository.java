package com.example.practice.repositories;

import com.example.practice.entities.Otp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

public interface OtpRepository extends JpaRepository<Otp , Long> {


    @Query("""
        select o
        from Otp o 
        where o.user.email = :email
        and o.notificationId = :notifyId
        and o.invalid = false
        and o.expires_at > CURRENT_TIMESTAMP

""")
    Optional<Otp> getValidOtp(@Param("email") String email ,@Param("notifyId") String notifyId);



    @Modifying
    @Transactional
    @Query("""

    DELETE FROM Otp o 
    where o.invalid = true
    or o.expires_at < CURRENT_TIMESTAMP
""")


    void deleteUnusedOtps();
}
