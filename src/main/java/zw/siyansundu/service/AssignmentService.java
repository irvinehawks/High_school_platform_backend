package zw.siyansundu.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import zw.siyansundu.dto.AssignmentDto;
import zw.siyansundu.dto.AssignmentSubmissionDto;
import zw.siyansundu.entity.*;
import zw.siyansundu.repository.AssignmentRepository;
import zw.siyansundu.repository.AssignmentSubmissionRepository;
import zw.siyansundu.repository.SchoolClassRepository;
import zw.siyansundu.repository.StudentRepository;
import zw.siyansundu.repository.SubjectRepository;
import zw.siyansundu.repository.TeacherRepository;
import zw.siyansundu.repository.TeacherSubjectRepository;
import zw.siyansundu.repository.TeacherClassRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class AssignmentService {
    
    @Autowired
    private AssignmentRepository assignmentRepository;
    
    @Autowired
    private AssignmentSubmissionRepository submissionRepository;
    
    @Autowired
    private SchoolClassRepository schoolClassRepository;
    
    @Autowired
    private SubjectRepository subjectRepository;
    
    @Autowired
    private TeacherRepository teacherRepository;
    
    @Autowired
    private StudentRepository studentRepository;
    
    @Autowired
    private TeacherService teacherService;
    
    @Autowired
    private TeacherSubjectRepository teacherSubjectRepository;
    
    @Autowired
    private TeacherClassRepository teacherClassRepository;

    public List<AssignmentDto> getAllAssignments() {
        return assignmentRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<AssignmentDto> getAssignmentsByClass(Long classId) {
        SchoolClass schoolClass = schoolClassRepository.findById(classId)
                .orElseThrow(() -> new RuntimeException("Class not found"));
        return assignmentRepository.findBySchoolClass(schoolClass).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<AssignmentDto> getActiveAssignmentsByClass(Long classId) {
        SchoolClass schoolClass = schoolClassRepository.findById(classId)
                .orElseThrow(() -> new RuntimeException("Class not found"));
        return assignmentRepository.findActiveAssignmentsByClass(schoolClass, LocalDate.now()).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<AssignmentDto> getAssignmentsByTeacher(Long teacherId) {
        System.out.println("AssignmentService.getAssignmentsByTeacher: Looking for teacher with ID: " + teacherId);
        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> {
                    System.err.println("AssignmentService.getAssignmentsByTeacher: Teacher not found with ID: " + teacherId);
                    return new RuntimeException("Teacher not found");
                });
        System.out.println("AssignmentService.getAssignmentsByTeacher: Found teacher: " + teacher.getFirstName() + " " + teacher.getLastName());
        List<Assignment> assignments = assignmentRepository.findByTeacher(teacher);
        System.out.println("AssignmentService.getAssignmentsByTeacher: Found " + assignments.size() + " assignments in database");
        if (assignments.size() > 0) {
            System.out.println("AssignmentService.getAssignmentsByTeacher: Assignment IDs: " + 
                assignments.stream().map(a -> a.getId().toString()).collect(Collectors.joining(", ")));
        }
        return assignments.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public AssignmentDto createAssignment(AssignmentDto assignmentDto) {
        System.out.println("AssignmentService.createAssignment: Starting with DTO: " + assignmentDto);
        
        // Validate required fields
        if (assignmentDto == null) {
            throw new RuntimeException("Assignment data is required");
        }
        if (assignmentDto.getClassId() == null) {
            throw new RuntimeException("Class ID is required");
        }
        if (assignmentDto.getSubjectId() == null) {
            throw new RuntimeException("Subject ID is required");
        }
        if (assignmentDto.getTitle() == null || assignmentDto.getTitle().trim().isEmpty()) {
            throw new RuntimeException("Assignment title is required");
        }
        if (assignmentDto.getDueDate() == null) {
            throw new RuntimeException("Due date is required");
        }
        if (assignmentDto.getMaxMarks() == null || assignmentDto.getMaxMarks() <= 0) {
            throw new RuntimeException("Maximum marks must be greater than 0");
        }
        
        System.out.println("AssignmentService.createAssignment: Looking for class ID: " + assignmentDto.getClassId());
        SchoolClass schoolClass = schoolClassRepository.findById(assignmentDto.getClassId())
                .orElseThrow(() -> {
                    System.err.println("AssignmentService.createAssignment: Class not found with ID: " + assignmentDto.getClassId());
                    return new RuntimeException("Class not found with ID: " + assignmentDto.getClassId());
                });
        System.out.println("AssignmentService.createAssignment: Found class: " + schoolClass.getClassName());
        
        System.out.println("AssignmentService.createAssignment: Looking for subject ID: " + assignmentDto.getSubjectId());
        Subject subject = subjectRepository.findById(assignmentDto.getSubjectId())
                .orElseThrow(() -> {
                    System.err.println("AssignmentService.createAssignment: Subject not found with ID: " + assignmentDto.getSubjectId());
                    // Check if any subjects exist
                    long subjectCount = subjectRepository.count();
                    System.err.println("AssignmentService.createAssignment: Total subjects in database: " + subjectCount);
                    if (subjectCount == 0) {
                        return new RuntimeException("No subjects found in database. Please create a subject first.");
                    }
                    return new RuntimeException("Subject not found with ID: " + assignmentDto.getSubjectId() + ". Please select a valid subject.");
                });
        System.out.println("AssignmentService.createAssignment: Found subject: " + subject.getSubjectName());
        
        // Get teacher - handle both teacherId and userId conversion
        Teacher teacher;
        if (assignmentDto.getTeacherId() != null) {
            // First try as teacherId
            teacher = teacherRepository.findById(assignmentDto.getTeacherId())
                    .orElse(null);
            // If teacherId doesn't exist, it might be a userId - try to find by userId
            if (teacher == null) {
                Long actualTeacherId = teacherService.getTeacherIdByUserId(assignmentDto.getTeacherId());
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
            System.err.println("AssignmentService.createAssignment: Teacher " + teacher.getId() + 
                " is not assigned to class " + schoolClass.getClassName());
            throw new RuntimeException("You are not assigned to class " + schoolClass.getClassName() + 
                ". Please contact the administrator to assign you to this class.");
        }
        
        // Validate that teacher is assigned to teach this subject in this class
        System.out.println("AssignmentService.createAssignment: Checking teacher-subject assignment for teacherId: " + teacher.getId() + 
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
            System.out.println("AssignmentService.createAssignment: Found TeacherSubject with id: " + ts.getId() + 
                    ", isActive: " + ts.getIsActive() + " - attempting to reactivate");
            
            // Reactivate the assignment if it exists but is inactive
            if (ts.getIsActive() == null || !ts.getIsActive()) {
                ts.setIsActive(true);
                ts.setUpdatedAt(java.time.LocalDateTime.now());
                teacherSubjectRepository.save(ts);
                System.out.println("AssignmentService.createAssignment: TeacherSubject reactivated");
                isTeacherAssignedToSubject = true;
            }
        } else if (anyAssignment.isPresent()) {
            TeacherSubject ts = anyAssignment.get();
            System.out.println("AssignmentService.createAssignment: Found TeacherSubject with id: " + ts.getId() + 
                    ", isActive: " + ts.getIsActive());
        } else {
            System.out.println("AssignmentService.createAssignment: No TeacherSubject found for this combination");
        }
        
        System.out.println("AssignmentService.createAssignment: isTeacherAssignedToSubject = " + isTeacherAssignedToSubject);
        
        if (!isTeacherAssignedToSubject) {
            String errorMessage = "You are not assigned to teach " + subject.getSubjectName() + " in class " + schoolClass.getClassName() + 
                    ". Please contact the administrator to assign this subject.";
            System.err.println("AssignmentService.createAssignment: " + errorMessage);
            throw new RuntimeException(errorMessage);
        }

        System.out.println("AssignmentService.createAssignment: Validation passed. Creating assignment...");
        Assignment assignment = new Assignment();
        assignment.setTitle(assignmentDto.getTitle());
        assignment.setDescription(assignmentDto.getDescription());
        assignment.setSubject(subject);
        assignment.setTeacher(teacher);
        assignment.setSchoolClass(schoolClass);
        assignment.setDueDate(assignmentDto.getDueDate());
        assignment.setMaxMarks(assignmentDto.getMaxMarks());
        assignment.setFilePath(assignmentDto.getFilePath());

        try {
            Assignment savedAssignment = assignmentRepository.save(assignment);
            System.out.println("AssignmentService.createAssignment: Assignment saved successfully with ID: " + savedAssignment.getId());
            System.out.println("AssignmentService.createAssignment: Assignment saved with teacher ID: " + 
                (savedAssignment.getTeacher() != null ? savedAssignment.getTeacher().getId() : "NULL"));
            System.out.println("AssignmentService.createAssignment: Assignment saved with class ID: " + 
                (savedAssignment.getSchoolClass() != null ? savedAssignment.getSchoolClass().getId() : "NULL"));
            
            // Ensure all relationships are loaded before conversion
            Assignment loadedAssignment = assignmentRepository.findById(savedAssignment.getId())
                    .orElse(savedAssignment);
            
            return convertToDto(loadedAssignment);
        } catch (Exception e) {
            System.err.println("AssignmentService.createAssignment: Error saving assignment: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to save assignment: " + e.getMessage(), e);
        }
    }

    public AssignmentDto updateAssignment(Long id, AssignmentDto assignmentDto) {
        Assignment assignment = assignmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Assignment not found"));

        assignment.setTitle(assignmentDto.getTitle());
        assignment.setDescription(assignmentDto.getDescription());
        assignment.setDueDate(assignmentDto.getDueDate());
        assignment.setMaxMarks(assignmentDto.getMaxMarks());
        assignment.setFilePath(assignmentDto.getFilePath());

        if (assignmentDto.getSubjectId() != null && !assignmentDto.getSubjectId().equals(assignment.getSubject().getId())) {
            Subject subject = subjectRepository.findById(assignmentDto.getSubjectId())
                    .orElseThrow(() -> new RuntimeException("Subject not found"));
            assignment.setSubject(subject);
        }

        if (assignmentDto.getClassId() != null && !assignmentDto.getClassId().equals(assignment.getSchoolClass().getId())) {
            SchoolClass schoolClass = schoolClassRepository.findById(assignmentDto.getClassId())
                    .orElseThrow(() -> new RuntimeException("Class not found"));
            assignment.setSchoolClass(schoolClass);
        }

        Assignment updatedAssignment = assignmentRepository.save(assignment);
        return convertToDto(updatedAssignment);
    }

    public void deleteAssignment(Long id) {
        assignmentRepository.deleteById(id);
    }

    public AssignmentDto getAssignmentById(Long id) {
        Assignment assignment = assignmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Assignment not found"));
        return convertToDto(assignment);
    }

    public AssignmentSubmissionDto submitAssignment(Long assignmentId, Long studentId, 
                                               String submissionText, String filePath) {
        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new RuntimeException("Assignment not found"));
        
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        // Check if already submitted
        Optional<AssignmentSubmission> existingSubmission = 
                submissionRepository.findByAssignmentAndStudent(assignment, student);
        
        if (existingSubmission.isPresent()) {
            throw new RuntimeException("Assignment already submitted");
        }

        AssignmentSubmission submission = new AssignmentSubmission();
        submission.setAssignment(assignment);
        submission.setStudent(student);
        submission.setSubmissionText(submissionText);
        submission.setSubmissionFilePath(filePath);
        submission.setSubmittedAt(java.time.LocalDateTime.now());

        AssignmentSubmission savedSubmission = submissionRepository.save(submission);
        return convertSubmissionToDto(savedSubmission);
    }

    public List<AssignmentSubmissionDto> getSubmissionsByAssignment(Long assignmentId) {
        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new RuntimeException("Assignment not found"));
        return submissionRepository.findByAssignment(assignment).stream()
                .map(this::convertSubmissionToDto)
                .collect(Collectors.toList());
    }

    public List<AssignmentSubmissionDto> getSubmissionsByStudent(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        return submissionRepository.findByStudent(student).stream()
                .map(this::convertSubmissionToDto)
                .collect(Collectors.toList());
    }

    public AssignmentSubmissionDto gradeSubmission(Long submissionId, Double marks, String feedback) {
        AssignmentSubmission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new RuntimeException("Submission not found"));

        submission.setMarksObtained(marks);
        submission.setFeedback(feedback);
        submission.setIsGraded(true);

        AssignmentSubmission updatedSubmission = submissionRepository.save(submission);
        return convertSubmissionToDto(updatedSubmission);
    }

    private AssignmentDto convertToDto(Assignment assignment) {
        if (assignment == null) {
            throw new RuntimeException("Assignment cannot be null");
        }
        
        // Safely extract subject information
        Long subjectId = null;
        String subjectName = null;
        if (assignment.getSubject() != null) {
            subjectId = assignment.getSubject().getId();
            subjectName = assignment.getSubject().getSubjectName();
        }
        
        // Safely extract teacher information
        Long teacherId = null;
        String teacherName = null;
        if (assignment.getTeacher() != null) {
            teacherId = assignment.getTeacher().getId();
            teacherName = assignment.getTeacher().getFirstName() + " " + assignment.getTeacher().getLastName();
        }
        
        // Safely extract class information
        Long classId = null;
        String className = null;
        if (assignment.getSchoolClass() != null) {
            classId = assignment.getSchoolClass().getId();
            className = assignment.getSchoolClass().getClassName();
        }
        
        AssignmentDto dto = new AssignmentDto();
        dto.setId(assignment.getId());
        dto.setTitle(assignment.getTitle());
        dto.setDescription(assignment.getDescription());
        dto.setSubjectId(subjectId);
        dto.setSubjectName(subjectName);
        dto.setTeacherId(teacherId);
        dto.setTeacherName(teacherName);
        dto.setClassId(classId);
        dto.setClassName(className);
        dto.setDueDate(assignment.getDueDate());
        dto.setMaxMarks(assignment.getMaxMarks());
        dto.setFilePath(assignment.getFilePath());
        dto.setCreatedAt(assignment.getCreatedAt());
        dto.setUpdatedAt(assignment.getUpdatedAt());
        
        return dto;
    }

    private AssignmentSubmissionDto convertSubmissionToDto(AssignmentSubmission submission) {
        return new AssignmentSubmissionDto(
                submission.getId(),
                submission.getAssignment().getId(),
                submission.getAssignment().getTitle(),
                submission.getStudent().getId(),
                submission.getStudent().getFirstName() + " " + submission.getStudent().getLastName(),
                submission.getStudent().getStudentNumber(),
                submission.getSubmissionText(),
                submission.getSubmissionFilePath(),
                submission.getSubmittedAt(),
                submission.getMarksObtained(),
                submission.getFeedback(),
                submission.getIsGraded()
        );
    }
}




