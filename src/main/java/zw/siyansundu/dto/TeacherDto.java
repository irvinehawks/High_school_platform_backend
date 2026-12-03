package zw.siyansundu.dto;

// removed unused validation import
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import zw.siyansundu.entity.Gender;

import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TeacherDto {
    private Long id;
    private String employeeNumber;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private LocalDate dateOfBirth;
    private Gender gender;
    private String address;
    private String qualification;
    private String specialization;
    private LocalDate hireDate;
    private Boolean isActive;
    
    // Login credentials (optional for auto-generation)
    private String username;
    private String password;
    
    // Assigned classes information
    private List<ClassInfo> assignedClasses;
    private int assignedClassCount;
    
    // Inner class for class information
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ClassInfo {
        private Long id;
        private String className;
        private Integer classLevel;
        private String description;
        private Integer capacity;
        private Boolean isActive;
    }
}

