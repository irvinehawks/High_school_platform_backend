package zw.siyansundu.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SubjectDto {
    private Long id;
    
    @NotBlank
    private String subjectName;
    
    private String subjectCode;
    
    private String description;
    
    private Boolean isTypicallyCompulsory;
    
    private Boolean isActive;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    // Additional fields for relationships
    private Long classId; // For class-subject operations
    private Boolean isCompulsory; // For class-specific compulsory/elective flag
    private List<ClassSubjectInfo> classSubjects; // Subjects assigned to classes
    private Long studentCount; // Number of students enrolled
    private Long teacherCount; // Number of teachers teaching
}

@Data
@NoArgsConstructor
@AllArgsConstructor
class ClassSubjectInfo {
    private Long classId;
    private String className;
    private Boolean isCompulsory;
}





