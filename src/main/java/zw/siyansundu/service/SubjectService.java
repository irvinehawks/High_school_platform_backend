package zw.siyansundu.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import zw.siyansundu.dto.*;
import zw.siyansundu.entity.*;
import zw.siyansundu.repository.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class SubjectService {
    
    @Autowired
    private SubjectRepository subjectRepository;
    
    @Autowired
    private ClassSubjectRepository classSubjectRepository;
    
    @Autowired
    private StudentSubjectRepository studentSubjectRepository;
    
    @Autowired
    private TeacherSubjectRepository teacherSubjectRepository;
    
    @Autowired
    private SchoolClassRepository schoolClassRepository;
    
    @Autowired
    private StudentRepository studentRepository;
    
    @Autowired
    private TeacherRepository teacherRepository;

    // ZIMSEC Secondary School Subjects
    // Compulsory Subjects (7 core subjects)
    private static final String[][] ZIMSEC_COMPULSORY_SUBJECTS = {
        {"English Language", "ENG", "Core English language and literature", "true"},
        {"Tonga Language", "TON", "Tonga language and literature", "true"},
        {"Mathematics", "MAT", "Core mathematics", "true"},
        {"Science", "SCI", "Integrated science", "true"},
        {"Religious Studies", "REL", "Religious studies and moral education", "true"},
        {"History", "HIS", "History", "true"},
        {"Geography", "GEO", "Geography", "true"},
    };
    
    // Elective Subjects
    private static final String[][] ZIMSEC_ELECTIVE_SUBJECTS = {
        
        // Elective Subjects - Languages
        {"Ndebele", "NDE", "Ndebele language and literature", "false"},
        {"French", "FRE", "French language", "false"},
        {"German", "GER", "German language", "false"},
        {"Portuguese", "POR", "Portuguese language", "false"},
        
        // Elective Subjects - Sciences
        {"Physics", "PHY", "Physics", "false"},
        {"Chemistry", "CHE", "Chemistry", "false"},
        {"Biology", "BIO", "Biology", "false"},
        {"Computer Science", "COM", "Computer studies and information technology", "false"},
        {"Agriculture", "AGR", "Agriculture", "false"},
        
        // Elective Subjects - Humanities
        // Note: History, Geography, and Religious Studies are now compulsory subjects
        {"Literature in English", "LIT", "Literature in English", "false"},
        {"Shona Literature", "SHL", "Shona literature", "false"},
        {"Ndebele Literature", "NDL", "Ndebele literature", "false"},
        
        // Elective Subjects - Arts and Commercial
        {"Art", "ART", "Art and design", "false"},
        {"Music", "MUS", "Music", "false"},
        {"Physical Education", "PE", "Physical education and sport", "false"},
        {"Accounts", "ACC", "Accounts and bookkeeping", "false"},
        {"Commerce", "COM", "Commerce and business studies", "false"},
        {"Economics", "ECO", "Economics", "false"},
        {"Principles of Accounts", "POA", "Principles of accounts", "false"},
        
        // Additional Elective Subjects
        {"Food and Nutrition", "FAN", "Food and nutrition", "false"},
        {"Fashion and Fabrics", "FAF", "Fashion and fabrics", "false"},
        {"Technical Drawing", "TD", "Technical drawing", "false"},
        {"Woodwork", "WOOD", "Woodwork", "false"},
        {"Metalwork", "MET", "Metalwork", "false"},
        {"Building Studies", "BUI", "Building studies", "false"},
    };
    
    // Combined array for full initialization (compulsory + elective)
    private static final String[][] ZIMSEC_ALL_SUBJECTS;

    static {
        // Combine compulsory and elective subjects
        ZIMSEC_ALL_SUBJECTS = new String[ZIMSEC_COMPULSORY_SUBJECTS.length + ZIMSEC_ELECTIVE_SUBJECTS.length][];
        System.arraycopy(ZIMSEC_COMPULSORY_SUBJECTS, 0, ZIMSEC_ALL_SUBJECTS, 0, ZIMSEC_COMPULSORY_SUBJECTS.length);
        System.arraycopy(ZIMSEC_ELECTIVE_SUBJECTS, 0, ZIMSEC_ALL_SUBJECTS, ZIMSEC_COMPULSORY_SUBJECTS.length, ZIMSEC_ELECTIVE_SUBJECTS.length);
    }

    /**
     * Initialize only compulsory ZIMSEC subjects (auto-seeded on startup)
     */
    public void initializeCompulsorySubjects() {
        for (String[] subjectData : ZIMSEC_COMPULSORY_SUBJECTS) {
            String name = subjectData[0];
            String code = subjectData[1];
            String description = subjectData[2];
            Boolean isCompulsory = Boolean.parseBoolean(subjectData[3]);
            
            if (!subjectRepository.existsBySubjectName(name)) {
                Subject subject = new Subject();
                subject.setSubjectName(name);
                subject.setSubjectCode(code);
                subject.setDescription(description);
                subject.setIsTypicallyCompulsory(isCompulsory);
                subject.setIsActive(true);
                subjectRepository.save(subject);
            }
        }
    }

    /**
     * Initialize all ZIMSEC subjects (compulsory + elective) - called manually by admin
     * Also automatically assigns all subjects to all existing classes
     */
    public void initializeZimsecSubjects() {
        List<Subject> createdSubjects = new ArrayList<>();
        
        for (String[] subjectData : ZIMSEC_ALL_SUBJECTS) {
            String name = subjectData[0];
            String code = subjectData[1];
            String description = subjectData[2];
            Boolean isCompulsory = Boolean.parseBoolean(subjectData[3]);
            
            if (!subjectRepository.existsBySubjectName(name)) {
                Subject subject = new Subject();
                subject.setSubjectName(name);
                subject.setSubjectCode(code);
                subject.setDescription(description);
                subject.setIsTypicallyCompulsory(isCompulsory);
                subject.setIsActive(true);
                Subject savedSubject = subjectRepository.save(subject);
                createdSubjects.add(savedSubject);
            }
        }
        
        // Auto-assign all subjects (including newly created) to all classes
        assignAllSubjectsToAllClasses();
    }
    
    /**
     * Helper method to assign a single subject to all existing classes
     */
    private void assignSubjectToAllClasses(Long subjectId, Boolean isCompulsory) {
        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new RuntimeException("Subject not found"));
        
        List<SchoolClass> allClasses = schoolClassRepository.findAll();
        
        for (SchoolClass schoolClass : allClasses) {
            Optional<ClassSubject> existing = classSubjectRepository.findBySchoolClassAndSubject(schoolClass, subject);
            if (existing.isEmpty()) {
                ClassSubject classSubject = new ClassSubject();
                classSubject.setSchoolClass(schoolClass);
                classSubject.setSubject(subject);
                // Use subject's typically compulsory flag, or provided value
                classSubject.setIsCompulsory(isCompulsory != null ? isCompulsory : subject.getIsTypicallyCompulsory());
                classSubjectRepository.save(classSubject);
            }
        }
    }
    
    /**
     * Helper method to assign all existing subjects to all existing classes
     * Made public so it can be called from DataInitializationService and other services
     */
    public void assignAllSubjectsToAllClasses() {
        List<Subject> allSubjects = subjectRepository.findByIsActive(true);
        List<SchoolClass> allClasses = schoolClassRepository.findAll();
        
        for (Subject subject : allSubjects) {
            for (SchoolClass schoolClass : allClasses) {
                Optional<ClassSubject> existing = classSubjectRepository.findBySchoolClassAndSubject(schoolClass, subject);
                if (existing.isEmpty()) {
                    ClassSubject classSubject = new ClassSubject();
                    classSubject.setSchoolClass(schoolClass);
                    classSubject.setSubject(subject);
                    classSubject.setIsCompulsory(subject.getIsTypicallyCompulsory() != null && subject.getIsTypicallyCompulsory());
                    classSubjectRepository.save(classSubject);
                }
            }
        }
    }
    
    /**
     * Helper method to assign all existing subjects to a single class
     * Made public so it can be called from SchoolClassService when creating new classes
     */
    public void assignAllSubjectsToClass(Long classId) {
        SchoolClass schoolClass = schoolClassRepository.findById(classId)
                .orElseThrow(() -> new RuntimeException("Class not found"));
        
        List<Subject> allSubjects = subjectRepository.findByIsActive(true);
        
        for (Subject subject : allSubjects) {
            Optional<ClassSubject> existing = classSubjectRepository.findBySchoolClassAndSubject(schoolClass, subject);
            if (existing.isEmpty()) {
                ClassSubject classSubject = new ClassSubject();
                classSubject.setSchoolClass(schoolClass);
                classSubject.setSubject(subject);
                classSubject.setIsCompulsory(subject.getIsTypicallyCompulsory() != null && subject.getIsTypicallyCompulsory());
                classSubjectRepository.save(classSubject);
            }
        }
    }

    // Subject CRUD Operations
    public List<SubjectDto> getAllSubjects() {
        return subjectRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<SubjectDto> getActiveSubjects() {
        return subjectRepository.findByIsActive(true).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<SubjectDto> getAllActiveSubjectsOrdered() {
        return subjectRepository.findAllActiveSubjectsOrdered().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public SubjectDto getSubjectById(Long id) {
        Subject subject = subjectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Subject not found"));
        return convertToDto(subject);
    }

    public SubjectDto createSubject(SubjectDto subjectDto) {
        if (subjectRepository.existsBySubjectName(subjectDto.getSubjectName())) {
            throw new RuntimeException("Subject name already exists");
        }
        if (subjectDto.getSubjectCode() != null && !subjectDto.getSubjectCode().trim().isEmpty() 
                && subjectRepository.existsBySubjectCode(subjectDto.getSubjectCode())) {
            throw new RuntimeException("Subject code already exists");
        }

        Subject subject = new Subject();
        subject.setSubjectName(subjectDto.getSubjectName());
        subject.setSubjectCode(subjectDto.getSubjectCode());
        subject.setDescription(subjectDto.getDescription());
        subject.setIsTypicallyCompulsory(subjectDto.getIsTypicallyCompulsory() != null ? 
                subjectDto.getIsTypicallyCompulsory() : false);
        subject.setIsActive(subjectDto.getIsActive() != null ? subjectDto.getIsActive() : true);

        Subject savedSubject = subjectRepository.save(subject);
        
        // Automatically assign the new subject to all existing classes
        assignSubjectToAllClasses(savedSubject.getId(), savedSubject.getIsTypicallyCompulsory());
        
        return convertToDto(savedSubject);
    }

    public SubjectDto updateSubject(Long id, SubjectDto subjectDto) {
        Subject subject = subjectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Subject not found"));

        // Check if name is being changed and already exists
        if (!subject.getSubjectName().equals(subjectDto.getSubjectName()) 
                && subjectRepository.existsBySubjectName(subjectDto.getSubjectName())) {
            throw new RuntimeException("Subject name already exists");
        }
        
        // Check if code is being changed and already exists
        if (subjectDto.getSubjectCode() != null && !subjectDto.getSubjectCode().trim().isEmpty()
                && !subjectDto.getSubjectCode().equals(subject.getSubjectCode())
                && subjectRepository.existsBySubjectCode(subjectDto.getSubjectCode())) {
            throw new RuntimeException("Subject code already exists");
        }

        subject.setSubjectName(subjectDto.getSubjectName());
        subject.setSubjectCode(subjectDto.getSubjectCode());
        subject.setDescription(subjectDto.getDescription());
        if (subjectDto.getIsTypicallyCompulsory() != null) {
            subject.setIsTypicallyCompulsory(subjectDto.getIsTypicallyCompulsory());
        }
        if (subjectDto.getIsActive() != null) {
            subject.setIsActive(subjectDto.getIsActive());
        }
        subject.setUpdatedAt(LocalDateTime.now());

        Subject updatedSubject = subjectRepository.save(subject);
        return convertToDto(updatedSubject);
    }

    public void deleteSubject(Long id) {
        Subject subject = subjectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Subject not found"));
        
        // Soft delete - deactivate instead of hard delete
        subject.setIsActive(false);
        subjectRepository.save(subject);
    }

    public List<SubjectDto> searchSubjects(String name) {
        return subjectRepository.findByNameContaining(name).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    // Class-Subject Operations
    public List<ClassSubjectDto> getClassSubjects(Long classId) {
        List<ClassSubject> classSubjects = classSubjectRepository.findBySchoolClassId(classId);
        return classSubjects.stream()
                .map(this::convertToClassSubjectDto)
                .collect(Collectors.toList());
    }

    public List<SubjectDto> getCompulsorySubjectsForClass(Long classId) {
        List<ClassSubject> classSubjects = classSubjectRepository.findBySchoolClassIdAndIsCompulsory(classId, true);
        return classSubjects.stream()
                .map(cs -> convertToDto(cs.getSubject()))
                .collect(Collectors.toList());
    }

    public List<SubjectDto> getElectiveSubjectsForClass(Long classId) {
        List<ClassSubject> classSubjects = classSubjectRepository.findBySchoolClassIdAndIsCompulsory(classId, false);
        return classSubjects.stream()
                .map(cs -> convertToDto(cs.getSubject()))
                .collect(Collectors.toList());
    }

    public ClassSubjectDto assignSubjectToClass(Long classId, Long subjectId, Boolean isCompulsory) {
        SchoolClass schoolClass = schoolClassRepository.findById(classId)
                .orElseThrow(() -> new RuntimeException("Class not found"));
        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new RuntimeException("Subject not found"));

        Optional<ClassSubject> existing = classSubjectRepository.findBySchoolClassAndSubject(schoolClass, subject);
        if (existing.isPresent()) {
            ClassSubject classSubject = existing.get();
            classSubject.setIsCompulsory(isCompulsory != null ? isCompulsory : true);
            classSubject.setUpdatedAt(LocalDateTime.now());
            return convertToClassSubjectDto(classSubjectRepository.save(classSubject));
        }

        ClassSubject classSubject = new ClassSubject();
        classSubject.setSchoolClass(schoolClass);
        classSubject.setSubject(subject);
        classSubject.setIsCompulsory(isCompulsory != null ? isCompulsory : true);
        
        ClassSubject saved = classSubjectRepository.save(classSubject);
        return convertToClassSubjectDto(saved);
    }

    public void removeSubjectFromClass(Long classId, Long subjectId) {
        SchoolClass schoolClass = schoolClassRepository.findById(classId)
                .orElseThrow(() -> new RuntimeException("Class not found"));
        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new RuntimeException("Subject not found"));

        ClassSubject classSubject = classSubjectRepository.findBySchoolClassAndSubject(schoolClass, subject)
                .orElseThrow(() -> new RuntimeException("Subject not assigned to class"));
        
        classSubjectRepository.delete(classSubject);
    }

    // Student-Subject Operations
    public List<StudentSubjectDto> getStudentSubjects(Long studentId) {
        List<StudentSubject> studentSubjects = studentSubjectRepository.findByStudentId(studentId);
        return studentSubjects.stream()
                .map(this::convertToStudentSubjectDto)
                .collect(Collectors.toList());
    }

    public void enrollStudentInSubjects(Long studentId, List<Long> subjectIds) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        for (Long subjectId : subjectIds) {
            Subject subject = subjectRepository.findById(subjectId)
                    .orElseThrow(() -> new RuntimeException("Subject not found: " + subjectId));

            Optional<StudentSubject> existing = studentSubjectRepository.findByStudentAndSubject(student, subject);
            if (existing.isEmpty()) {
                StudentSubject studentSubject = new StudentSubject();
                studentSubject.setStudent(student);
                studentSubject.setSubject(subject);
                studentSubject.setIsActive(true);
                studentSubjectRepository.save(studentSubject);
            } else {
                // Reactivate if previously deactivated
                StudentSubject existingSS = existing.get();
                if (!existingSS.getIsActive()) {
                    existingSS.setIsActive(true);
                    existingSS.setEnrollmentDate(LocalDateTime.now());
                    studentSubjectRepository.save(existingSS);
                }
            }
        }
    }

    public void removeStudentFromSubject(Long studentId, Long subjectId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new RuntimeException("Subject not found"));

        StudentSubject studentSubject = studentSubjectRepository.findByStudentAndSubject(student, subject)
                .orElseThrow(() -> new RuntimeException("Student not enrolled in subject"));
        
        // Soft delete - deactivate
        studentSubject.setIsActive(false);
        studentSubjectRepository.save(studentSubject);
    }

    // Teacher-Subject Operations
    public List<TeacherSubjectDto> getTeacherSubjects(Long teacherId) {
        List<TeacherSubject> teacherSubjects = teacherSubjectRepository.findByTeacherId(teacherId);
        return teacherSubjects.stream()
                .map(this::convertToTeacherSubjectDto)
                .collect(Collectors.toList());
    }

    public List<SubjectDto> getSubjectsForTeacherAndClass(Long teacherId, Long classId) {
        List<TeacherSubject> teacherSubjects = teacherSubjectRepository.findByTeacherIdAndSchoolClassIdAndIsActive(teacherId, classId, true);
        return teacherSubjects.stream()
                .map(ts -> convertToDto(ts.getSubject()))
                .collect(Collectors.toList());
    }

    public List<TeacherSubjectDto> getTeacherSubjectsByClass(Long classId) {
        List<TeacherSubject> teacherSubjects = teacherSubjectRepository.findBySchoolClassId(classId);
        return teacherSubjects.stream()
                .filter(ts -> ts.getIsActive() != null && ts.getIsActive())
                .map(this::convertToTeacherSubjectDto)
                .collect(Collectors.toList());
    }

    public TeacherSubjectDto assignSubjectToTeacher(Long teacherId, Long subjectId, Long classId) {
        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));
        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new RuntimeException("Subject not found"));
        SchoolClass schoolClass = schoolClassRepository.findById(classId)
                .orElseThrow(() -> new RuntimeException("Class not found"));

        Optional<TeacherSubject> existing = teacherSubjectRepository.findByTeacherAndSubjectAndSchoolClass(teacher, subject, schoolClass);
        if (existing.isPresent()) {
            TeacherSubject teacherSubject = existing.get();
            // Handle NULL values - treat NULL as inactive
            if (teacherSubject.getIsActive() == null || !teacherSubject.getIsActive()) {
                teacherSubject.setIsActive(true);
                teacherSubject.setUpdatedAt(LocalDateTime.now());
                return convertToTeacherSubjectDto(teacherSubjectRepository.save(teacherSubject));
            }
            return convertToTeacherSubjectDto(teacherSubject);
        }

        TeacherSubject teacherSubject = new TeacherSubject();
        teacherSubject.setTeacher(teacher);
        teacherSubject.setSubject(subject);
        teacherSubject.setSchoolClass(schoolClass);
        teacherSubject.setIsActive(true);
        
        TeacherSubject saved = teacherSubjectRepository.save(teacherSubject);
        return convertToTeacherSubjectDto(saved);
    }

    public void removeSubjectFromTeacher(Long teacherId, Long subjectId, Long classId) {
        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));
        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new RuntimeException("Subject not found"));
        SchoolClass schoolClass = schoolClassRepository.findById(classId)
                .orElseThrow(() -> new RuntimeException("Class not found"));

        TeacherSubject teacherSubject = teacherSubjectRepository.findByTeacherAndSubjectAndSchoolClass(teacher, subject, schoolClass)
                .orElseThrow(() -> new RuntimeException("Subject not assigned to teacher for this class"));
        
        // Soft delete - deactivate
        teacherSubject.setIsActive(false);
        teacherSubjectRepository.save(teacherSubject);
    }

    // Helper conversion methods
    private SubjectDto convertToDto(Subject subject) {
        SubjectDto dto = new SubjectDto();
        dto.setId(subject.getId());
        dto.setSubjectName(subject.getSubjectName());
        dto.setSubjectCode(subject.getSubjectCode());
        dto.setDescription(subject.getDescription());
        dto.setIsTypicallyCompulsory(subject.getIsTypicallyCompulsory());
        dto.setIsActive(subject.getIsActive());
        dto.setCreatedAt(subject.getCreatedAt());
        dto.setUpdatedAt(subject.getUpdatedAt());
        return dto;
    }

    private ClassSubjectDto convertToClassSubjectDto(ClassSubject classSubject) {
        ClassSubjectDto dto = new ClassSubjectDto();
        dto.setId(classSubject.getId());
        dto.setClassId(classSubject.getSchoolClass().getId());
        dto.setClassName(classSubject.getSchoolClass().getClassName());
        dto.setSubjectId(classSubject.getSubject().getId());
        dto.setSubjectName(classSubject.getSubject().getSubjectName());
        dto.setIsCompulsory(classSubject.getIsCompulsory());
        return dto;
    }

    private StudentSubjectDto convertToStudentSubjectDto(StudentSubject studentSubject) {
        StudentSubjectDto dto = new StudentSubjectDto();
        dto.setId(studentSubject.getId());
        dto.setStudentId(studentSubject.getStudent().getId());
        dto.setStudentName(studentSubject.getStudent().getFirstName() + " " + studentSubject.getStudent().getLastName());
        dto.setStudentNumber(studentSubject.getStudent().getStudentNumber());
        dto.setSubjectId(studentSubject.getSubject().getId());
        dto.setSubjectName(studentSubject.getSubject().getSubjectName());
        dto.setSubjectCode(studentSubject.getSubject().getSubjectCode());
        dto.setIsActive(studentSubject.getIsActive());
        dto.setEnrollmentDate(studentSubject.getEnrollmentDate());
        return dto;
    }

    private TeacherSubjectDto convertToTeacherSubjectDto(TeacherSubject teacherSubject) {
        TeacherSubjectDto dto = new TeacherSubjectDto();
        dto.setId(teacherSubject.getId());
        dto.setTeacherId(teacherSubject.getTeacher().getId());
        dto.setTeacherName(teacherSubject.getTeacher().getFirstName() + " " + teacherSubject.getTeacher().getLastName());
        dto.setSubjectId(teacherSubject.getSubject().getId());
        dto.setSubjectName(teacherSubject.getSubject().getSubjectName());
        dto.setClassId(teacherSubject.getSchoolClass().getId());
        dto.setClassName(teacherSubject.getSchoolClass().getClassName());
        dto.setIsActive(teacherSubject.getIsActive());
        dto.setAssignmentDate(teacherSubject.getAssignmentDate());
        return dto;
    }
}

