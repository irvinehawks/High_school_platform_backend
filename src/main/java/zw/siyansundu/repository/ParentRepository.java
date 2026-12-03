package zw.siyansundu.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import zw.siyansundu.entity.Parent;

import java.util.List;
import java.util.Optional;

@Repository
public interface ParentRepository extends JpaRepository<Parent, Long> {
    List<Parent> findByIsActive(Boolean isActive);
    
    @Query("SELECT p FROM Parent p WHERE p.firstName LIKE %:name% OR p.lastName LIKE %:name%")
    List<Parent> findByNameContaining(@Param("name") String name);
    
    @Query("SELECT p FROM Parent p WHERE p.user.id = :userId")
    Optional<Parent> findByUserId(@Param("userId") Long userId);
}


