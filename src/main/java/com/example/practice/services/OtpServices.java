package com.example.practice.services;


import com.example.practice.entities.Otp;
import com.example.practice.entities.User;
import com.example.practice.exceptions.NotFoundException;
import com.example.practice.repositories.OtpRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@AllArgsConstructor
public class OtpServices {
    private OtpRepository otpRepository;
    private static final String RANDOM_STRING = "SHA1PRNG";
    private static final int INITIAL_TRIES_NUMBER = 0;
    private static final int OTP_LENGTH = 6;
    private static final int OTP_EXIPRATION = 5;

    public Otp setUpOtp(User user) throws NoSuchAlgorithmException {

        LocalDateTime createDate = LocalDateTime.now();
        LocalDateTime expireDate = createDate.plusMinutes(OTP_EXIPRATION);

        Otp otp = new Otp();
        otp.setUser(user);
        otp.setValue(generateRandomOtpNumber());
        otp.setCreated_at(createDate);
        otp.setExpires_at(expireDate);
        otp.setTries(INITIAL_TRIES_NUMBER);
        otp.setNotificationId(generateNotificationId(user.getId()));

        return otpRepository.save(otp);
    }


    private String generateRandomOtpNumber() throws NoSuchAlgorithmException {
        SecureRandom random = SecureRandom.getInstance(RANDOM_STRING);
        StringBuilder otp = new StringBuilder(6);
        for (int i = 0; i < OTP_LENGTH; i++)
            otp.append(random.nextInt(10));
        return otp.toString();
    }

    private String generateNotificationId(Long userId) {
        return userId + "-" + System.currentTimeMillis() + "-" + UUID.randomUUID();

    }


    public Otp getOtp(String email , String notifyId){
        return otpRepository.getValidOtp(email , notifyId).orElseThrow((() ->  new NotFoundException("No Otp Found For This Notify Or Email")));

    }
}
