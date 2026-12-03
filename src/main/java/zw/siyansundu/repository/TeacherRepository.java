package zw.siyansundu.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import zw.siyansundu.entity.Teacher;

import java.util.List;
import java.util.Optional;

@Repository
public interface TeacherRepository extends JpaRepository<Teacher, Long> {
    Optional<Teacher> findByEmployeeNumber(String employeeNumber);
    Boolean existsByEmployeeNumber(String employeeNumber);
    List<Teacher> findByIsActive(Boolean isActive);
    
    @Query("SELECT t FROM Teacher t WHERE t.firstName LIKE %:name% OR t.lastName LIKE %:name%")
    List<Teacher> findByNameContaining(@Param("name") String name);
    
    @Query("SELECT t FROM Teacher t WHERE t.id IN (SELECT sc.classTeacher.id FROM SchoolClass sc WHERE sc.classTeacher IS NOT NULL)")
    List<Teacher> findAssignedTeachers();
    
    @Query("SELECT t FROM Teacher t WHERE t.user.id = :userId")
    Optional<Teacher> findByUserId(@Param("userId") Long userId);
}





