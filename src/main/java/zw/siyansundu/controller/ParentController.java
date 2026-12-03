package zw.siyansundu.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import zw.siyansundu.dto.AssignmentDto;
import zw.siyansundu.dto.ParentDto;
import zw.siyansundu.dto.StudentDto;
import zw.siyansundu.dto.TimetableDto;
import zw.siyansundu.entity.Parent;
import zw.siyansundu.entity.ParentStudent;
import zw.siyansundu.entity.Result;
import zw.siyansundu.entity.User;
import zw.siyansundu.repository.ParentRepository;
import zw.siyansundu.repository.ParentStudentRepository;
import zw.siyansundu.repository.UserRepository;
import zw.siyansundu.service.AssignmentService;
import zw.siyansundu.service.ResultService;
import zw.siyansundu.service.StudentService;
import zw.siyansundu.service.TimetableService;

import java.util.List;
import java.util.stream.Collectors;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/parent")
@PreAuthorize("hasRole('PARENT')")
public class ParentController {

    @Autowired
    private ParentRepository parentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentService studentService;

    @Autowired
    private AssignmentService assignmentService;

    @Autowired
    private TimetableService timetableService;

    @Autowired
    private ResultService resultService;

    @Autowired
    private ParentStudentRepository parentStudentRepository;

    private Long getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName() == null) return null;
        User user = userRepository.findByUsername(auth.getName()).orElse(null);
        return user != null ? user.getId() : null;
    }

    private Parent getCurrentParent() {
        Long userId = getCurrentUserId();
        if (userId == null) return null;
        return parentRepository.findByUserId(userId).orElse(null);
    }

    @GetMapping("/profile")
    public ResponseEntity<ParentDto> getProfile() {
        Parent parent = getCurrentParent();
        if (parent == null) {
            return ResponseEntity.notFound().build();
        }
        ParentDto dto = new ParentDto();
        dto.setId(parent.getId());
        dto.setFirstName(parent.getFirstName());
        dto.setLastName(parent.getLastName());
        dto.setEmail(parent.getEmail());
        dto.setPhoneNumber(parent.getPhoneNumber());
        dto.setAddress(parent.getAddress());
        dto.setRelationshipType(parent.getRelationshipType());
        dto.setIsActive(parent.getIsActive());
        if (parent.getUser() != null) {
            dto.setUsername(parent.getUser().getUsername());
        }
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/students")
    public ResponseEntity<List<StudentDto>> getLinkedStudents() {
        try {
            Parent parent = getCurrentParent();
            if (parent == null) {
                System.out.println("[ParentController] Parent not found for current user");
                return ResponseEntity.ok(List.of());
            }
            
            System.out.println("[ParentController] Parent ID: " + parent.getId());
            List<ParentStudent> links = parentStudentRepository.findByParentId(parent.getId());
            System.out.println("[ParentController] Found " + links.size() + " parent-student links");
            
            if (links == null || links.isEmpty()) {
                System.out.println("[ParentController] No links found for parent ID: " + parent.getId());
                return ResponseEntity.ok(List.of());
            }
            
            List<StudentDto> students = links.stream()
                    .filter(ps -> ps.getStudent() != null)
                    .map(ParentStudent::getStudent)
                    .map(s -> {
                        try {
                            return studentService.getStudentById(s.getId());
                        } catch (Exception e) {
                            System.err.println("[ParentController] Error getting student " + s.getId() + ": " + e.getMessage());
                            return null;
                        }
                    })
                    .filter(s -> s != null)
                    .collect(Collectors.toList());
            
            System.out.println("[ParentController] Returning " + students.size() + " students");
            return ResponseEntity.ok(students);
        } catch (Exception e) {
            System.err.println("[ParentController] Error in getLinkedStudents: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.ok(List.of());
        }
    }

    @GetMapping("/students/{studentId}")
    public ResponseEntity<StudentDto> getStudentDetails(@PathVariable Long studentId) {
        StudentDto student = studentService.getStudentById(studentId);
        return ResponseEntity.ok(student);
    }

    @GetMapping("/students/{studentId}/assignments")
    public ResponseEntity<List<AssignmentDto>> getStudentAssignments(@PathVariable Long studentId) {
        StudentDto student = studentService.getStudentById(studentId);
        if (student.getClassId() == null) {
            return ResponseEntity.ok(List.of());
        }
        return ResponseEntity.ok(assignmentService.getAssignmentsByClass(student.getClassId()));
    }

    @GetMapping("/students/{studentId}/timetable")
    public ResponseEntity<List<TimetableDto>> getStudentTimetable(@PathVariable Long studentId) {
        StudentDto student = studentService.getStudentById(studentId);
        if (student.getClassId() == null) {
            return ResponseEntity.ok(List.of());
        }
        return ResponseEntity.ok(timetableService.getTimetableByClass(student.getClassId()));
    }

    @GetMapping("/students/{studentId}/results")
    public ResponseEntity<List<Result>> getStudentResults(@PathVariable Long studentId) {
        return ResponseEntity.ok(resultService.getResultsByStudent(studentId));
    }
}


