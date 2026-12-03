package zw.siyansundu.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import zw.siyansundu.entity.SchoolClass;
import zw.siyansundu.entity.Teacher;

import java.util.List;
import java.util.Optional;

@Repository
public interface SchoolClassRepository extends JpaRepository<SchoolClass, Long> {
    Optional<SchoolClass> findByClassName(String className);
    Boolean existsByClassName(String className);
    List<SchoolClass> findByClassLevel(Integer classLevel);
    List<SchoolClass> findByIsActive(Boolean isActive);
    List<SchoolClass> findByClassLevelOrderByClassName(Integer classLevel);
    List<SchoolClass> findByClassTeacher(Teacher teacher);
    
    @Query("SELECT sc FROM SchoolClass sc WHERE sc.classTeacher IS NULL")
    List<SchoolClass> findClassesWithoutTeacher();
    
    @Query("SELECT sc FROM SchoolClass sc WHERE sc.classTeacher IS NOT NULL")
    List<SchoolClass> findClassesWithTeacher();
    
    @Query("SELECT sc FROM SchoolClass sc WHERE sc.classTeacher.id = :teacherId AND (sc.isActive IS NULL OR sc.isActive = true)")
    List<SchoolClass> findByClassTeacherId(@Param("teacherId") Long teacherId);
    
    // Alternative query to ensure the relationship is properly loaded
    @Query("SELECT DISTINCT sc FROM SchoolClass sc LEFT JOIN FETCH sc.classTeacher WHERE sc.classTeacher.id = :teacherId AND (sc.isActive IS NULL OR sc.isActive = true)")
    List<SchoolClass> findByClassTeacherIdWithFetch(@Param("teacherId") Long teacherId);
}





