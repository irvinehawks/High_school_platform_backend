package zw.siyansundu.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AssignmentSubmissionDto {
    private Long id;
    private Long assignmentId;
    private String assignmentTitle;
    private Long studentId;
    private String studentName;
    private String studentNumber;
    private String submissionText;
    private String submissionFilePath;
    private LocalDateTime submittedAt;
    private Double marksObtained;
    private String feedback;
    private Boolean isGraded;
}


