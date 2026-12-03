package zw.siyansundu.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import zw.siyansundu.dto.StudentDto;
import zw.siyansundu.dto.TeacherDto;
import zw.siyansundu.dto.ParentDto;
import zw.siyansundu.dto.ClassDto;
import zw.siyansundu.dto.ClassEnrollmentDto;
import zw.siyansundu.dto.ClassWithDetailsDto;
import zw.siyansundu.dto.TeacherAssignmentDto;
import zw.siyansundu.dto.UserDto;
import zw.siyansundu.entity.SchoolClass;
import zw.siyansundu.entity.Role;
import zw.siyansundu.service.SchoolClassService;
import zw.siyansundu.service.StudentService;
import zw.siyansundu.service.SubjectService;
import zw.siyansundu.service.TeacherService;
import zw.siyansundu.service.ParentService;
import zw.siyansundu.service.UserService;

import jakarta.validation.Valid;
import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    
    @Autowired
    private StudentService studentService;
    
    @Autowired
    private TeacherService teacherService;
    
    @Autowired
    private SchoolClassService schoolClassService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private SubjectService subjectService;
    
    @Autowired
    private ParentService parentService;

    // Student Management
    @GetMapping("/students")
    public ResponseEntity<List<StudentDto>> getAllStudents() {
        List<StudentDto> students = studentService.getAllStudents();
        return ResponseEntity.ok(students);
    }

    @GetMapping("/students/{id}")
    public ResponseEntity<StudentDto> getStudentById(@PathVariable Long id) {
        StudentDto student = studentService.getStudentById(id);
        return ResponseEntity.ok(student);
    }

    @PostMapping("/students")
    public ResponseEntity<StudentDto> createStudent(@Valid @RequestBody StudentDto studentDto) {
        StudentDto createdStudent = studentService.createStudent(studentDto);
        return ResponseEntity.ok(createdStudent);
    }

    @PutMapping("/students/{id}")
    public ResponseEntity<StudentDto> updateStudent(@PathVariable Long id, @Valid @RequestBody StudentDto studentDto) {
        StudentDto updatedStudent = studentService.updateStudent(id, studentDto);
        return ResponseEntity.ok(updatedStudent);
    }

    @PutMapping("/students/{id}/status")
    public ResponseEntity<StudentDto> updateStudentStatus(@PathVariable Long id, @RequestParam Boolean isActive) {
        StudentDto updatedStudent = studentService.updateStudentStatus(id, isActive);
        return ResponseEntity.ok(updatedStudent);
    }

    @DeleteMapping("/students/{id}")
    public ResponseEntity<?> deleteStudent(@PathVariable Long id) {
        studentService.deleteStudent(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/students/search")
    public ResponseEntity<List<StudentDto>> searchStudents(@RequestParam String name) {
        List<StudentDto> students = studentService.searchStudents(name);
        return ResponseEntity.ok(students);
    }

    // Class Management
    @GetMapping("/classes")
    public ResponseEntity<List<ClassDto>> getAllClasses() {
        List<ClassDto> classes = schoolClassService.getAllClassesAsDto();
        return ResponseEntity.ok(classes);
    }

    @GetMapping("/classes/{id}")
    public ResponseEntity<SchoolClass> getClassById(@PathVariable Long id) {
        SchoolClass schoolClass = schoolClassService.getClassById(id);
        return ResponseEntity.ok(schoolClass);
    }

    @PostMapping("/classes")
    public ResponseEntity<SchoolClass> createClass(@Valid @RequestBody SchoolClass schoolClass) {
        SchoolClass createdClass = schoolClassService.createClass(schoolClass);
        return ResponseEntity.ok(createdClass);
    }

    @PutMapping("/classes/{id}")
    public ResponseEntity<SchoolClass> updateClass(@PathVariable Long id, @Valid @RequestBody SchoolClass schoolClass) {
        SchoolClass updatedClass = schoolClassService.updateClass(id, schoolClass);
        return ResponseEntity.ok(updatedClass);
    }

    @DeleteMapping("/classes/{id}")
    public ResponseEntity<?> deleteClass(@PathVariable Long id) {
        schoolClassService.deleteClass(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/classes/level/{level}")
    public ResponseEntity<List<SchoolClass>> getClassesByLevel(@PathVariable Integer level) {
        List<SchoolClass> classes = schoolClassService.getClassesByLevel(level);
        return ResponseEntity.ok(classes);
    }

    // User Management
    @GetMapping("/users")
    public ResponseEntity<List<UserDto>> getAllUsers() {
        List<UserDto> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<UserDto> getUserById(@PathVariable Long id) {
        UserDto user = userService.getUserById(id);
        return ResponseEntity.ok(user);
    }

    @GetMapping("/users/username/{username}")
    public ResponseEntity<UserDto> getUserByUsername(@PathVariable String username) {
        UserDto user = userService.getUserByUsername(username);
        return ResponseEntity.ok(user);
    }

    @GetMapping("/users/role/{role}")
    public ResponseEntity<List<UserDto>> getUsersByRole(@PathVariable Role role) {
        List<UserDto> users = userService.getUsersByRole(role);
        return ResponseEntity.ok(users);
    }

    @GetMapping("/users/active")
    public ResponseEntity<List<UserDto>> getActiveUsers() {
        List<UserDto> users = userService.getActiveUsers();
        return ResponseEntity.ok(users);
    }

    @GetMapping("/users/search")
    public ResponseEntity<List<UserDto>> searchUsers(@RequestParam String searchTerm) {
        List<UserDto> users = userService.searchUsers(searchTerm);
        return ResponseEntity.ok(users);
    }

    @PostMapping("/users")
    public ResponseEntity<UserDto> createUser(@Valid @RequestBody UserDto userDto) {
        UserDto createdUser = userService.createUser(userDto);
        return ResponseEntity.ok(createdUser);
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<UserDto> updateUser(@PathVariable Long id, @Valid @RequestBody UserDto userDto) {
        UserDto updatedUser = userService.updateUser(id, userDto);
        return ResponseEntity.ok(updatedUser);
    }

    @PutMapping("/users/{id}/password")
    public ResponseEntity<UserDto> updateUserPassword(@PathVariable Long id, @RequestParam String newPassword) {
        UserDto updatedUser = userService.updateUserPassword(id, newPassword);
        return ResponseEntity.ok(updatedUser);
    }

    @PutMapping("/users/{id}/status")
    public ResponseEntity<UserDto> updateUserStatus(@PathVariable Long id, @RequestParam Boolean isActive) {
        UserDto updatedUser = userService.updateUserStatus(id, isActive);
        return ResponseEntity.ok(updatedUser);
    }

    @PutMapping("/users/{id}/reset-password")
    public ResponseEntity<UserDto> resetUserPassword(@PathVariable Long id, @RequestParam String newPassword) {
        UserDto updatedUser = userService.resetUserPassword(id, newPassword);
        return ResponseEntity.ok(updatedUser);
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok().build();
    }

    // Teacher Management
    @GetMapping("/teachers")
    public ResponseEntity<List<TeacherDto>> getAllTeachers() {
        List<TeacherDto> teachers = teacherService.getAllTeachers();
        return ResponseEntity.ok(teachers);
    }

    @GetMapping("/teachers/{id}")
    public ResponseEntity<TeacherDto> getTeacherById(@PathVariable Long id) {
        TeacherDto teacher = teacherService.getTeacherById(id);
        return ResponseEntity.ok(teacher);
    }

    @PostMapping("/teachers")
    public ResponseEntity<TeacherDto> createTeacher(@Valid @RequestBody TeacherDto teacherDto) {
        TeacherDto createdTeacher = teacherService.createTeacher(teacherDto);
        return ResponseEntity.ok(createdTeacher);
    }

    @PutMapping("/teachers/{id}")
    public ResponseEntity<TeacherDto> updateTeacher(@PathVariable Long id, @Valid @RequestBody TeacherDto teacherDto) {
        TeacherDto updatedTeacher = teacherService.updateTeacher(id, teacherDto);
        return ResponseEntity.ok(updatedTeacher);
    }

    @PutMapping("/teachers/{id}/status")
    public ResponseEntity<TeacherDto> updateTeacherStatus(@PathVariable Long id, @RequestParam Boolean isActive) {
        TeacherDto updatedTeacher = teacherService.updateTeacherStatus(id, isActive);
        return ResponseEntity.ok(updatedTeacher);
    }

    @DeleteMapping("/teachers/{id}")
    public ResponseEntity<?> deleteTeacher(@PathVariable Long id) {
        teacherService.deleteTeacher(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/teachers/search")
    public ResponseEntity<List<TeacherDto>> searchTeachers(@RequestParam String name) {
        List<TeacherDto> teachers = teacherService.searchTeachers(name);
        return ResponseEntity.ok(teachers);
    }

    @GetMapping("/teachers/active")
    public ResponseEntity<List<TeacherDto>> getActiveTeachers() {
        List<TeacherDto> teachers = teacherService.getActiveTeachers();
        return ResponseEntity.ok(teachers);
    }
    
    @GetMapping("/teachers/with-classes")
    public ResponseEntity<List<TeacherDto>> getTeachersWithClasses() {
        List<TeacherDto> teachers = teacherService.getTeachersWithClasses();
        return ResponseEntity.ok(teachers);
    }
    
    @GetMapping("/teachers/{id}/with-classes")
    public ResponseEntity<TeacherDto> getTeacherWithClasses(@PathVariable Long id) {
        TeacherDto teacher = teacherService.getTeacherWithClasses(id);
        return ResponseEntity.ok(teacher);
    }

    // Parent Management
    @GetMapping("/parents")
    public ResponseEntity<List<ParentDto>> getAllParents() {
        List<ParentDto> parents = parentService.getAllParents();
        return ResponseEntity.ok(parents);
    }

    @GetMapping("/parents/{id}")
    public ResponseEntity<ParentDto> getParentById(@PathVariable Long id) {
        ParentDto parent = parentService.getParentById(id);
        return ResponseEntity.ok(parent);
    }

    @PostMapping("/parents")
    public ResponseEntity<?> createParent(@Valid @RequestBody ParentDto parentDto) {
        try {
            System.out.println("createParent: Received request with DTO: " + parentDto);
            ParentDto createdParent = parentService.createParent(parentDto);
            System.out.println("createParent: Successfully created parent with ID: " + createdParent.getId());
            return ResponseEntity.ok(createdParent);
        } catch (RuntimeException e) {
            System.err.println("createParent: Error creating parent: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(400).body(new java.util.HashMap<String, String>() {{
                put("error", e.getMessage());
                put("message", "Failed to create parent: " + e.getMessage());
            }});
        } catch (Exception e) {
            System.err.println("createParent: Unexpected error creating parent: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body(new java.util.HashMap<String, String>() {{
                put("error", "Internal server error");
                put("message", "An unexpected error occurred while creating the parent");
            }});
        }
    }

    @PutMapping("/parents/{id}")
    public ResponseEntity<?> updateParent(@PathVariable Long id, @Valid @RequestBody ParentDto parentDto) {
        try {
            ParentDto updatedParent = parentService.updateParent(id, parentDto);
            return ResponseEntity.ok(updatedParent);
        } catch (RuntimeException e) {
            System.err.println("updateParent: Error updating parent: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(400).body(new java.util.HashMap<String, String>() {{
                put("error", e.getMessage());
                put("message", "Failed to update parent: " + e.getMessage());
            }});
        } catch (Exception e) {
            System.err.println("updateParent: Unexpected error updating parent: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body(new java.util.HashMap<String, String>() {{
                put("error", "Internal server error");
                put("message", "An unexpected error occurred while updating the parent");
            }});
        }
    }

    @PutMapping("/parents/{id}/status")
    public ResponseEntity<?> updateParentStatus(@PathVariable Long id, @RequestParam Boolean isActive) {
        try {
            ParentDto updatedParent = parentService.updateParentStatus(id, isActive);
            return ResponseEntity.ok(updatedParent);
        } catch (RuntimeException e) {
            System.err.println("updateParentStatus: Error updating parent status: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(400).body(new java.util.HashMap<String, String>() {{
                put("error", e.getMessage());
                put("message", "Failed to update parent status: " + e.getMessage());
            }});
        } catch (Exception e) {
            System.err.println("updateParentStatus: Unexpected error updating parent status: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body(new java.util.HashMap<String, String>() {{
                put("error", "Internal server error");
                put("message", "An unexpected error occurred while updating the parent status");
            }});
        }
    }

    @DeleteMapping("/parents/{id}")
    public ResponseEntity<?> deleteParent(@PathVariable Long id) {
        try {
            parentService.deleteParent(id);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            System.err.println("deleteParent: Error deleting parent: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(400).body(new java.util.HashMap<String, String>() {{
                put("error", e.getMessage());
                put("message", "Failed to delete parent: " + e.getMessage());
            }});
        } catch (Exception e) {
            System.err.println("deleteParent: Unexpected error deleting parent: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body(new java.util.HashMap<String, String>() {{
                put("error", "Internal server error");
                put("message", "An unexpected error occurred while deleting the parent");
            }});
        }
    }

    @GetMapping("/parents/search")
    public ResponseEntity<List<ParentDto>> searchParents(@RequestParam String name) {
        List<ParentDto> parents = parentService.searchParents(name);
        return ResponseEntity.ok(parents);
    }

    @GetMapping("/parents/active")
    public ResponseEntity<List<ParentDto>> getActiveParents() {
        List<ParentDto> parents = parentService.getActiveParents();
        return ResponseEntity.ok(parents);
    }

    // Class Enrollment Management
    @PostMapping("/classes/enroll")
    public ResponseEntity<ClassEnrollmentDto> enrollStudentInClass(@Valid @RequestBody ClassEnrollmentDto enrollmentDto) {
        ClassEnrollmentDto result = schoolClassService.enrollStudentInClass(enrollmentDto);
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/classes/{classId}/students/{studentId}")
    public ResponseEntity<?> removeStudentFromClass(@PathVariable Long classId, @PathVariable Long studentId) {
        schoolClassService.removeStudentFromClass(studentId);
        return ResponseEntity.ok().build();
    }
    
    // Class Advancement
    @PostMapping("/students/{studentId}/advance-to-next-level")
    public ResponseEntity<ClassEnrollmentDto> advanceStudentToNextLevel(@PathVariable Long studentId) {
        ClassEnrollmentDto result = schoolClassService.advanceStudentToNextLevel(studentId);
        return ResponseEntity.ok(result);
    }
    
    @PostMapping("/students/{studentId}/advance-to-class/{classId}")
    public ResponseEntity<ClassEnrollmentDto> advanceStudentToSpecificClass(
            @PathVariable Long studentId,
            @PathVariable Long classId) {
        ClassEnrollmentDto result = schoolClassService.advanceStudentToSpecificClass(studentId, classId);
        return ResponseEntity.ok(result);
    }

    // Teacher Assignment Management
    @PostMapping("/classes/assign-teacher")
    public ResponseEntity<TeacherAssignmentDto> assignTeacherToClass(@Valid @RequestBody TeacherAssignmentDto assignmentDto) {
        TeacherAssignmentDto result = schoolClassService.assignTeacherToClass(assignmentDto);
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/classes/{classId}/teacher")
    public ResponseEntity<?> removeTeacherFromClass(@PathVariable Long classId) {
        schoolClassService.removeTeacherFromClass(classId);
        return ResponseEntity.ok().build();
    }

    // Enhanced Class Management
    @GetMapping("/classes/with-details")
    public ResponseEntity<List<ClassWithDetailsDto>> getAllClassesWithDetails() {
        List<ClassWithDetailsDto> classes = schoolClassService.getAllClassesWithDetails();
        return ResponseEntity.ok(classes);
    }

    @GetMapping("/classes/{id}/with-details")
    public ResponseEntity<ClassWithDetailsDto> getClassWithDetails(@PathVariable Long id) {
        ClassWithDetailsDto classDetails = schoolClassService.getClassWithDetails(id);
        return ResponseEntity.ok(classDetails);
    }

    @GetMapping("/classes/without-teacher")
    public ResponseEntity<List<SchoolClass>> getClassesWithoutTeacher() {
        List<SchoolClass> classes = schoolClassService.getClassesWithoutTeacher();
        return ResponseEntity.ok(classes);
    }

    @GetMapping("/classes/with-teacher")
    public ResponseEntity<List<SchoolClass>> getClassesWithTeacher() {
        List<SchoolClass> classes = schoolClassService.getClassesWithTeacher();
        return ResponseEntity.ok(classes);
    }

    @GetMapping("/teachers/assigned")
    public ResponseEntity<List<TeacherDto>> getAssignedTeachers() {
        List<TeacherDto> teachers = teacherService.getAssignedTeachers();
        return ResponseEntity.ok(teachers);
    }


    // Subject Management (delegates to SubjectController)
    @PostMapping("/subjects/initialize-zimsec")
    public ResponseEntity<?> initializeZimsecSubjects() {
        subjectService.initializeZimsecSubjects();
        return ResponseEntity.ok().body(new java.util.HashMap<String, String>() {{
            put("message", "ZIMSEC subjects initialized successfully");
        }});
    }
    
    // Teacher-Subject Assignment
    @PostMapping("/teachers/{teacherId}/subjects/{subjectId}/classes/{classId}")
    public ResponseEntity<?> assignSubjectToTeacher(
            @PathVariable Long teacherId,
            @PathVariable Long subjectId,
            @PathVariable Long classId) {
        zw.siyansundu.dto.TeacherSubjectDto teacherSubject = subjectService.assignSubjectToTeacher(teacherId, subjectId, classId);
        return ResponseEntity.ok(teacherSubject);
    }
    
    @DeleteMapping("/teachers/{teacherId}/subjects/{subjectId}/classes/{classId}")
    public ResponseEntity<?> removeSubjectFromTeacher(
            @PathVariable Long teacherId,
            @PathVariable Long subjectId,
            @PathVariable Long classId) {
        subjectService.removeSubjectFromTeacher(teacherId, subjectId, classId);
        return ResponseEntity.ok().build();
    }
    
    @GetMapping("/teachers/{teacherId}/subjects")
    public ResponseEntity<?> getTeacherSubjects(@PathVariable Long teacherId) {
        List<zw.siyansundu.dto.TeacherSubjectDto> teacherSubjects = subjectService.getTeacherSubjects(teacherId);
        return ResponseEntity.ok(teacherSubjects);
    }
    
    // Class-Subject Management
    @PostMapping("/classes/{classId}/subjects/{subjectId}")
    public ResponseEntity<?> assignSubjectToClass(
            @PathVariable Long classId,
            @PathVariable Long subjectId,
            @RequestParam(required = false, defaultValue = "true") Boolean isCompulsory) {
        zw.siyansundu.dto.ClassSubjectDto classSubject = subjectService.assignSubjectToClass(classId, subjectId, isCompulsory);
        return ResponseEntity.ok(classSubject);
    }
    
    @DeleteMapping("/classes/{classId}/subjects/{subjectId}")
    public ResponseEntity<?> removeSubjectFromClass(
            @PathVariable Long classId,
            @PathVariable Long subjectId) {
        subjectService.removeSubjectFromClass(classId, subjectId);
        return ResponseEntity.ok().build();
    }
    
    @GetMapping("/classes/{classId}/subjects")
    public ResponseEntity<?> getClassSubjects(@PathVariable Long classId) {
        List<zw.siyansundu.dto.ClassSubjectDto> classSubjects = subjectService.getClassSubjects(classId);
        return ResponseEntity.ok(classSubjects);
    }
}


