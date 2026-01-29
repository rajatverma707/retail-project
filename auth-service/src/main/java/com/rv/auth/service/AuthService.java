package com.rv.auth.service;

import com.rv.auth.config.JwtService;
import com.rv.auth.dto.*;
import com.rv.auth.entity.Role;
import com.rv.auth.entity.User;
import com.rv.auth.repository.RoleRepository;
import com.rv.auth.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepo;
    private final RoleRepository roleRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final EmailService emailService;

    public AuthService(UserRepository userRepo,
                       RoleRepository roleRepo,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       EmailService emailService) {
        this.userRepo = userRepo;
        this.roleRepo = roleRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
		this.emailService = emailService;
    }

    // ✅ REGISTER
    public UserResponseDTO register(RegisterRequestDTO request) {

        Role role = roleRepo.findByRoleName("ROLE_USER")
                .orElseThrow(() -> new RuntimeException("Role not found"));

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setMobileNum(request.getMobileNum());
        user.getRoles().add(role);

        userRepo.save(user);
        return UserMapper.toDto(user);
    }

    // ✅ LOGIN
    public LoginResponseDTO login(LoginRequestDTO request) {
    	LoginResponseDTO loginResponseDTO= null;
        User user = userRepo.findByEmail(request.email())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            
            loginResponseDTO = new LoginResponseDTO("Invalid credentials","","",0); 
        }else {
        	  String token = jwtService.generateToken(user.getEmail());
        loginResponseDTO =  new LoginResponseDTO(
        		"Logged in successfully",
                token,
                "Bearer",
                900
        );}
      

        return loginResponseDTO;
    }
    
    // ================= FORGOT PASSWORD =================
    public void forgotPassword(ForgotPasswordRequestDTO dto) {
        User user = userRepo.findByEmail(dto.email())
                .orElseThrow(() -> new RuntimeException("User not found"));

        String resetToken = jwtService.generatePasswordResetToken(user.getEmail());

        String resetLink =
                "http://localhost:8080/auth/reset-password?token=" + resetToken;

        emailService.sendEmail(
                user.getEmail(),
                "Reset Password",
                "Click here to reset your password:\n" + resetLink
        );
    }

    // ================= RESET PASSWORD =================
    public void resetPassword(ResetPasswordRequestDTO dto) {
        jwtService.validateResetToken(dto.token());

        String email = jwtService.extractEmail(dto.token());

        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setPassword(passwordEncoder.encode(dto.newPassword()));
        userRepo.save(user);
    }
}
