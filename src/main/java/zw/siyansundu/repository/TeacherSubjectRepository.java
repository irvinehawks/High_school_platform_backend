package zw.siyansundu.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import zw.siyansundu.entity.SchoolClass;
import zw.siyansundu.entity.Subject;
import zw.siyansundu.entity.Teacher;
import zw.siyansundu.entity.TeacherSubject;

import java.util.List;
import java.util.Optional;

@Repository
public interface TeacherSubjectRepository extends JpaRepository<TeacherSubject, Long> {
    List<TeacherSubject> findByTeacher(Teacher teacher);
    List<TeacherSubject> findByTeacherId(Long teacherId);
    List<TeacherSubject> findBySubject(Subject subject);
    List<TeacherSubject> findBySubjectId(Long subjectId);
    List<TeacherSubject> findBySchoolClass(SchoolClass schoolClass);
    List<TeacherSubject> findBySchoolClassId(Long classId);
    List<TeacherSubject> findByTeacherAndSchoolClass(Teacher teacher, SchoolClass schoolClass);
    List<TeacherSubject> findByTeacherIdAndSchoolClassId(Long teacherId, Long classId);
    List<TeacherSubject> findByTeacherIdAndSubjectId(Long teacherId, Long subjectId);
    Optional<TeacherSubject> findByTeacherAndSubjectAndSchoolClass(Teacher teacher, Subject subject, SchoolClass schoolClass);
    List<TeacherSubject> findByTeacherIdAndIsActive(Long teacherId, Boolean isActive);
    
    @Query("SELECT ts FROM TeacherSubject ts WHERE ts.teacher.id = :teacherId AND ts.schoolClass.id = :classId AND (ts.isActive IS NULL OR ts.isActive = :isActive)")
    List<TeacherSubject> findByTeacherIdAndSchoolClassIdAndIsActive(
            @Param("teacherId") Long teacherId, 
            @Param("classId") Long classId, 
            @Param("isActive") Boolean isActive
    );
    
    @Query("SELECT ts FROM TeacherSubject ts WHERE ts.teacher.id = :teacherId AND ts.subject.id = :subjectId AND ts.schoolClass.id = :classId AND (ts.isActive IS NULL OR ts.isActive = :isActive)")
    Optional<TeacherSubject> findByTeacherIdAndSubjectIdAndSchoolClassIdAndIsActive(
            @Param("teacherId") Long teacherId, 
            @Param("subjectId") Long subjectId, 
            @Param("classId") Long classId, 
            @Param("isActive") Boolean isActive
    );
}

