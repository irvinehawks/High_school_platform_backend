package zw.siyansundu.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClassDto {
    
    private Long id;
    private String className;
    private Integer classLevel;
    private String description;
    private Integer capacity;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Class teacher ID only (no full object to avoid circular reference)
    private Long classTeacherId;
}



