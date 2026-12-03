package zw.siyansundu.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import zw.siyansundu.entity.Assignment;
import zw.siyansundu.entity.SchoolClass;
import zw.siyansundu.entity.Subject;
import zw.siyansundu.entity.Teacher;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
    List<Assignment> findBySchoolClass(SchoolClass schoolClass);
    List<Assignment> findBySubject(Subject subject);
    List<Assignment> findByTeacher(Teacher teacher);
    
    @Query("SELECT a FROM Assignment a WHERE a.schoolClass = :schoolClass AND a.dueDate >= :currentDate ORDER BY a.dueDate ASC")
    List<Assignment> findActiveAssignmentsByClass(@Param("schoolClass") SchoolClass schoolClass, @Param("currentDate") LocalDate currentDate);
    
    @Query("SELECT a FROM Assignment a WHERE a.schoolClass = :schoolClass AND a.dueDate < :currentDate ORDER BY a.dueDate DESC")
    List<Assignment> findPastAssignmentsByClass(@Param("schoolClass") SchoolClass schoolClass, @Param("currentDate") LocalDate currentDate);
}






