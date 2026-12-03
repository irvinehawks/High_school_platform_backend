package zw.siyansundu.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import zw.siyansundu.dto.AssignmentDto;
import zw.siyansundu.dto.AssignmentSubmissionDto;
import zw.siyansundu.dto.ExamDto;
import zw.siyansundu.dto.TeacherDto;
import zw.siyansundu.dto.TimetableDto;
import zw.siyansundu.service.AssignmentService;
import zw.siyansundu.service.ExamService;
import zw.siyansundu.service.SchoolClassService;
import zw.siyansundu.service.StudentService;
import zw.siyansundu.service.SubjectService;
import zw.siyansundu.service.TeacherService;
import zw.siyansundu.service.TimetableService;
import zw.siyansundu.service.ResultService;
import zw.siyansundu.repository.SubjectRepository;
import zw.siyansundu.repository.ClassSubjectRepository;
import zw.siyansundu.entity.Result;

import jakarta.validation.Valid;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/teacher")
@PreAuthorize("hasRole('TEACHER')")
public class TeacherController {
    
    @Autowired
    private AssignmentService assignmentService;
    
    @Autowired
    private ExamService examService;
    
    @Autowired
    private TeacherService teacherService;
    
    @Autowired
    private TimetableService timetableService;
    
    @Autowired
    private SchoolClassService schoolClassService;
    
    @Autowired
    private StudentService studentService;
    
    @Autowired
    private SubjectRepository subjectRepository;
    
    @Autowired
    private ClassSubjectRepository classSubjectRepository;
    
    @Autowired
    private SubjectService subjectService;
    
    @Autowired
    private ResultService resultService;
    
    private static final String UPLOAD_DIR = "uploads/assignments/";

    // Profile Management
    @GetMapping("/profile/{id}")
    public ResponseEntity<TeacherDto> getTeacherProfile(@PathVariable Long id) {
        TeacherDto teacher = teacherService.getTeacherById(id);
        return ResponseEntity.ok(teacher);
    }

    // Assignment Management
    @GetMapping("/assignments")
    public ResponseEntity<List<AssignmentDto>> getMyAssignments(@RequestParam(required = false) Long teacherId, @RequestParam(required = false) Long userId) {
        System.out.println("getMyAssignments: Received request with teacherId=" + teacherId + ", userId=" + userId);
        Long actualTeacherId = getActualTeacherId(teacherId, userId);
        if (actualTeacherId == null) {
            System.err.println("getMyAssignments: actualTeacherId is null, returning bad request");
            return ResponseEntity.badRequest().build();
        }
        System.out.println("getMyAssignments: Resolved actualTeacherId=" + actualTeacherId);
        List<AssignmentDto> assignments = assignmentService.getAssignmentsByTeacher(actualTeacherId);
        System.out.println("getMyAssignments: Found " + (assignments != null ? assignments.size() : 0) + " assignments for teacher ID " + actualTeacherId);
        return ResponseEntity.ok(assignments);
    }

