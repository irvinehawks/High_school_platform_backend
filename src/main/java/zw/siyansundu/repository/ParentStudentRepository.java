package zw.siyansundu.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import zw.siyansundu.entity.ParentStudent;
import zw.siyansundu.entity.Parent;
import zw.siyansundu.entity.Student;

import java.util.List;
import java.util.Optional;

@Repository
public interface ParentStudentRepository extends JpaRepository<ParentStudent, Long> {
    List<ParentStudent> findByParent(Parent parent);
    List<ParentStudent> findByStudent(Student student);
    
    @Query("SELECT ps FROM ParentStudent ps WHERE ps.parent.id = :parentId")
    List<ParentStudent> findByParentId(@Param("parentId") Long parentId);
    
    @Query("SELECT ps FROM ParentStudent ps WHERE ps.student.id = :studentId")
    List<ParentStudent> findByStudentId(@Param("studentId") Long studentId);
    
    @Query("SELECT ps FROM ParentStudent ps WHERE ps.parent.id = :parentId AND ps.student.id = :studentId")
    Optional<ParentStudent> findByParentIdAndStudentId(@Param("parentId") Long parentId, @Param("studentId") Long studentId);
}


