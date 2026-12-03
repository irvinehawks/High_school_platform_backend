package zw.siyansundu.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import zw.siyansundu.dto.TimetableDto;
import zw.siyansundu.entity.*;
import zw.siyansundu.repository.SchoolClassRepository;
import zw.siyansundu.repository.SubjectRepository;
import zw.siyansundu.repository.TeacherRepository;
import zw.siyansundu.repository.TeacherSubjectRepository;
import zw.siyansundu.repository.TeacherClassRepository;
import zw.siyansundu.repository.TimetableRepository;
import zw.siyansundu.repository.StudentSubjectRepository;
import zw.siyansundu.repository.StudentRepository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.Set;

@Service
@Transactional
public class TimetableService {
    
    @Autowired
    private TimetableRepository timetableRepository;
    
    @Autowired
    private SchoolClassRepository schoolClassRepository;
    
    @Autowired
    private SubjectRepository subjectRepository;
    
    @Autowired
    private TeacherRepository teacherRepository;
    
    @Autowired
    private TeacherService teacherService;
    
    @Autowired
    private TeacherSubjectRepository teacherSubjectRepository;
    
    @Autowired
    private TeacherClassRepository teacherClassRepository;
    
    @Autowired
    private StudentSubjectRepository studentSubjectRepository;
    
    @Autowired
    private StudentRepository studentRepository;

