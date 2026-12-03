package zw.siyansundu.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import zw.siyansundu.entity.DayOfWeek;
import zw.siyansundu.entity.SchoolClass;
import zw.siyansundu.entity.Teacher;
import zw.siyansundu.entity.Timetable;

import java.util.List;

@Repository
public interface TimetableRepository extends JpaRepository<Timetable, Long> {
    List<Timetable> findBySchoolClass(SchoolClass schoolClass);
    List<Timetable> findBySchoolClassAndDayOfWeek(SchoolClass schoolClass, DayOfWeek dayOfWeek);
    List<Timetable> findByTeacher(Teacher teacher);
    
    @Query("SELECT t FROM Timetable t WHERE t.schoolClass = :schoolClass ORDER BY t.dayOfWeek, t.startTime")
    List<Timetable> findBySchoolClassOrderByDayAndTime(@Param("schoolClass") SchoolClass schoolClass);
}






