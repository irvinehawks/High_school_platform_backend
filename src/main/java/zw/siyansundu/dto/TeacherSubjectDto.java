package zw.siyansundu.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TeacherSubjectDto {
    private Long id;
    
    @NotNull
    private Long teacherId;
    
    private String teacherName;
    
    @NotNull
    private Long subjectId;
    
    private String subjectName;
    
    @NotNull
    private Long classId;
    
    private String className;
    
    private Boolean isActive;
    
    private LocalDateTime assignmentDate;
}





