package zw.siyansundu.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import zw.siyansundu.entity.Student;
import zw.siyansundu.entity.StudentSubject;
import zw.siyansundu.entity.Subject;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentSubjectRepository extends JpaRepository<StudentSubject, Long> {
    List<StudentSubject> findByStudent(Student student);
    List<StudentSubject> findByStudentId(Long studentId);
    List<StudentSubject> findBySubject(Subject subject);
    List<StudentSubject> findBySubjectId(Long subjectId);
    Optional<StudentSubject> findByStudentAndSubject(Student student, Subject subject);
    List<StudentSubject> findByStudentIdAndIsActive(Long studentId, Boolean isActive);
}





