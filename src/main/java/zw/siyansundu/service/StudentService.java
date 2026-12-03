package zw.siyansundu.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import zw.siyansundu.dto.StudentDto;
import zw.siyansundu.dto.SubjectDto;
import zw.siyansundu.entity.*;
import zw.siyansundu.repository.SchoolClassRepository;
import zw.siyansundu.repository.StudentRepository;
import zw.siyansundu.repository.TeacherRepository;
import zw.siyansundu.repository.UserRepository;
import zw.siyansundu.util.CredentialGenerator;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class StudentService {
    
    @Autowired
    private StudentRepository studentRepository;
    
    @Autowired
    private SchoolClassRepository schoolClassRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private AuthService authService;
    
    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private CredentialGenerator credentialGenerator;
    
    @Autowired
    private SubjectService subjectService;

    public List<StudentDto> getAllStudents() {
        return studentRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<StudentDto> getStudentsByClass(Long classId) {
        SchoolClass schoolClass = schoolClassRepository.findById(classId)
                .orElseThrow(() -> new RuntimeException("Class not found"));
        
        return studentRepository.findBySchoolClass(schoolClass).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public StudentDto getStudentById(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        return convertToDto(student);
    }

    public StudentDto createStudent(StudentDto studentDto) {
        // Check if student number already exists
        if (studentRepository.existsByStudentNumber(studentDto.getStudentNumber())) {
            throw new RuntimeException("Student number already exists");
        }

        SchoolClass schoolClass = schoolClassRepository.findById(studentDto.getClassId())
                .orElseThrow(() -> new RuntimeException("Class not found"));

        Student student = new Student();
        student.setStudentNumber(studentDto.getStudentNumber());
        student.setFirstName(studentDto.getFirstName());
        student.setLastName(studentDto.getLastName());
        student.setEmail(studentDto.getEmail());
        student.setPhoneNumber(studentDto.getPhoneNumber());
        student.setDateOfBirth(studentDto.getDateOfBirth());
        student.setGender(studentDto.getGender());
        student.setAddress(studentDto.getAddress());
        student.setParentName(studentDto.getParentName());
        student.setParentPhone(studentDto.getParentPhone());
        student.setParentEmail(studentDto.getParentEmail());
        student.setSchoolClass(schoolClass);
        student.setEnrollmentDate(studentDto.getEnrollmentDate() != null ? 
                studentDto.getEnrollmentDate() : LocalDate.now());
        student.setIsActive(true);

        // Create or auto-generate user account for student
        String username = studentDto.getUsername();
        if (username == null || username.trim().isEmpty()) {
            username = credentialGenerator.generateUsername(
                student.getFirstName(),
                student.getLastName(),
                student.getStudentNumber(),
                candidate -> !userRepository.existsByUsername(candidate)
            );
        }
        String email = studentDto.getEmail() != null ? studentDto.getEmail() : 
                studentDto.getStudentNumber() + "@siyansundu.edu";
        String password = studentDto.getPassword();
        if (password == null || password.trim().isEmpty()) {
            password = credentialGenerator.generatePassword(12);
        }
        
        User user = authService.createUser(username, email, password, Role.STUDENT,
                studentDto.getFirstName(), studentDto.getLastName(), studentDto.getPhoneNumber());
        
        // Set the user before saving the student
        student.setUser(user);
        Student savedStudent = studentRepository.save(student);

        // Enroll student in subjects if provided
        if (studentDto.getSubjectIds() != null && !studentDto.getSubjectIds().isEmpty()) {
            try {
                subjectService.enrollStudentInSubjects(savedStudent.getId(), studentDto.getSubjectIds());
            } catch (Exception e) {
                System.err.println("Error enrolling student in subjects: " + e.getMessage());
                // Don't fail registration if subject enrollment fails
            }
        } else {
            // If no subjects specified, enroll in compulsory subjects for the class
            try {
                List<SubjectDto> compulsorySubjects = subjectService.getCompulsorySubjectsForClass(studentDto.getClassId());
                if (!compulsorySubjects.isEmpty()) {
                    List<Long> compulsorySubjectIds = compulsorySubjects.stream()
                            .map(SubjectDto::getId)
                            .collect(Collectors.toList());
                    subjectService.enrollStudentInSubjects(savedStudent.getId(), compulsorySubjectIds);
                }
            } catch (Exception e) {
                System.err.println("Error auto-enrolling student in compulsory subjects: " + e.getMessage());
            }
        }

        // Return DTO with generated credentials (password only on create response)
        StudentDto response = convertToDto(savedStudent);
        response.setUsername(username);
        response.setPassword(password);
        return response;
    }

    public StudentDto updateStudent(Long id, StudentDto studentDto) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        // Update student details
        student.setFirstName(studentDto.getFirstName());
        student.setLastName(studentDto.getLastName());
        student.setEmail(studentDto.getEmail());
        student.setPhoneNumber(studentDto.getPhoneNumber());
        student.setDateOfBirth(studentDto.getDateOfBirth());
        student.setGender(studentDto.getGender());
        student.setAddress(studentDto.getAddress());
        student.setParentName(studentDto.getParentName());
        student.setParentPhone(studentDto.getParentPhone());
        student.setParentEmail(studentDto.getParentEmail());
        
        // Update isActive status if provided
        if (studentDto.getIsActive() != null) {
            student.setIsActive(studentDto.getIsActive());
            // Also update the associated user account status
            if (student.getUser() != null) {
                User user = student.getUser();
                user.setIsActive(studentDto.getIsActive());
                user.setUpdatedAt(java.time.LocalDateTime.now());
                userRepository.save(user);
            }
        }
        
        if (studentDto.getClassId() != null && !studentDto.getClassId().equals(student.getSchoolClass().getId())) {
            SchoolClass schoolClass = schoolClassRepository.findById(studentDto.getClassId())
                    .orElseThrow(() -> new RuntimeException("Class not found"));
            student.setSchoolClass(schoolClass);
        }

        Student updatedStudent = studentRepository.save(student);
        return convertToDto(updatedStudent);
    }

    public StudentDto updateStudentStatus(Long id, Boolean isActive) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        
        student.setIsActive(isActive);
        studentRepository.save(student);
        
        // Also update the associated user account status
        if (student.getUser() != null) {
            User user = student.getUser();
            user.setIsActive(isActive);
            user.setUpdatedAt(java.time.LocalDateTime.now());
            userRepository.save(user);
        }
        
        return convertToDto(student);
    }

    public void deleteStudent(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        
        // Deactivate instead of hard delete
        student.setIsActive(false);
        studentRepository.save(student);
    }

    public List<StudentDto> searchStudents(String name) {
        return studentRepository.findByNameContaining(name).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public Long getStudentIdByUserId(Long userId) {
        try {
            if (userId == null) {
                System.err.println("getStudentIdByUserId: userId is null");
                return null;
            }
            System.out.println("getStudentIdByUserId: Looking up student for userId=" + userId);
            Optional<Student> studentOpt = studentRepository.findByUserId(userId);
            if (studentOpt.isPresent()) {
                Long studentId = studentOpt.get().getId();
                System.out.println("getStudentIdByUserId: Found studentId=" + studentId + " for userId=" + userId);
                return studentId;
            } else {
                System.err.println("getStudentIdByUserId: No student found for userId=" + userId);
                return null;
            }
        } catch (Exception e) {
            System.err.println("getStudentIdByUserId: Error looking up student for userId=" + userId + ": " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    public List<StudentDto> getStudentsByTeacher(Long teacherId) {
        if (teacherId == null) {
            System.err.println("getStudentsByTeacher: teacherId is null");
            return List.of();
        }
        
        System.out.println("getStudentsByTeacher: Looking for students assigned to teacher ID: " + teacherId);
        
        // Get all classes assigned to this teacher
        List<SchoolClass> assignedClasses = schoolClassRepository.findByClassTeacherId(teacherId);
        System.out.println("getStudentsByTeacher: Found " + (assignedClasses != null ? assignedClasses.size() : 0) + " assigned classes");
        
        if (assignedClasses == null || assignedClasses.isEmpty()) {
            System.err.println("getStudentsByTeacher: No classes assigned to teacher ID " + teacherId);
            return List.of();
        }
        
        // Extract class IDs for efficient querying
        List<Long> classIds = assignedClasses.stream()
                .map(SchoolClass::getId)
                .filter(id -> id != null)
                .collect(Collectors.toList());
        
        System.out.println("getStudentsByTeacher: Querying students for class IDs: " + classIds);
        
        if (classIds.isEmpty()) {
            System.err.println("getStudentsByTeacher: No valid class IDs found");
            return List.of();
        }
        
        // Get all active students from these classes using efficient query
        List<Student> students;
        try {
            students = studentRepository.findByClassIdsAndActiveWithFetch(classIds);
        } catch (Exception e) {
            System.err.println("getStudentsByTeacher: Error with fetch query, trying without fetch: " + e.getMessage());
            e.printStackTrace();
            // Fallback to query without fetch
            students = studentRepository.findByClassIdsAndActive(classIds);
        }
        
        System.out.println("getStudentsByTeacher: Found " + (students != null ? students.size() : 0) + " students");
        
        if (students == null || students.isEmpty()) {
            System.err.println("getStudentsByTeacher: No students found in assigned classes");
            return List.of();
        }
        
        // Convert to DTOs
        List<StudentDto> result = students.stream()
                .filter(student -> student != null && Boolean.TRUE.equals(student.getIsActive()))
                .map(this::convertToDto)
                .distinct()
                .collect(Collectors.toList());
        
        System.out.println("getStudentsByTeacher: Returning " + result.size() + " student DTOs");
        return result;
    }

    private StudentDto convertToDto(Student student) {
        StudentDto dto = new StudentDto();
        dto.setId(student.getId());
        dto.setStudentNumber(student.getStudentNumber());
        dto.setFirstName(student.getFirstName());
        dto.setLastName(student.getLastName());
        dto.setEmail(student.getEmail());
        dto.setPhoneNumber(student.getPhoneNumber());
        dto.setDateOfBirth(student.getDateOfBirth());
        dto.setGender(student.getGender());
        dto.setAddress(student.getAddress());
        dto.setParentName(student.getParentName());
        dto.setParentPhone(student.getParentPhone());
        dto.setParentEmail(student.getParentEmail());
        
        // Handle schoolClass - it might be null or lazy loaded
        if (student.getSchoolClass() != null) {
            dto.setClassId(student.getSchoolClass().getId());
            dto.setClassName(student.getSchoolClass().getClassName());
        }
        
        dto.setEnrollmentDate(student.getEnrollmentDate());
        dto.setIsActive(student.getIsActive());
        dto.setCreatedAt(student.getCreatedAt());
        dto.setUpdatedAt(student.getUpdatedAt());
        dto.setStudentPin(student.getStudentPin()); // Include student PIN
        
        // Include username from User entity
        if (student.getUser() != null) {
            dto.setUsername(student.getUser().getUsername());
        }
        
        return dto;
    }
}