    public List<TimetableDto> getTimetableByClass(Long classId) {
        SchoolClass schoolClass = schoolClassRepository.findById(classId)
                .orElseThrow(() -> new RuntimeException("Class not found"));
        return timetableRepository.findBySchoolClassOrderByDayAndTime(schoolClass).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<TimetableDto> getTimetableByClassAndDay(Long classId, DayOfWeek dayOfWeek) {
        SchoolClass schoolClass = schoolClassRepository.findById(classId)
                .orElseThrow(() -> new RuntimeException("Class not found"));
        return timetableRepository.findBySchoolClassAndDayOfWeek(schoolClass, dayOfWeek).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public TimetableDto createTimetable(TimetableDto timetableDto) {
        SchoolClass schoolClass = schoolClassRepository.findById(timetableDto.getClassId())
                .orElseThrow(() -> new RuntimeException("Class not found"));
        
        Subject subject = subjectRepository.findById(timetableDto.getSubjectId())
                .orElseThrow(() -> new RuntimeException("Subject not found"));
        
        // Get teacher - handle both teacherId and userId conversion
        Teacher teacher;
        if (timetableDto.getTeacherId() != null) {
            // First try as teacherId
            teacher = teacherRepository.findById(timetableDto.getTeacherId())
                    .orElse(null);
            // If teacherId doesn't exist, it might be a userId - try to find by userId
            if (teacher == null) {
                Long actualTeacherId = teacherService.getTeacherIdByUserId(timetableDto.getTeacherId());
                if (actualTeacherId != null) {
                    teacher = teacherRepository.findById(actualTeacherId)
                            .orElse(null);
                }
            }
        } else {
            teacher = null;
        }
        
        // If still no teacher, use the class's assigned teacher
        if (teacher == null && schoolClass.getClassTeacher() != null) {
            teacher = schoolClass.getClassTeacher();
        }
        
        if (teacher == null) {
            throw new RuntimeException("Teacher not found or not assigned to class");
        }

        // Validate that teacher is assigned to this class
        // Teacher can be assigned either as class teacher OR through TeacherClass relationship
        boolean isClassTeacher = schoolClass.getClassTeacher() != null && 
                                 schoolClass.getClassTeacher().getId().equals(teacher.getId());
        boolean isAssignedThroughTeacherClass = teacherClassRepository.existsByTeacherIdAndClassIdAndIsActive(
            teacher.getId(), schoolClass.getId());
        
        if (!isClassTeacher && !isAssignedThroughTeacherClass) {
            throw new RuntimeException("You are not assigned to class " + schoolClass.getClassName() + 
                ". Please contact the administrator to assign you to this class.");
        }
        
        // Validate that teacher is assigned to teach this subject in this class
        System.out.println("TimetableService.createTimetable: Checking teacher-subject assignment for teacherId: " + teacher.getId() + 
                ", subjectId: " + subject.getId() + ", classId: " + schoolClass.getId());
        
        // First, try to find any assignment (regardless of isActive status) for debugging
        Optional<TeacherSubject> anyAssignment = teacherSubjectRepository.findByTeacherAndSubjectAndSchoolClass(
                teacher, subject, schoolClass);
        
        boolean isTeacherAssignedToSubject = teacherSubjectRepository
                .findByTeacherIdAndSubjectIdAndSchoolClassIdAndIsActive(teacher.getId(), subject.getId(), schoolClass.getId(), true)
                .isPresent();
        
        // If not active, check if record exists but is inactive - try to reactivate it
        if (!isTeacherAssignedToSubject && anyAssignment.isPresent()) {
            TeacherSubject ts = anyAssignment.get();
            System.out.println("TimetableService.createTimetable: Found TeacherSubject with id: " + ts.getId() + 
                    ", isActive: " + ts.getIsActive() + " - attempting to reactivate");
            
            // Reactivate the assignment if it exists but is inactive
            if (ts.getIsActive() == null || !ts.getIsActive()) {
                ts.setIsActive(true);
                ts.setUpdatedAt(java.time.LocalDateTime.now());
                teacherSubjectRepository.save(ts);
                System.out.println("TimetableService.createTimetable: TeacherSubject reactivated");
                isTeacherAssignedToSubject = true;
            }
        } else if (anyAssignment.isPresent()) {
            TeacherSubject ts = anyAssignment.get();
            System.out.println("TimetableService.createTimetable: Found TeacherSubject with id: " + ts.getId() + 
                    ", isActive: " + ts.getIsActive());
        } else {
            System.out.println("TimetableService.createTimetable: No TeacherSubject found for this combination");
        }
        
        System.out.println("TimetableService.createTimetable: isTeacherAssignedToSubject = " + isTeacherAssignedToSubject);
        
        if (!isTeacherAssignedToSubject) {
            String errorMessage = "You are not assigned to teach " + subject.getSubjectName() + " in class " + schoolClass.getClassName() + 
                    ". Please contact the administrator to assign this subject.";
            System.err.println("TimetableService.createTimetable: " + errorMessage);
            throw new RuntimeException(errorMessage);
        }

        Timetable timetable = new Timetable();
        timetable.setSchoolClass(schoolClass);
        timetable.setSubject(subject);
        timetable.setTeacher(teacher);
        timetable.setDayOfWeek(timetableDto.getDayOfWeek());
        timetable.setStartTime(timetableDto.getStartTime());
        timetable.setEndTime(timetableDto.getEndTime());
        timetable.setRoom(timetableDto.getRoom());

        Timetable savedTimetable = timetableRepository.save(timetable);
        return convertToDto(savedTimetable);
    }

    public TimetableDto updateTimetable(Long id, TimetableDto timetableDto) {
        Timetable timetable = timetableRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Timetable not found"));

        if (timetableDto.getDayOfWeek() != null) {
            timetable.setDayOfWeek(timetableDto.getDayOfWeek());
        }
        if (timetableDto.getStartTime() != null) {
            timetable.setStartTime(timetableDto.getStartTime());
        }
        if (timetableDto.getEndTime() != null) {
            timetable.setEndTime(timetableDto.getEndTime());
        }
        if (timetableDto.getRoom() != null) {
            timetable.setRoom(timetableDto.getRoom());
        }

        Timetable updatedTimetable = timetableRepository.save(timetable);
        return convertToDto(updatedTimetable);
    }

    public void deleteTimetable(Long id) {
        timetableRepository.deleteById(id);
    }

    public List<TimetableDto> getTimetablesByTeacher(Long teacherId) {
        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));
        return timetableRepository.findByTeacher(teacher).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    /**
     * Get timetables for a student, filtered by their enrolled subjects.
     * This ensures students only see timetables for subjects they are enrolled in.
     * 
     * @param studentId The ID of the student
     * @return List of timetable DTOs for subjects the student is enrolled in
     */
    public List<TimetableDto> getTimetableForStudent(Long studentId) {
        try {
            System.out.println("TimetableService.getTimetableForStudent: Looking up student with studentId=" + studentId);
            if (studentId == null) {
                System.err.println("TimetableService.getTimetableForStudent: studentId is null");
                return List.of();
            }
            
            Student student = studentRepository.findById(studentId)
                    .orElseThrow(() -> new RuntimeException("Student not found with id: " + studentId));
            
            if (student.getSchoolClass() == null) {
                System.err.println("TimetableService.getTimetableForStudent: Student has no class assigned, studentId=" + studentId);
                return List.of();
            }
            
            System.out.println("TimetableService.getTimetableForStudent: Student found, classId=" + student.getSchoolClass().getId());
            
            // Get all subjects the student is enrolled in (active enrollments)
            List<StudentSubject> studentSubjects = studentSubjectRepository
                    .findByStudentIdAndIsActive(studentId, true);
            
            System.out.println("TimetableService.getTimetableForStudent: Found " + studentSubjects.size() + " enrolled subjects");
            
            if (studentSubjects.isEmpty()) {
                // If student has no enrolled subjects, return empty list
                System.err.println("TimetableService.getTimetableForStudent: Student has no enrolled subjects, studentId=" + studentId);
                return List.of();
            }
            
            // Extract subject IDs the student is enrolled in
            Set<Long> enrolledSubjectIds = studentSubjects.stream()
                    .map(ss -> ss.getSubject().getId())
                    .collect(Collectors.toSet());
            
            System.out.println("TimetableService.getTimetableForStudent: Enrolled subject IDs: " + enrolledSubjectIds);
            
            // Get all timetables for the student's class
            List<Timetable> classTimetables = timetableRepository
                    .findBySchoolClassOrderByDayAndTime(student.getSchoolClass());
            
            System.out.println("TimetableService.getTimetableForStudent: Found " + classTimetables.size() + " timetables for class");
            
            // Filter to only include timetables for subjects the student is enrolled in
            List<TimetableDto> result = classTimetables.stream()
                    .filter(t -> enrolledSubjectIds.contains(t.getSubject().getId()))
                    .map(this::convertToDto)
                    .collect(Collectors.toList());
            
            System.out.println("TimetableService.getTimetableForStudent: Returning " + result.size() + " filtered timetables");
            return result;
        } catch (Exception e) {
            System.err.println("TimetableService.getTimetableForStudent: Error occurred: " + e.getMessage());
            e.printStackTrace();
            return List.of();
        }
    }

    private TimetableDto convertToDto(Timetable timetable) {
        return new TimetableDto(
                timetable.getId(),
                timetable.getSchoolClass().getId(),
                timetable.getSchoolClass().getClassName(),
                timetable.getSubject().getId(),
                timetable.getSubject().getSubjectName(),
                timetable.getTeacher().getId(),
                timetable.getTeacher().getFirstName() + " " + timetable.getTeacher().getLastName(),
                timetable.getDayOfWeek(),
                timetable.getStartTime(),
                timetable.getEndTime(),
                timetable.getRoom(),
                timetable.getCreatedAt(),
                timetable.getUpdatedAt()
        );
    }
}






