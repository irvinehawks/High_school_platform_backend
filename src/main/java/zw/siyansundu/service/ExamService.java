package zw.siyansundu.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import zw.siyansundu.dto.ExamDto;
import zw.siyansundu.dto.ExamTimetableDto;
import zw.siyansundu.entity.*;
import zw.siyansundu.repository.ExamRepository;
import zw.siyansundu.repository.SchoolClassRepository;
import zw.siyansundu.repository.SubjectRepository;
import zw.siyansundu.repository.TeacherRepository;
import zw.siyansundu.repository.TeacherSubjectRepository;
import zw.siyansundu.repository.TeacherClassRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class ExamService {
    
    @Autowired
    private ExamRepository examRepository;
    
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

    public List<ExamDto> getAllExams() {
        return examRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<ExamDto> getExamsByClass(Long classId) {
        SchoolClass schoolClass = schoolClassRepository.findById(classId)
                .orElseThrow(() -> new RuntimeException("Class not found"));
        return examRepository.findBySchoolClass(schoolClass).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<ExamDto> getExamsBySubject(Long subjectId) {
        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new RuntimeException("Subject not found"));
        return examRepository.findBySubject(subject).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<ExamDto> getExamsByTeacher(Long teacherId) {
        // Get all subjects taught by the teacher through TeacherSubject, then get exams for those subjects
        List<TeacherSubject> teacherSubjects = teacherSubjectRepository.findByTeacherIdAndIsActive(teacherId, true);
        return teacherSubjects.stream()
                .map(TeacherSubject::getSubject)
                .distinct()
                .flatMap(subject -> examRepository.findBySubject(subject).stream())
                .map(this::convertToDto)
                .distinct()
                .collect(Collectors.toList());
    }

    public ExamDto getExamById(Long id) {
        Exam exam = examRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Exam not found"));
        return convertToDto(exam);
    }

    public ExamDto createExam(ExamDto examDto) {
        System.out.println("ExamService.createExam: Starting with DTO: " + examDto);
        
        // Validate required fields
        if (examDto == null) {
            throw new RuntimeException("Exam data is required");
        }
        if (examDto.getClassId() == null) {
            throw new RuntimeException("Class ID is required");
        }
        if (examDto.getSubjectId() == null) {
            throw new RuntimeException("Subject ID is required");
        }
        if (examDto.getExamName() == null || examDto.getExamName().trim().isEmpty()) {
            throw new RuntimeException("Exam name is required");
        }
        
        System.out.println("ExamService.createExam: Looking for class ID: " + examDto.getClassId());
        SchoolClass schoolClass = schoolClassRepository.findById(examDto.getClassId())
                .orElseThrow(() -> {
                    System.err.println("ExamService.createExam: Class not found with ID: " + examDto.getClassId());
                    return new RuntimeException("Class not found with ID: " + examDto.getClassId());
                });
        System.out.println("ExamService.createExam: Found class: " + schoolClass.getClassName());
        
        System.out.println("ExamService.createExam: Looking for subject ID: " + examDto.getSubjectId());
        Subject subject = subjectRepository.findById(examDto.getSubjectId())
                .orElseThrow(() -> {
                    System.err.println("ExamService.createExam: Subject not found with ID: " + examDto.getSubjectId());
                    long subjectCount = subjectRepository.count();
                    System.err.println("ExamService.createExam: Total subjects in database: " + subjectCount);
                    if (subjectCount == 0) {
                        return new RuntimeException("No subjects found in database. Please create a subject first.");
                    }
                    return new RuntimeException("Subject not found with ID: " + examDto.getSubjectId() + ". Please select a valid subject.");
                });
        System.out.println("ExamService.createExam: Found subject: " + subject.getSubjectName());
        
        // Get teacher - handle both teacherId and userId conversion
        Teacher teacher;
        if (examDto.getTeacherId() != null) {
            // First try as teacherId
            teacher = teacherRepository.findById(examDto.getTeacherId())
                    .orElse(null);
            // If teacherId doesn't exist, it might be a userId - try to find by userId
            if (teacher == null) {
                Long actualTeacherId = teacherService.getTeacherIdByUserId(examDto.getTeacherId());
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
            System.err.println("ExamService.createExam: Teacher " + teacher.getId() + 
                " is not assigned to class " + schoolClass.getClassName());
            throw new RuntimeException("You are not assigned to class " + schoolClass.getClassName() + 
                ". Please contact the administrator to assign you to this class.");
        }
        
        // Validate that teacher is assigned to teach this subject in this class
        System.out.println("ExamService.createExam: Checking teacher-subject assignment for teacherId: " + teacher.getId() + 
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
            System.out.println("ExamService.createExam: Found TeacherSubject with id: " + ts.getId() + 
                    ", isActive: " + ts.getIsActive() + " - attempting to reactivate");
            
            // Reactivate the assignment if it exists but is inactive
            if (ts.getIsActive() == null || !ts.getIsActive()) {
                ts.setIsActive(true);
                ts.setUpdatedAt(java.time.LocalDateTime.now());
                teacherSubjectRepository.save(ts);
                System.out.println("ExamService.createExam: TeacherSubject reactivated");
                isTeacherAssignedToSubject = true;
            }
        } else if (anyAssignment.isPresent()) {
            TeacherSubject ts = anyAssignment.get();
            System.out.println("ExamService.createExam: Found TeacherSubject with id: " + ts.getId() + 
                    ", isActive: " + ts.getIsActive());
        } else {
            System.out.println("ExamService.createExam: No TeacherSubject found for this combination");
        }
        
        System.out.println("ExamService.createExam: isTeacherAssignedToSubject = " + isTeacherAssignedToSubject);
        
        if (!isTeacherAssignedToSubject) {
            String errorMessage = "You are not assigned to teach " + subject.getSubjectName() + " in class " + schoolClass.getClassName() + 
                    ". Please contact the administrator to assign this subject.";
            System.err.println("ExamService.createExam: " + errorMessage);
            throw new RuntimeException(errorMessage);
        }

        System.out.println("ExamService.createExam: Validation passed. Creating exam...");
        Exam exam = new Exam();
        exam.setExamName(examDto.getExamName());
        exam.setDescription(examDto.getDescription());
        exam.setSubject(subject);
        exam.setSchoolClass(schoolClass);
        exam.setExamDate(examDto.getExamDate());
        exam.setStartTime(examDto.getStartTime());
        exam.setEndTime(examDto.getEndTime());
        exam.setMaxMarks(examDto.getMaxMarks());
        exam.setExamType(examDto.getExamType());

        try {
            Exam savedExam = examRepository.save(exam);
            System.out.println("ExamService.createExam: Exam saved successfully with ID: " + savedExam.getId());
            return convertToDto(savedExam);
        } catch (Exception e) {
            System.err.println("ExamService.createExam: Error saving exam: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to save exam: " + e.getMessage(), e);
        }
    }

    public ExamDto updateExam(Long id, ExamDto examDto) {
        Exam exam = examRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Exam not found"));

        exam.setExamName(examDto.getExamName());
        exam.setDescription(examDto.getDescription());
        exam.setExamDate(examDto.getExamDate());
        exam.setStartTime(examDto.getStartTime());
        exam.setEndTime(examDto.getEndTime());
        exam.setMaxMarks(examDto.getMaxMarks());
        exam.setExamType(examDto.getExamType());

        if (examDto.getSubjectId() != null && !examDto.getSubjectId().equals(exam.getSubject().getId())) {
            Subject subject = subjectRepository.findById(examDto.getSubjectId())
                    .orElseThrow(() -> new RuntimeException("Subject not found"));
            exam.setSubject(subject);
        }

        if (examDto.getClassId() != null && !examDto.getClassId().equals(exam.getSchoolClass().getId())) {
            SchoolClass schoolClass = schoolClassRepository.findById(examDto.getClassId())
                    .orElseThrow(() -> new RuntimeException("Class not found"));
            exam.setSchoolClass(schoolClass);
        }

        Exam updatedExam = examRepository.save(exam);
        return convertToDto(updatedExam);
    }

    public void deleteExam(Long id) {
        examRepository.deleteById(id);
    }

    public List<ExamTimetableDto> getExamTimetable() {
        List<Exam> exams = examRepository.findAll();
        
        Map<LocalDate, List<Exam>> examsByDate = exams.stream()
                .collect(Collectors.groupingBy(Exam::getExamDate));
        
        return examsByDate.entrySet().stream()
                .map(entry -> {
                    List<ExamTimetableDto.ExamDto> examDtos = entry.getValue().stream()
                            .map(this::convertToTimetableDto)
                            .collect(Collectors.toList());
                    return new ExamTimetableDto(entry.getKey(), examDtos);
                })
                .sorted((a, b) -> a.getExamDate().compareTo(b.getExamDate()))
                .collect(Collectors.toList());
    }

    public List<ExamTimetableDto> getExamTimetableByClass(Long classId) {
        SchoolClass schoolClass = schoolClassRepository.findById(classId)
                .orElseThrow(() -> new RuntimeException("Class not found"));
        
        List<Exam> exams = examRepository.findBySchoolClass(schoolClass);
        
        Map<LocalDate, List<Exam>> examsByDate = exams.stream()
                .collect(Collectors.groupingBy(Exam::getExamDate));
        
        return examsByDate.entrySet().stream()
                .map(entry -> {
                    List<ExamTimetableDto.ExamDto> examDtos = entry.getValue().stream()
                            .map(this::convertToTimetableDto)
                            .collect(Collectors.toList());
                    return new ExamTimetableDto(entry.getKey(), examDtos);
                })
                .sorted((a, b) -> a.getExamDate().compareTo(b.getExamDate()))
                .collect(Collectors.toList());
    }

    private ExamDto convertToDto(Exam exam) {
        Long teacherId = null;
        String teacherName = null;
        // Get teacher from exam's class teacher if available
        if (exam.getSchoolClass() != null && exam.getSchoolClass().getClassTeacher() != null) {
            Teacher teacher = exam.getSchoolClass().getClassTeacher();
            teacherId = teacher.getId();
            teacherName = teacher.getFirstName() + " " + teacher.getLastName();
        }
        
        return new ExamDto(
                exam.getId(),
                exam.getExamName(),
                exam.getDescription(),
                exam.getSubject().getId(),
                exam.getSubject().getSubjectName(),
                teacherId,
                teacherName,
                exam.getSchoolClass().getId(),
                exam.getSchoolClass().getClassName(),
                exam.getExamDate(),
                exam.getStartTime(),
                exam.getEndTime(),
                exam.getMaxMarks(),
                exam.getExamType(),
                exam.getCreatedAt(),
                exam.getUpdatedAt()
        );
    }

    private ExamTimetableDto.ExamDto convertToTimetableDto(Exam exam) {
        return new ExamTimetableDto.ExamDto(
                exam.getId(),
                exam.getExamName(),
                exam.getSubject().getSubjectName(),
                exam.getSchoolClass().getClassName(),
                exam.getStartTime(),
                exam.getEndTime(),
                exam.getExamType()
        );
    }
}
