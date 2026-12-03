package zw.siyansundu.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import zw.siyansundu.entity.*;
import zw.siyansundu.repository.ExamRepository;
import zw.siyansundu.repository.ResultRepository;
import zw.siyansundu.repository.StudentRepository;

import java.util.List;

@Service
@Transactional
public class ResultService {
    
    @Autowired
    private ResultRepository resultRepository;
    
    @Autowired
    private StudentRepository studentRepository;
    
    @Autowired
    private ExamRepository examRepository;

    public List<Result> getResultsByStudent(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        return resultRepository.findByStudentOrderByExamDate(student);
    }

    public List<Result> getResultsByExam(Long examId) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("Exam not found"));
        return resultRepository.findByExam(exam);
    }

    public Result createResult(Result result) {
        // Calculate percentage and grade
        if (result.getMarksObtained() != null && result.getMaxMarks() != null) {
            double percentage = (result.getMarksObtained() / result.getMaxMarks()) * 100;
            result.setPercentage(percentage);
            result.setGrade(calculateGrade(percentage));
        }
        
        return resultRepository.save(result);
    }

    public Result updateResult(Long id, Result resultDetails) {
        Result result = resultRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Result not found"));

        result.setMarksObtained(resultDetails.getMarksObtained());
        result.setMaxMarks(resultDetails.getMaxMarks());
        result.setRemarks(resultDetails.getRemarks());

        // Recalculate percentage and grade
        if (result.getMarksObtained() != null && result.getMaxMarks() != null) {
            double percentage = (result.getMarksObtained() / result.getMaxMarks()) * 100;
            result.setPercentage(percentage);
            result.setGrade(calculateGrade(percentage));
        }

        return resultRepository.save(result);
    }

    public void deleteResult(Long id) {
        resultRepository.deleteById(id);
    }

    private String calculateGrade(double percentage) {
        if (percentage >= 90) return "A+";
        if (percentage >= 80) return "A";
        if (percentage >= 70) return "B+";
        if (percentage >= 60) return "B";
        if (percentage >= 50) return "C+";
        if (percentage >= 40) return "C";
        if (percentage >= 30) return "D";
        return "F";
    }
}






