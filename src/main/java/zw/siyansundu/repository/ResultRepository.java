package zw.siyansundu.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import zw.siyansundu.entity.Exam;
import zw.siyansundu.entity.Result;
import zw.siyansundu.entity.Student;

import java.util.List;

@Repository
public interface ResultRepository extends JpaRepository<Result, Long> {
    List<Result> findByStudent(Student student);
    List<Result> findByExam(Exam exam);
    
    @Query("SELECT r FROM Result r WHERE r.student = :student AND r.exam.subject = :subject")
    List<Result> findByStudentAndSubject(@Param("student") Student student, @Param("subject") Object subject);
    
    @Query("SELECT r FROM Result r WHERE r.student = :student ORDER BY r.exam.examDate DESC")
    List<Result> findByStudentOrderByExamDate(@Param("student") Student student);
}






