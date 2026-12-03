package zw.siyansundu.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import zw.siyansundu.entity.ClassSubject;
import zw.siyansundu.entity.SchoolClass;
import zw.siyansundu.entity.Subject;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClassSubjectRepository extends JpaRepository<ClassSubject, Long> {
    List<ClassSubject> findBySchoolClass(SchoolClass schoolClass);
    List<ClassSubject> findBySchoolClassId(Long classId);
    List<ClassSubject> findBySubject(Subject subject);
    List<ClassSubject> findBySubjectId(Long subjectId);
    Optional<ClassSubject> findBySchoolClassAndSubject(SchoolClass schoolClass, Subject subject);
    List<ClassSubject> findBySchoolClassAndIsCompulsory(SchoolClass schoolClass, Boolean isCompulsory);
    List<ClassSubject> findBySchoolClassIdAndIsCompulsory(Long classId, Boolean isCompulsory);
}





