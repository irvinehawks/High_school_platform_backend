package zw.siyansundu.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClassSubjectDto {
    private Long id;
    
    @NotNull
    private Long classId;
    
    private String className;
    
    @NotNull
    private Long subjectId;
    
    private String subjectName;
    
    @NotNull
    private Boolean isCompulsory;
}





