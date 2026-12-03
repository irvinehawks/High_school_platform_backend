package zw.siyansundu.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import zw.siyansundu.dto.AssignmentDto;
import zw.siyansundu.dto.AssignmentSubmissionDto;
import zw.siyansundu.dto.ExamDto;
import zw.siyansundu.dto.ExamTimetableDto;
import zw.siyansundu.dto.StudentDto;
import zw.siyansundu.dto.TimetableDto;
import zw.siyansundu.service.AssignmentService;
import zw.siyansundu.service.ExamService;
import zw.siyansundu.service.ResultService;
import zw.siyansundu.service.StudentService;
import zw.siyansundu.service.TimetableService;
import zw.siyansundu.entity.Result;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/student")
@PreAuthorize("hasRole('STUDENT')")
public class StudentController {
    
    @Autowired
    private AssignmentService assignmentService;
    
    @Autowired
    private ExamService examService;
    
    @Autowired
    private StudentService studentService;
    
    @Autowired
    private TimetableService timetableService;
    
    @Autowired
    private ResultService resultService;
    
    private static final String UPLOAD_DIR = "uploads/submissions/";

    // Helper method to resolve actual studentId from userId or studentId
    private Long getActualStudentId(Long studentId, Long userId) {
        try {
            if (studentId != null) {
                return studentId;
            }
            if (userId != null) {
                Long resolvedStudentId = studentService.getStudentIdByUserId(userId);
                if (resolvedStudentId == null) {
                    System.err.println("getActualStudentId: Could not resolve studentId from userId=" + userId);
                }
                return resolvedStudentId;
            }
            System.err.println("getActualStudentId: Both studentId and userId are null");
            return null;
        } catch (Exception e) {
            System.err.println("getActualStudentId: Error resolving studentId: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    // Profile Management
    @GetMapping("/profile/{id}")
    public ResponseEntity<StudentDto> getStudentProfile(@PathVariable Long id,
                                                       @RequestParam(required = false) Long userId) {
        // If userId is provided, resolve it to studentId first
        Long actualStudentId = id;
        if (userId != null) {
            Long resolvedStudentId = getActualStudentId(null, userId);
            if (resolvedStudentId != null) {
                actualStudentId = resolvedStudentId;
            }
        }
        StudentDto student = studentService.getStudentById(actualStudentId);
        return ResponseEntity.ok(student);
    }
    
    // Alternative endpoint to get profile by userId only
    @GetMapping("/profile/by-user")
    public ResponseEntity<StudentDto> getStudentProfileByUserId(@RequestParam Long userId) {
        Long actualStudentId = getActualStudentId(null, userId);
        if (actualStudentId == null) {
            return ResponseEntity.notFound().build();
        }
        StudentDto student = studentService.getStudentById(actualStudentId);
        return ResponseEntity.ok(student);
    }

    // Assignment Management
    @GetMapping("/assignments")
    public ResponseEntity<List<AssignmentDto>> getMyAssignments(@RequestParam(required = false) Long studentId, 
                                                               @RequestParam(required = false) Long userId) {
        try {
            System.out.println("getMyAssignments: Received request with studentId=" + studentId + ", userId=" + userId);
            Long actualStudentId = getActualStudentId(studentId, userId);
            if (actualStudentId == null) {
                System.err.println("getMyAssignments: Could not resolve studentId, returning empty list");
                return ResponseEntity.ok(List.of());
            }
            System.out.println("getMyAssignments: Resolved studentId=" + actualStudentId);
            StudentDto student = studentService.getStudentById(actualStudentId);
            if (student == null) {
                System.err.println("getMyAssignments: Student not found for studentId=" + actualStudentId);
                return ResponseEntity.ok(List.of());
            }
            if (student.getClassId() == null) {
                System.err.println("getMyAssignments: Student has no class assigned, studentId=" + actualStudentId);
                return ResponseEntity.ok(List.of());
            }
            System.out.println("getMyAssignments: Getting assignments for classId=" + student.getClassId());
            List<AssignmentDto> assignments = assignmentService.getAssignmentsByClass(student.getClassId());
            System.out.println("getMyAssignments: Found " + (assignments != null ? assignments.size() : 0) + " assignments");
            return ResponseEntity.ok(assignments != null ? assignments : List.of());
        } catch (Exception e) {
            System.err.println("getMyAssignments: Error occurred: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.ok(List.of());
        }
    }

    @GetMapping("/assignments/active")
    public ResponseEntity<List<AssignmentDto>> getActiveAssignments(@RequestParam(required = false) Long studentId,
                                                                    @RequestParam(required = false) Long userId) {
        Long actualStudentId = getActualStudentId(studentId, userId);
        if (actualStudentId == null) {
            return ResponseEntity.ok(List.of());
        }
        StudentDto student = studentService.getStudentById(actualStudentId);
        List<AssignmentDto> assignments = assignmentService.getActiveAssignmentsByClass(student.getClassId());
        return ResponseEntity.ok(assignments);
    }

    @PostMapping("/assignments/{id}/submit")
    public ResponseEntity<AssignmentSubmissionDto> submitAssignment(@PathVariable Long id,
                                                                  @RequestParam(required = false) Long studentId,
                                                                  @RequestParam(required = false) Long userId,
                                                                  @RequestParam(required = false) String submissionText,
                                                                  @RequestParam(value = "file", required = false) MultipartFile file) {
        try {
            Long actualStudentId = getActualStudentId(studentId, userId);
            if (actualStudentId == null) {
                return ResponseEntity.badRequest().build();
            }

            String filePath = null;
            
            if (file != null && !file.isEmpty()) {
                // Create upload directory if it doesn't exist
                Path uploadPath = Paths.get(UPLOAD_DIR);
                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }

                // Generate unique filename
                String originalFilename = file.getOriginalFilename();
                String filename = id + "_" + actualStudentId + "_" + System.currentTimeMillis() + "_" + originalFilename;
                Path filePathObj = uploadPath.resolve(filename);

                // Save file
                Files.copy(file.getInputStream(), filePathObj);
                filePath = filePathObj.toString();
            }

            AssignmentSubmissionDto submission = assignmentService.submitAssignment(id, actualStudentId, submissionText, filePath);
            return ResponseEntity.ok(submission);
        } catch (IOException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @GetMapping("/submissions")
    public ResponseEntity<List<AssignmentSubmissionDto>> getMySubmissions(@RequestParam(required = false) Long studentId,
                                                                          @RequestParam(required = false) Long userId) {
        Long actualStudentId = getActualStudentId(studentId, userId);
        if (actualStudentId == null) {
            return ResponseEntity.ok(List.of());
        }
        List<AssignmentSubmissionDto> submissions = assignmentService.getSubmissionsByStudent(actualStudentId);
        return ResponseEntity.ok(submissions);
    }

    @GetMapping("/submissions/{id}")
    public ResponseEntity<AssignmentSubmissionDto> getSubmission(@PathVariable Long id) {
        // This would need to be implemented in the service
        return ResponseEntity.ok().build();
    }

    // Exam Management
    @GetMapping("/exams")
    public ResponseEntity<List<ExamDto>> getMyExams(@RequestParam(required = false) Long studentId,
                                                     @RequestParam(required = false) Long userId) {
        Long actualStudentId = getActualStudentId(studentId, userId);
        if (actualStudentId == null) {
            return ResponseEntity.ok(List.of());
        }
        StudentDto student = studentService.getStudentById(actualStudentId);
        List<ExamDto> exams = examService.getExamsByClass(student.getClassId());
        return ResponseEntity.ok(exams);
    }

    @GetMapping("/exams/timetable")
    public ResponseEntity<List<ExamTimetableDto>> getExamTimetable(@RequestParam(required = false) Long studentId,
                                                                   @RequestParam(required = false) Long userId) {
        Long actualStudentId = getActualStudentId(studentId, userId);
        if (actualStudentId == null) {
            return ResponseEntity.ok(List.of());
        }
        StudentDto student = studentService.getStudentById(actualStudentId);
        List<ExamTimetableDto> timetable = examService.getExamTimetableByClass(student.getClassId());
        return ResponseEntity.ok(timetable);
    }

    // Results Management
    @GetMapping("/results")
    public ResponseEntity<List<Result>> getMyResults(@RequestParam(required = false) Long studentId,
                                                      @RequestParam(required = false) Long userId) {
        Long actualStudentId = getActualStudentId(studentId, userId);
        if (actualStudentId == null) {
            return ResponseEntity.ok(List.of());
        }
        List<Result> results = resultService.getResultsByStudent(actualStudentId);
        return ResponseEntity.ok(results);
    }
    
    @GetMapping("/results/{studentId}")
    public ResponseEntity<List<Result>> getStudentResults(@PathVariable Long studentId) {
        List<Result> results = resultService.getResultsByStudent(studentId);
        return ResponseEntity.ok(results);
    }

    // Timetable Management
    @GetMapping("/timetable")
    public ResponseEntity<List<TimetableDto>> getMyTimetable(@RequestParam(required = false) Long studentId,
                                                              @RequestParam(required = false) Long userId) {
        try {
            System.out.println("getMyTimetable: Received request with studentId=" + studentId + ", userId=" + userId);
            Long actualStudentId = getActualStudentId(studentId, userId);
            if (actualStudentId == null) {
                System.err.println("getMyTimetable: Could not resolve studentId, returning empty list");
                return ResponseEntity.ok(List.of());
            }
            System.out.println("getMyTimetable: Resolved studentId=" + actualStudentId);
            // Use getTimetableForStudent to filter by student's enrolled subjects
            // This ensures students only see timetables for subjects they are enrolled in
            List<TimetableDto> timetable = timetableService.getTimetableForStudent(actualStudentId);
            System.out.println("getMyTimetable: Found " + (timetable != null ? timetable.size() : 0) + " timetable entries");
            return ResponseEntity.ok(timetable != null ? timetable : List.of());
        } catch (Exception e) {
            System.err.println("getMyTimetable: Error occurred: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.ok(List.of());
        }
    }

    // File Download
    @GetMapping("/assignments/{id}/download")
    public ResponseEntity<byte[]> downloadAssignmentFile(@PathVariable Long id) {
        try {
            AssignmentDto assignment = assignmentService.getAssignmentById(id);
            if (assignment.getFilePath() == null) {
                return ResponseEntity.notFound().build();
            }

            Path filePath = Paths.get(assignment.getFilePath());
            if (!Files.exists(filePath)) {
                return ResponseEntity.notFound().build();
            }

            byte[] fileContent = Files.readAllBytes(filePath);
            String filename = filePath.getFileName().toString();

            return ResponseEntity.ok()
                    .header("Content-Disposition", "attachment; filename=\"" + filename + "\"")
                    .body(fileContent);
        } catch (IOException e) {
            return ResponseEntity.badRequest().build();
        }
    }
}