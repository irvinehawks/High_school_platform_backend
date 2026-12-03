package zw.siyansundu.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AssignmentDto {
    private Long id;
    
    @NotBlank(message = "Assignment title is required")
    private String title;
    
    private String description;
    
    @NotNull(message = "Subject must be selected")
    private Long subjectId;
    
    private String subjectName;
    
    private Long teacherId;
    private String teacherName;
    
    @NotNull(message = "Class must be selected")
    private Long classId;
    
    private String className;
    private LocalDate dueDate;
    private Double maxMarks;
    private String filePath;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}


