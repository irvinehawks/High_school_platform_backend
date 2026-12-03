package zw.siyansundu.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import zw.siyansundu.entity.Assignment;
import zw.siyansundu.entity.AssignmentSubmission;
import zw.siyansundu.entity.Student;

import java.util.List;
import java.util.Optional;

@Repository
public interface AssignmentSubmissionRepository extends JpaRepository<AssignmentSubmission, Long> {
    List<AssignmentSubmission> findByStudent(Student student);
    List<AssignmentSubmission> findByAssignment(Assignment assignment);
    
    @Query("SELECT s FROM AssignmentSubmission s WHERE s.assignment = :assignment AND s.student = :student")
    Optional<AssignmentSubmission> findByAssignmentAndStudent(@Param("assignment") Assignment assignment, @Param("student") Student student);
    
    @Query("SELECT s FROM AssignmentSubmission s WHERE s.assignment = :assignment AND s.isGraded = :isGraded")
    List<AssignmentSubmission> findByAssignmentAndGraded(@Param("assignment") Assignment assignment, @Param("isGraded") Boolean isGraded);
}






