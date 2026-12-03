package zw.siyansundu.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudentSubjectDto {
    private Long id;
    
    @NotNull
    private Long studentId;
    
    private String studentName;
    
    private String studentNumber;
    
    @NotNull
    private Long subjectId;
    
    private String subjectName;
    
    private String subjectCode;
    
    private Boolean isActive;
    
    private LocalDateTime enrollmentDate;
}

@Data
@NoArgsConstructor
@AllArgsConstructor
class StudentSubjectEnrollmentDto {
    @NotNull
    private Long studentId;
    
    @NotNull
    private List<Long> subjectIds; // List of subject IDs to enroll
}





