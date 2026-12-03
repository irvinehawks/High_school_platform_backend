package zw.siyansundu.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import zw.siyansundu.entity.ExamType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExamDto {
    private Long id;
    
    @NotBlank(message = "Exam name is required")
    private String examName;
    
    private String description;
    
    @NotNull(message = "Subject must be selected")
    private Long subjectId;
    
    private String subjectName;
    
    private Long teacherId;
    private String teacherName;
    
    @NotNull(message = "Class must be selected")
    private Long classId;
    
    private String className;
    private LocalDate examDate;
    private String startTime;
    private String endTime;
    private Double maxMarks;
    private ExamType examType;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}


