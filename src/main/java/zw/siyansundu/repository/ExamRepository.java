package zw.siyansundu.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import zw.siyansundu.entity.Exam;
import zw.siyansundu.entity.ExamType;
import zw.siyansundu.entity.SchoolClass;
import zw.siyansundu.entity.Subject;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ExamRepository extends JpaRepository<Exam, Long> {
    List<Exam> findBySchoolClass(SchoolClass schoolClass);
    List<Exam> findBySubject(Subject subject);
    List<Exam> findByExamType(ExamType examType);
    
    @Query("SELECT e FROM Exam e WHERE e.schoolClass = :schoolClass AND e.examDate >= :currentDate ORDER BY e.examDate ASC")
    List<Exam> findUpcomingExamsByClass(@Param("schoolClass") SchoolClass schoolClass, @Param("currentDate") LocalDate currentDate);
    
    @Query("SELECT e FROM Exam e WHERE e.schoolClass = :schoolClass AND e.examDate < :currentDate ORDER BY e.examDate DESC")
    List<Exam> findPastExamsByClass(@Param("schoolClass") SchoolClass schoolClass, @Param("currentDate") LocalDate currentDate);
}






