package com.example.practice.services;

import com.example.practice.common.CurrentUser;
import com.example.practice.dto.*;
import com.example.practice.entities.Otp;
import com.example.practice.entities.Role;
import com.example.practice.entities.User;
import com.example.practice.exceptions.*;
import com.example.practice.repositories.OtpRepository;
import com.example.practice.repositories.RoleRepository;
import com.example.practice.repositories.UserRepository;
import com.example.practice.security.JwtUtil;
import com.example.practice.utils.Mapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.coyote.Response;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.NoSuchAlgorithmException;
import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service("authz")
@AllArgsConstructor
@Slf4j
public class AuthServices {

    private UserRepository userRepository;
    private RoleRepository roleRepository;
    private Mapper mapper;
    private JwtUtil jwtUtil;
    private SessionService sessionService;
    private RoleService roleService;
    private CurrentUser currentUser;
    private OtpServices otpServices;

    private OtpRepository otpRepository;
    private EmailService emailService;
    private RateLimiterService rateLimiterService;



    @Transactional
    public ResponseDto<UserDto> register(RegisterDto dto) {
        User user = new User();


        Role role = roleService.findOrCreatDefaulteRole();

        if (userRepository.existsByName(dto.getName()))
            throw new AlreadyExistsException("User Already Exists");

        user.setBalance(0);
        user.setRole(role);
        user.setPassword(dto.getPassword());
        user.setName(dto.getName());
        user.setEmail(dto.getEmail());

        User savedUser = userRepository.save(user);

        UserDto userDto = mapper.mapToUserDto(savedUser);
        return new ResponseDto<>(200, "SUCCESS", userDto);

    }


    public ResponseDto<LoginOtpResponseDto> login(LoginDto dto) throws NoSuchAlgorithmException {
        User user = userRepository.findByEmail(dto.getEmail()).orElseThrow(() -> new NotFoundException("User not found."));

        if (!user.getPassword().equals(dto.getPassword()))
            throw new PasswordsNotMatchException("Wrong Password");

        log.info("User logged in successfully: {}", user.getEmail());

        Otp otp = otpServices.setUpOtp(user);


        log.info("sending email to user = {}" , user.getEmail());
        emailService.sendEmail(
                dto.getEmail(),
                "Your OTP Code",
                "Your OTP is: " + otp.getValue());


        LoginOtpResponseDto response = new LoginOtpResponseDto();
        response.setEmail(user.getEmail());
        response.setNotifiationId(otp.getNotificationId());

        return new ResponseDto<>(200, "SUCCESS", response);

    }

    public ResponseDto<Void> logout(Long userId) {


        UserSession session = sessionService.getSession(userId);

        if (session == null) {
            throw new NotFoundException("Session not found");
        }

        if (!session.getUserId().equals(userId)) {
            throw new NotFoundException("Unauthorized logout attempt");
        }

        sessionService.deleteSession(userId);

        return new ResponseDto<>(200, "Logged out successfully", null);
    }


    public ResponseDto<LoginResponseDto> signInWithOtp(
            SignInOtpRequestDto dto,
            HttpServletRequest req
    ) {

        boolean allowed = rateLimiterService.isAllowed(req);

        if(!allowed)
            throw new MyForbiddenException("Too Many requests in the otp service...");

        User user = userRepository.findByEmail(dto.getEmail())
                .orElseThrow(() -> {
                    log.warn("Login failed: user not found for email={}", dto.getEmail());
                    return new NotFoundException("No User Found For This Email");
                });
        log.info("OTP login attempt started for email={}", dto.getEmail());

        Otp otp = otpServices.getOtp(dto.getEmail(), dto.getNotifiationId());


        log.debug("OTP retrieved. notificationId={}, tries={}, invalid={}",
                otp.getNotificationId(),
                otp.getTries(),
                otp.isInvalid()
        );

        if (dto.getOtp().equals(otp.getValue())) {
            log.info("OTP validated successfully for userId={}", user.getId());


            otp.setInvalid(true);
            otpRepository.save(otp);
            log.info("OTP invalidated after successful login. otpId={}", otp.getId());


            LoginResponseDto response = generateLoginResponse(user, req);
            log.info("User login completed successfully userId={}", user.getId());

            return new ResponseDto<>(200, "SUCCESS", response);

        } else {

            int oldTriesNumber = otp.getTries();
            otp.setTries(oldTriesNumber + 1);

            log.warn(
                    "Invalid OTP attempt for email={} attempt={}/4",
                    dto.getEmail(),
                    otp.getTries()
            );

            if (otp.getTries() >= 4) {

                otp.setInvalid(true);
                otpRepository.save(otp);

                log.warn(
                        "OTP locked due to max attempts. email={}, otpId={}",
                        dto.getEmail(),
                        otp.getId()
                );

                throw new MyForbiddenException(
                        "Otp has reached the number of tries which is 4"
                );
            }

            otpRepository.save(otp);
            throw new ConflictException("Otp is incorrect please try again");
        }
    }


    private LoginResponseDto generateLoginResponse(User user, HttpServletRequest req) {

        String token = jwtUtil.generateToken(user);

        String ipAddress = req.getRemoteAddr();
        String userAgent = req.getHeader("User-Agent");

        log.info("Creating session for userId={} ip={} agent={}",
                user.getId(),
                ipAddress,
                userAgent
        );

        UserSession session = sessionService.createSession(
                user.getId(),
                user.getName(),
                token,
                ipAddress,
                userAgent
        );

        UserDto userDto = mapper.mapToUserDto(user);
        return new LoginResponseDto(userDto, token, session.getUserId().toString());
    }

}
