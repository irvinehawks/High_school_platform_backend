package zw.siyansundu.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TeacherAssignmentDto {
    
    @NotNull
    private Long teacherId;
    
    @NotNull
    private Long classId;
    
    private String teacherName;
    private String className;
    private String classLevel;
}

