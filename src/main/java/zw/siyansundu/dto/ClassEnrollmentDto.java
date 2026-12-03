package zw.siyansundu.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClassEnrollmentDto {
    
    @NotNull
    private Long studentId;
    
    @NotNull
    private Long classId;
    
    private String studentName;
    private String className;
    private String classLevel;
}

