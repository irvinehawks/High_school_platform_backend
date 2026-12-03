package zw.siyansundu.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClassWithDetailsDto {
    
    private Long id;
    private String className;
    private Integer classLevel;
    private String description;
    private Integer capacity;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Class teacher information
    private Long classTeacherId;
    private String classTeacherName;
    private String classTeacherEmail;
    private String classTeacherSpecialization;
    
    // Student count
    private Integer studentCount;
    
    // List of students in the class
    private List<StudentDto> students;
}

