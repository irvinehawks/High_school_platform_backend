package zw.siyansundu.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import zw.siyansundu.dto.*;
import zw.siyansundu.service.SubjectService;

import jakarta.validation.Valid;
import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/subjects")
public class SubjectController {
    
    @Autowired
    private SubjectService subjectService;

    // Initialize ZIMSEC subjects
    @PostMapping("/initialize-zimsec")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> initializeZimsecSubjects() {
        subjectService.initializeZimsecSubjects();
        return ResponseEntity.ok().body(new java.util.HashMap<String, String>() {{
            put("message", "ZIMSEC subjects initialized successfully");
        }});
    }

    // Subject CRUD Operations
    @GetMapping
    public ResponseEntity<List<SubjectDto>> getAllSubjects() {
        List<SubjectDto> subjects = subjectService.getAllSubjects();
        return ResponseEntity.ok(subjects);
    }

    @GetMapping("/active")
    public ResponseEntity<List<SubjectDto>> getActiveSubjects() {
        List<SubjectDto> subjects = subjectService.getActiveSubjects();
        return ResponseEntity.ok(subjects);
    }

    @GetMapping("/active/ordered")
    public ResponseEntity<List<SubjectDto>> getAllActiveSubjectsOrdered() {
        List<SubjectDto> subjects = subjectService.getAllActiveSubjectsOrdered();
        return ResponseEntity.ok(subjects);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SubjectDto> getSubjectById(@PathVariable Long id) {
        SubjectDto subject = subjectService.getSubjectById(id);
        return ResponseEntity.ok(subject);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SubjectDto> createSubject(@Valid @RequestBody SubjectDto subjectDto) {
        SubjectDto createdSubject = subjectService.createSubject(subjectDto);
        return ResponseEntity.ok(createdSubject);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SubjectDto> updateSubject(@PathVariable Long id, @Valid @RequestBody SubjectDto subjectDto) {
        SubjectDto updatedSubject = subjectService.updateSubject(id, subjectDto);
        return ResponseEntity.ok(updatedSubject);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteSubject(@PathVariable Long id) {
        subjectService.deleteSubject(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/search")
    public ResponseEntity<List<SubjectDto>> searchSubjects(@RequestParam String name) {
        List<SubjectDto> subjects = subjectService.searchSubjects(name);
        return ResponseEntity.ok(subjects);
    }

    // Class-Subject Operations
    @GetMapping("/class/{classId}")
    public ResponseEntity<List<ClassSubjectDto>> getClassSubjects(@PathVariable Long classId) {
        List<ClassSubjectDto> classSubjects = subjectService.getClassSubjects(classId);
        return ResponseEntity.ok(classSubjects);
    }

    @GetMapping("/class/{classId}/compulsory")
    public ResponseEntity<List<SubjectDto>> getCompulsorySubjectsForClass(@PathVariable Long classId) {
        List<SubjectDto> subjects = subjectService.getCompulsorySubjectsForClass(classId);
        return ResponseEntity.ok(subjects);
    }

    @GetMapping("/class/{classId}/elective")
    public ResponseEntity<List<SubjectDto>> getElectiveSubjectsForClass(@PathVariable Long classId) {
        List<SubjectDto> subjects = subjectService.getElectiveSubjectsForClass(classId);
        return ResponseEntity.ok(subjects);
    }

    @PostMapping("/class/{classId}/subject/{subjectId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ClassSubjectDto> assignSubjectToClass(
            @PathVariable Long classId,
            @PathVariable Long subjectId,
            @RequestParam(required = false, defaultValue = "true") Boolean isCompulsory) {
        ClassSubjectDto classSubject = subjectService.assignSubjectToClass(classId, subjectId, isCompulsory);
        return ResponseEntity.ok(classSubject);
    }

    @DeleteMapping("/class/{classId}/subject/{subjectId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> removeSubjectFromClass(
            @PathVariable Long classId,
            @PathVariable Long subjectId) {
        subjectService.removeSubjectFromClass(classId, subjectId);
        return ResponseEntity.ok().build();
    }

    // Student-Subject Operations
    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<StudentSubjectDto>> getStudentSubjects(@PathVariable Long studentId) {
        List<StudentSubjectDto> studentSubjects = subjectService.getStudentSubjects(studentId);
        return ResponseEntity.ok(studentSubjects);
    }

    @PostMapping("/student/{studentId}/enroll")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> enrollStudentInSubjects(
            @PathVariable Long studentId,
            @RequestBody List<Long> subjectIds) {
        subjectService.enrollStudentInSubjects(studentId, subjectIds);
        return ResponseEntity.ok().body(new java.util.HashMap<String, String>() {{
            put("message", "Student enrolled in subjects successfully");
        }});
    }

    @DeleteMapping("/student/{studentId}/subject/{subjectId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> removeStudentFromSubject(
            @PathVariable Long studentId,
            @PathVariable Long subjectId) {
        subjectService.removeStudentFromSubject(studentId, subjectId);
        return ResponseEntity.ok().build();
    }

    // Teacher-Subject Operations
    @GetMapping("/teacher/{teacherId}")
    public ResponseEntity<List<TeacherSubjectDto>> getTeacherSubjects(@PathVariable Long teacherId) {
        List<TeacherSubjectDto> teacherSubjects = subjectService.getTeacherSubjects(teacherId);
        return ResponseEntity.ok(teacherSubjects);
    }

    @GetMapping("/teacher/{teacherId}/class/{classId}")
    public ResponseEntity<List<SubjectDto>> getSubjectsForTeacherAndClass(
            @PathVariable Long teacherId,
            @PathVariable Long classId) {
        List<SubjectDto> subjects = subjectService.getSubjectsForTeacherAndClass(teacherId, classId);
        return ResponseEntity.ok(subjects);
    }

    @GetMapping("/class/{classId}/teachers")
    public ResponseEntity<List<TeacherSubjectDto>> getTeacherSubjectsByClass(@PathVariable Long classId) {
        List<TeacherSubjectDto> teacherSubjects = subjectService.getTeacherSubjectsByClass(classId);
        return ResponseEntity.ok(teacherSubjects);
    }

    @PostMapping("/teacher/{teacherId}/subject/{subjectId}/class/{classId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TeacherSubjectDto> assignSubjectToTeacher(
            @PathVariable Long teacherId,
            @PathVariable Long subjectId,
            @PathVariable Long classId) {
        TeacherSubjectDto teacherSubject = subjectService.assignSubjectToTeacher(teacherId, subjectId, classId);
        return ResponseEntity.ok(teacherSubject);
    }

    @DeleteMapping("/teacher/{teacherId}/subject/{subjectId}/class/{classId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> removeSubjectFromTeacher(
            @PathVariable Long teacherId,
            @PathVariable Long subjectId,
            @PathVariable Long classId) {
        subjectService.removeSubjectFromTeacher(teacherId, subjectId, classId);
        return ResponseEntity.ok().build();
    }
}


