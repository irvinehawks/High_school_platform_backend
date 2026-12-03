package zw.siyansundu.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import zw.siyansundu.entity.ExamType;

import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExamTimetableDto {
    private LocalDate examDate;
    private List<ExamDto> exams;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ExamDto {
        private Long id;
        private String examName;
        private String subjectName;
        private String className;
        private String startTime;
        private String endTime;
        private ExamType examType;
    }
}