    @PostMapping("/assignments")
    public ResponseEntity<?> createAssignment(@Valid @RequestBody AssignmentDto assignmentDto) {
        try {
            System.out.println("createAssignment: Received request with DTO: " + assignmentDto);
            System.out.println("createAssignment: classId=" + assignmentDto.getClassId() + ", subjectId=" + assignmentDto.getSubjectId() + ", teacherId=" + assignmentDto.getTeacherId());
            
            AssignmentDto createdAssignment = assignmentService.createAssignment(assignmentDto);
            System.out.println("createAssignment: Successfully created assignment with ID: " + createdAssignment.getId());
            return ResponseEntity.ok(createdAssignment);
        } catch (RuntimeException e) {
            System.err.println("createAssignment: Error creating assignment: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(400).body(new java.util.HashMap<String, String>() {{
                put("error", e.getMessage());
                put("message", "Failed to create assignment: " + e.getMessage());
            }});
        } catch (Exception e) {
            System.err.println("createAssignment: Unexpected error creating assignment: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body(new java.util.HashMap<String, String>() {{
                put("error", "Internal server error");
                put("message", "An unexpected error occurred while creating the assignment");
            }});
        }
    }

    @PostMapping("/assignments/{id}/upload")
    public ResponseEntity<String> uploadAssignmentFile(@PathVariable Long id, @RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body("File is empty");
            }

            // Create upload directory if it doesn't exist
            Path uploadPath = Paths.get(UPLOAD_DIR);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // Generate unique filename
            String originalFilename = file.getOriginalFilename();
            String filename = id + "_" + System.currentTimeMillis() + "_" + originalFilename;
            Path filePath = uploadPath.resolve(filename);

            // Save file
            Files.copy(file.getInputStream(), filePath);

            // Update assignment with file path
            AssignmentDto assignmentDto = new AssignmentDto();
            assignmentDto.setFilePath(filePath.toString());
            assignmentService.updateAssignment(id, assignmentDto);

            return ResponseEntity.ok("File uploaded successfully: " + filename);
        } catch (IOException e) {
            return ResponseEntity.badRequest().body("Failed to upload file: " + e.getMessage());
        }
    }

    @PutMapping("/assignments/{id}")
    public ResponseEntity<AssignmentDto> updateAssignment(@PathVariable Long id, @Valid @RequestBody AssignmentDto assignmentDto) {
        AssignmentDto updatedAssignment = assignmentService.updateAssignment(id, assignmentDto);
        return ResponseEntity.ok(updatedAssignment);
    }

    @DeleteMapping("/assignments/{id}")
    public ResponseEntity<?> deleteAssignment(@PathVariable Long id) {
        assignmentService.deleteAssignment(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/assignments/{id}/submissions")
    public ResponseEntity<List<AssignmentSubmissionDto>> getAssignmentSubmissions(@PathVariable Long id) {
        List<AssignmentSubmissionDto> submissions = assignmentService.getSubmissionsByAssignment(id);
        return ResponseEntity.ok(submissions);
    }

    @PutMapping("/submissions/{id}/grade")
    public ResponseEntity<AssignmentSubmissionDto> gradeSubmission(@PathVariable Long id, 
                                                                  @RequestParam Double marks, 
                                                                  @RequestParam(required = false) String feedback) {
        AssignmentSubmissionDto gradedSubmission = assignmentService.gradeSubmission(id, marks, feedback);
        return ResponseEntity.ok(gradedSubmission);
    }

    // Exam Management
    @GetMapping("/exams")
    public ResponseEntity<List<ExamDto>> getMyExams(@RequestParam(required = false) Long teacherId, @RequestParam(required = false) Long userId) {
        Long actualTeacherId = getActualTeacherId(teacherId, userId);
        if (actualTeacherId == null) {
            return ResponseEntity.badRequest().build();
        }
        List<ExamDto> exams = examService.getExamsByTeacher(actualTeacherId);
        return ResponseEntity.ok(exams);
    }

    @PostMapping("/exams")
    public ResponseEntity<?> createExam(@Valid @RequestBody ExamDto examDto) {
        try {
            System.out.println("createExam: Received request with DTO: " + examDto);
            System.out.println("createExam: classId=" + examDto.getClassId() + ", subjectId=" + examDto.getSubjectId() + ", examName=" + examDto.getExamName());
            
            ExamDto createdExam = examService.createExam(examDto);
            System.out.println("createExam: Successfully created exam with ID: " + createdExam.getId());
            return ResponseEntity.ok(createdExam);
        } catch (RuntimeException e) {
            System.err.println("createExam: Error creating exam: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(400).body(new java.util.HashMap<String, String>() {{
                put("error", e.getMessage());
                put("message", "Failed to create exam: " + e.getMessage());
            }});
        } catch (Exception e) {
            System.err.println("createExam: Unexpected error creating exam: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body(new java.util.HashMap<String, String>() {{
                put("error", "Internal server error");
                put("message", "An unexpected error occurred while creating the exam");
            }});
        }
    }

    @PutMapping("/exams/{id}")
    public ResponseEntity<ExamDto> updateExam(@PathVariable Long id, @Valid @RequestBody ExamDto examDto) {
        ExamDto updatedExam = examService.updateExam(id, examDto);
        return ResponseEntity.ok(updatedExam);
    }

    @DeleteMapping("/exams/{id}")
    public ResponseEntity<?> deleteExam(@PathVariable Long id) {
        examService.deleteExam(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/exams/timetable")
    public ResponseEntity<List<zw.siyansundu.dto.ExamTimetableDto>> getExamTimetable() {
        List<zw.siyansundu.dto.ExamTimetableDto> timetable = examService.getExamTimetable();
        return ResponseEntity.ok(timetable);
    }

    // Get assigned classes for teacher
    @GetMapping("/classes")
    public ResponseEntity<List<zw.siyansundu.dto.ClassDto>> getMyClasses(@RequestParam(required = false) Long teacherId, @RequestParam(required = false) Long userId) {
        try {
            System.out.println("getMyClasses: Received request with teacherId=" + teacherId + ", userId=" + userId);
            Long actualTeacherId = getActualTeacherId(teacherId, userId);
            System.out.println("getMyClasses: Resolved actualTeacherId=" + actualTeacherId);
            
            if (actualTeacherId == null) {
                System.err.println("getMyClasses: actualTeacherId is null, returning empty list");
                return ResponseEntity.ok(List.of()); // Return empty list if teacher not found
            }
            
            // Get classes as DTOs to avoid circular reference issues
            List<zw.siyansundu.entity.SchoolClass> classes = schoolClassService.getClassesByTeacher(actualTeacherId);
            System.out.println("getMyClasses: Found " + (classes != null ? classes.size() : 0) + " classes for teacher ID " + actualTeacherId);
            
            if (classes != null && !classes.isEmpty()) {
                classes.forEach(c -> System.out.println("getMyClasses: Class - ID: " + c.getId() + ", Name: " + c.getClassName()));
                
                // Convert to DTOs to avoid circular reference issues
                List<zw.siyansundu.dto.ClassDto> classDtos = classes.stream()
                    .map(c -> {
                        zw.siyansundu.dto.ClassDto dto = new zw.siyansundu.dto.ClassDto();
                        dto.setId(c.getId());
                        dto.setClassName(c.getClassName());
                        dto.setClassLevel(c.getClassLevel());
                        dto.setDescription(c.getDescription());
                        dto.setCapacity(c.getCapacity());
                        dto.setIsActive(c.getIsActive() != null ? c.getIsActive() : true);
                        dto.setCreatedAt(c.getCreatedAt());
                        dto.setUpdatedAt(c.getUpdatedAt());
                        dto.setClassTeacherId(c.getClassTeacher() != null ? c.getClassTeacher().getId() : null);
                        return dto;
                    })
                    .collect(java.util.stream.Collectors.toList());
                
                System.out.println("getMyClasses: Returning " + classDtos.size() + " class DTOs");
                return ResponseEntity.ok(classDtos);
            }
            
            return ResponseEntity.ok(List.of());
        } catch (Exception e) {
            // Log error but return empty list to prevent UI crashes
            System.err.println("Error getting classes for teacher: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.ok(List.of());
        }
    }

    // Get students assigned to teacher's classes
    @GetMapping("/students")
    public ResponseEntity<List<zw.siyansundu.dto.StudentDto>> getMyStudents(@RequestParam(required = false) Long teacherId, @RequestParam(required = false) Long userId) {
        try {
            Long actualTeacherId = getActualTeacherId(teacherId, userId);
            if (actualTeacherId == null) {
                return ResponseEntity.ok(List.of()); // Return empty list if teacher not found
            }
            List<zw.siyansundu.dto.StudentDto> students = studentService.getStudentsByTeacher(actualTeacherId);
            return ResponseEntity.ok(students != null ? students : List.of());
        } catch (Exception e) {
            // Log error but return empty list to prevent UI crashes
            System.err.println("Error getting students for teacher: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.ok(List.of());
        }
    }

    // Get all active subjects
    @GetMapping("/subjects")
    public ResponseEntity<List<zw.siyansundu.entity.Subject>> getAllSubjects() {
        try {
            List<zw.siyansundu.entity.Subject> subjects = subjectRepository.findByIsActive(true);
            return ResponseEntity.ok(subjects != null ? subjects : List.of());
        } catch (Exception e) {
            System.err.println("Error getting subjects: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.ok(List.of());
        }
    }
    
    // Get subjects for teacher and class
    @GetMapping("/subjects/class/{classId}")
    public ResponseEntity<?> getSubjectsForClass(@PathVariable Long classId,
                                                   @RequestParam(required = false) Long teacherId,
                                                   @RequestParam(required = false) Long userId) {
        try {
            System.out.println("getSubjectsForClass: Received request for classId=" + classId + ", teacherId=" + teacherId + ", userId=" + userId);
            Long actualTeacherId = getActualTeacherId(teacherId, userId);
            System.out.println("getSubjectsForClass: Resolved actualTeacherId=" + actualTeacherId);
            
            if (actualTeacherId == null) {
                // If no teacher, return all subjects for the class
                System.out.println("getSubjectsForClass: No teacher found, returning all subjects for class");
                List<zw.siyansundu.entity.ClassSubject> classSubjects = classSubjectRepository.findBySchoolClassId(classId);
                List<zw.siyansundu.dto.SubjectDto> subjects = classSubjects.stream()
                        .map(cs -> {
                            zw.siyansundu.entity.Subject subject = cs.getSubject();
                            zw.siyansundu.dto.SubjectDto dto = new zw.siyansundu.dto.SubjectDto();
                            dto.setId(subject.getId());
                            dto.setSubjectName(subject.getSubjectName());
                            dto.setSubjectCode(subject.getSubjectCode());
                            return dto;
                        })
                        .collect(java.util.stream.Collectors.toList());
                System.out.println("getSubjectsForClass: Found " + subjects.size() + " subjects for class");
                return ResponseEntity.ok(subjects);
            }
            
            // Return subjects assigned to this teacher for this class
            System.out.println("getSubjectsForClass: Getting subjects for teacher " + actualTeacherId + " and class " + classId);
            List<zw.siyansundu.dto.SubjectDto> subjects = subjectService.getSubjectsForTeacherAndClass(actualTeacherId, classId);
            System.out.println("getSubjectsForClass: Found " + subjects.size() + " subjects assigned to teacher");
            
            // If teacher has no specific subjects assigned, return all class subjects as fallback
            if (subjects.isEmpty()) {
                System.out.println("getSubjectsForClass: Teacher has no specific subjects, falling back to all class subjects");
                List<zw.siyansundu.entity.ClassSubject> classSubjects = classSubjectRepository.findBySchoolClassId(classId);
                subjects = classSubjects.stream()
                        .map(cs -> {
                            zw.siyansundu.entity.Subject subject = cs.getSubject();
                            zw.siyansundu.dto.SubjectDto dto = new zw.siyansundu.dto.SubjectDto();
                            dto.setId(subject.getId());
                            dto.setSubjectName(subject.getSubjectName());
                            dto.setSubjectCode(subject.getSubjectCode());
                            return dto;
                        })
                        .collect(java.util.stream.Collectors.toList());
                System.out.println("getSubjectsForClass: Returning " + subjects.size() + " class subjects as fallback");
            }
            
            return ResponseEntity.ok(subjects);
        } catch (Exception e) {
            System.err.println("Error getting subjects for teacher and class: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.ok(List.of());
        }
    }

    // Timetable Management
    @GetMapping("/timetables")
    public ResponseEntity<List<TimetableDto>> getMyTimetables(@RequestParam(required = false) Long teacherId, @RequestParam(required = false) Long userId) {
        Long actualTeacherId = getActualTeacherId(teacherId, userId);
        if (actualTeacherId == null) {
            return ResponseEntity.badRequest().build();
        }
        List<TimetableDto> timetables = timetableService.getTimetablesByTeacher(actualTeacherId);
        return ResponseEntity.ok(timetables);
    }
    
    // Helper method to convert userId to teacherId if needed
    private Long getActualTeacherId(Long teacherId, Long userId) {
        System.out.println("getActualTeacherId: Called with teacherId=" + teacherId + ", userId=" + userId);
        
        if (teacherId != null) {
            System.out.println("getActualTeacherId: Using provided teacherId=" + teacherId);
            return teacherId;
        }
        if (userId != null) {
            Long resolvedTeacherId = teacherService.getTeacherIdByUserId(userId);
            System.out.println("getActualTeacherId: Resolved teacherId=" + resolvedTeacherId + " from userId=" + userId);
            return resolvedTeacherId;
        }
        System.err.println("getActualTeacherId: Both teacherId and userId are null, returning null");
        return null;
    }

    @PostMapping("/timetables")
    public ResponseEntity<?> createTimetable(@Valid @RequestBody TimetableDto timetableDto) {
        try {
            System.out.println("createTimetable: Received request with DTO: " + timetableDto);
            System.out.println("createTimetable: classId=" + timetableDto.getClassId() + ", subjectId=" + timetableDto.getSubjectId() + ", teacherId=" + timetableDto.getTeacherId());
            
            TimetableDto createdTimetable = timetableService.createTimetable(timetableDto);
            System.out.println("createTimetable: Successfully created timetable with ID: " + createdTimetable.getId());
            return ResponseEntity.ok(createdTimetable);
        } catch (RuntimeException e) {
            System.err.println("createTimetable: Error creating timetable: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(400).body(new java.util.HashMap<String, String>() {{
                put("error", e.getMessage());
                put("message", "Failed to create timetable: " + e.getMessage());
            }});
        } catch (Exception e) {
            System.err.println("createTimetable: Unexpected error creating timetable: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body(new java.util.HashMap<String, String>() {{
                put("error", "Internal server error");
                put("message", "An unexpected error occurred while creating the timetable");
            }});
        }
    }

    @PutMapping("/timetables/{id}")
    public ResponseEntity<TimetableDto> updateTimetable(@PathVariable Long id, @Valid @RequestBody TimetableDto timetableDto) {
        TimetableDto updatedTimetable = timetableService.updateTimetable(id, timetableDto);
        return ResponseEntity.ok(updatedTimetable);
    }

    @DeleteMapping("/timetables/{id}")
    public ResponseEntity<?> deleteTimetable(@PathVariable Long id) {
        timetableService.deleteTimetable(id);
        return ResponseEntity.ok().build();
    }

    // Result Management
    @GetMapping("/results/exam/{examId}")
    public ResponseEntity<List<Result>> getResultsByExam(@PathVariable Long examId) {
        List<Result> results = resultService.getResultsByExam(examId);
        return ResponseEntity.ok(results);
    }

    @PostMapping("/results")
    public ResponseEntity<Result> createResult(@RequestBody Result result) {
        Result createdResult = resultService.createResult(result);
        return ResponseEntity.ok(createdResult);
    }

    @PutMapping("/results/{id}")
    public ResponseEntity<Result> updateResult(@PathVariable Long id, @RequestBody Result result) {
        Result updatedResult = resultService.updateResult(id, result);
        return ResponseEntity.ok(updatedResult);
    }

    @DeleteMapping("/results/{id}")
    public ResponseEntity<?> deleteResult(@PathVariable Long id) {
        resultService.deleteResult(id);
        return ResponseEntity.ok().build();
    }

}