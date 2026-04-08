package com.example.practice.utils;


import com.example.practice.repositories.OtpRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@AllArgsConstructor
public class CleanUp {
    private OtpRepository otpRepository;

    @Scheduled(fixedRate = 30000)
    public void cleanExpiredOtps() {

        otpRepository.deleteUnusedOtps();
        log.info("deleted the otps");
    }

}
