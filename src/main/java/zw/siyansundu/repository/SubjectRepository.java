package zw.siyansundu.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import zw.siyansundu.entity.Subject;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubjectRepository extends JpaRepository<Subject, Long> {
    Optional<Subject> findBySubjectName(String subjectName);
    Optional<Subject> findBySubjectCode(String subjectCode);
    Boolean existsBySubjectName(String subjectName);
    Boolean existsBySubjectCode(String subjectCode);
    List<Subject> findByIsActive(Boolean isActive);
    List<Subject> findByIsTypicallyCompulsory(Boolean isTypicallyCompulsory);
    
    @Query("SELECT s FROM Subject s WHERE s.subjectName LIKE %:name%")
    List<Subject> findByNameContaining(@Param("name") String name);
    
    @Query("SELECT s FROM Subject s WHERE s.isActive = true ORDER BY s.subjectName")
    List<Subject> findAllActiveSubjectsOrdered();
}




