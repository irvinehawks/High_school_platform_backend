package zw.siyansundu.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import zw.siyansundu.dto.LoginRequest;
import zw.siyansundu.dto.LoginResponse;
import zw.siyansundu.dto.SignupRequest;
import zw.siyansundu.dto.SignupResponse;
import zw.siyansundu.service.AuthService;
import zw.siyansundu.entity.User;
import zw.siyansundu.repository.UserRepository;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    @Autowired
    AuthService authService;
    
    @Autowired
    UserRepository userRepository;
    
    @Autowired
    PasswordEncoder encoder;

    @PostMapping("/signin")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            LoginResponse response = authService.authenticateUser(loginRequest);
            return ResponseEntity.ok(response);
        } catch (org.springframework.security.authentication.BadCredentialsException e) {
            return ResponseEntity.status(401).body(new ErrorResponse("Invalid username or password"));
        } catch (Exception e) {
            return ResponseEntity.status(401).body(new ErrorResponse(e.getMessage()));
        }
    }

    @PostMapping("/signup")
    public ResponseEntity<?> registerUser(@Valid @RequestBody SignupRequest signupRequest) {
        try {
            SignupResponse response = authService.registerUser(signupRequest);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }

    @GetMapping("/test")
    public ResponseEntity<?> testAuth() {
        return ResponseEntity.ok(new TestResponse("Authentication test successful"));
    }

    @GetMapping("/check-admin")
    public ResponseEntity<?> checkAdmin() {
        try {
            User adminUser = userRepository.findByUsername("admin").orElse(null);
            if (adminUser != null) {
                return ResponseEntity.ok(new TestResponse("Admin user exists: " + adminUser.getUsername() + " - " + adminUser.getRole()));
            } else {
                return ResponseEntity.ok(new TestResponse("Admin user not found"));
            }
        } catch (Exception e) {
            return ResponseEntity.ok(new TestResponse("Error checking admin user: " + e.getMessage()));
        }
    }

    @GetMapping("/health")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok(new TestResponse("Backend is running"));
    }

    @GetMapping("/test-student-login")
    public ResponseEntity<?> testStudentLogin() {
        try {
            // Find a student user
            User studentUser = userRepository.findByUsername("teststudent").orElse(null);
            if (studentUser != null) {
                return ResponseEntity.ok(new TestResponse("Student user found: " + studentUser.getUsername() + " - Role: " + studentUser.getRole() + " - Active: " + studentUser.getIsActive()));
            } else {
                return ResponseEntity.ok(new TestResponse("No student user found with username 'teststudent'"));
            }
        } catch (Exception e) {
            return ResponseEntity.ok(new TestResponse("Error checking student user: " + e.getMessage()));
        }
    }

    @GetMapping("/test-user-login/{username}")
    public ResponseEntity<?> testUserLogin(@PathVariable String username) {
        try {
            User user = userRepository.findByUsername(username).orElse(null);
            if (user != null) {
                return ResponseEntity.ok(new TestResponse("User found: " + user.getUsername() + " - Role: " + user.getRole() + " - Active: " + user.getIsActive() + " - Email: " + user.getEmail()));
            } else {
                return ResponseEntity.ok(new TestResponse("No user found with username '" + username + "'"));
            }
        } catch (Exception e) {
            return ResponseEntity.ok(new TestResponse("Error checking user: " + e.getMessage()));
        }
    }

    @PostMapping("/test-login")
    public ResponseEntity<?> testLogin(@RequestBody LoginRequest loginRequest) {
        try {
            LoginResponse response = authService.authenticateUser(loginRequest);
            return ResponseEntity.ok(new TestResponse("Login successful: " + response.getUsername() + " - Role: " + response.getRole() + " - Token: " + (response.getAccessToken() != null ? "Present" : "Missing")));
        } catch (Exception e) {
            return ResponseEntity.ok(new TestResponse("Login failed: " + e.getMessage()));
        }
    }

    @PostMapping("/reset-password/{username}")
    public ResponseEntity<?> resetPassword(@PathVariable String username, @RequestBody PasswordResetRequest request) {
        try {
            User user = userRepository.findByUsername(username).orElse(null);
            if (user == null) {
                return ResponseEntity.ok(new TestResponse("User not found: " + username));
            }
            
            // Update password
            user.setPassword(encoder.encode(request.getNewPassword()));
            userRepository.save(user);
            
            return ResponseEntity.ok(new TestResponse("Password reset successful for user: " + username));
        } catch (Exception e) {
            return ResponseEntity.ok(new TestResponse("Password reset failed: " + e.getMessage()));
        }
    }

    // Inner class for test responses
    public static class TestResponse {
        private String message;

        public TestResponse(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }
    }

    // Inner class for error responses
    public static class ErrorResponse {
        private String message;

        public ErrorResponse(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }
    }

    // Inner class for password reset requests
    public static class PasswordResetRequest {
        private String newPassword;

        public PasswordResetRequest() {}

        public PasswordResetRequest(String newPassword) {
            this.newPassword = newPassword;
        }

        public String getNewPassword() {
            return newPassword;
        }

        public void setNewPassword(String newPassword) {
            this.newPassword = newPassword;
        }
    }
}


