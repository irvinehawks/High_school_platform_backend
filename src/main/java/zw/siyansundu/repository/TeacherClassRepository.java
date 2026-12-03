package zw.siyansundu.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import zw.siyansundu.entity.TeacherClass;

import java.util.List;
import java.util.Optional;

@Repository
public interface TeacherClassRepository extends JpaRepository<TeacherClass, Long> {
    
    // Find all active teacher-class assignments for a teacher
    @Query("SELECT tc FROM TeacherClass tc WHERE tc.teacher.id = :teacherId AND (tc.isActive IS NULL OR tc.isActive = true)")
    List<TeacherClass> findByTeacherIdAndIsActive(@Param("teacherId") Long teacherId);
    
    // Find all active teacher-class assignments for a class
    @Query("SELECT tc FROM TeacherClass tc WHERE tc.schoolClass.id = :classId AND (tc.isActive IS NULL OR tc.isActive = true)")
    List<TeacherClass> findByClassIdAndIsActive(@Param("classId") Long classId);
    
    // Find specific teacher-class assignment
    Optional<TeacherClass> findByTeacherIdAndSchoolClassId(Long teacherId, Long classId);
    
    // Check if teacher is assigned to class (active)
    @Query("SELECT CASE WHEN COUNT(tc) > 0 THEN true ELSE false END FROM TeacherClass tc WHERE tc.teacher.id = :teacherId AND tc.schoolClass.id = :classId AND (tc.isActive IS NULL OR tc.isActive = true)")
    boolean existsByTeacherIdAndClassIdAndIsActive(@Param("teacherId") Long teacherId, @Param("classId") Long classId);
}


