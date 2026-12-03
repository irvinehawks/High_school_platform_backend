package zw.siyansundu.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ParentDto {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private String address;
    private String relationshipType;
    private Boolean isActive;
    
    // Login credentials (optional for auto-generation)
    private String username;
    private String password;
    
    // Student numbers to link this parent to students
    private List<String> studentNumbers;
    
    // Students information (for display)
    private List<StudentInfo> students;
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Inner class for student information
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StudentInfo {
        private Long id;
        private String studentNumber;
        private String firstName;
        private String lastName;
        private String className;
        private String relationshipType;
    }
}


