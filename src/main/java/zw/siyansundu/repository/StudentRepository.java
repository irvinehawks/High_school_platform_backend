package zw.siyansundu.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import zw.siyansundu.entity.SchoolClass;
import zw.siyansundu.entity.Student;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByStudentNumber(String studentNumber);
    Boolean existsByStudentNumber(String studentNumber);
    List<Student> findBySchoolClass(SchoolClass schoolClass);
    List<Student> findByIsActive(Boolean isActive);
    
    @Query("SELECT s FROM Student s WHERE s.schoolClass.classLevel = :classLevel")
    List<Student> findByClassLevel(@Param("classLevel") Integer classLevel);
    
    @Query("SELECT s FROM Student s WHERE s.firstName LIKE %:name% OR s.lastName LIKE %:name%")
    List<Student> findByNameContaining(@Param("name") String name);
    
    @Query("SELECT s FROM Student s WHERE s.user.id = :userId")
    Optional<Student> findByUserId(@Param("userId") Long userId);
    
    @Query("SELECT s FROM Student s WHERE s.schoolClass.id IN :classIds AND s.isActive = true")
    List<Student> findByClassIdsAndActive(@Param("classIds") List<Long> classIds);
    
    @Query("SELECT s FROM Student s LEFT JOIN FETCH s.schoolClass WHERE s.schoolClass.id IN :classIds AND s.isActive = true")
    List<Student> findByClassIdsAndActiveWithFetch(@Param("classIds") List<Long> classIds);
    
    @Query("SELECT s FROM Student s WHERE s.studentPin = :pin")
    Optional<Student> findByStudentPin(@Param("pin") String pin);
    
    long countBySchoolClass(SchoolClass schoolClass);
}





