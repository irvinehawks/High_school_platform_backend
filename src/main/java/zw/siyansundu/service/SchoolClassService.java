package zw.siyansundu.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import zw.siyansundu.dto.ClassDto;
import zw.siyansundu.dto.ClassEnrollmentDto;
import zw.siyansundu.dto.ClassWithDetailsDto;
import zw.siyansundu.dto.StudentDto;
import zw.siyansundu.dto.TeacherAssignmentDto;
import zw.siyansundu.entity.SchoolClass;
import zw.siyansundu.entity.Student;
import zw.siyansundu.entity.Teacher;
import zw.siyansundu.repository.SchoolClassRepository;
import zw.siyansundu.repository.StudentRepository;
import zw.siyansundu.repository.TeacherRepository;
import zw.siyansundu.repository.TeacherClassRepository;
import zw.siyansundu.service.SubjectService;
import zw.siyansundu.entity.TeacherClass;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class SchoolClassService {
    
    @Autowired
    private SchoolClassRepository schoolClassRepository;
    
    @Autowired
    private StudentRepository studentRepository;
    
    @Autowired
    private TeacherRepository teacherRepository;
    
    @Autowired
    private TeacherClassRepository teacherClassRepository;
    
    @Autowired
    private SubjectService subjectService;

    public List<SchoolClass> getAllClasses() {
        return schoolClassRepository.findAll();
    }

    public List<ClassDto> getAllClassesAsDto() {
        List<SchoolClass> classes = schoolClassRepository.findAll();
        return classes.stream()
                .map(this::convertToClassDto)
                .collect(Collectors.toList());
    }

    private ClassDto convertToClassDto(SchoolClass schoolClass) {
        ClassDto dto = new ClassDto();
        dto.setId(schoolClass.getId());
        dto.setClassName(schoolClass.getClassName());
        dto.setClassLevel(schoolClass.getClassLevel());
        dto.setDescription(schoolClass.getDescription());
        dto.setCapacity(schoolClass.getCapacity());
        dto.setIsActive(schoolClass.getIsActive());
        dto.setCreatedAt(schoolClass.getCreatedAt());
        dto.setUpdatedAt(schoolClass.getUpdatedAt());
        
        // Only include class teacher ID, not the full object to avoid circular references
        if (schoolClass.getClassTeacher() != null) {
            dto.setClassTeacherId(schoolClass.getClassTeacher().getId());
        }
        
        return dto;
    }

    public List<SchoolClass> getClassesByLevel(Integer level) {
        return schoolClassRepository.findByClassLevel(level);
    }

    public SchoolClass getClassById(Long id) {
        return schoolClassRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Class not found"));
    }

    public SchoolClass createClass(SchoolClass schoolClass) {
        if (schoolClassRepository.existsByClassName(schoolClass.getClassName())) {
            throw new RuntimeException("Class name already exists");
        }
        SchoolClass savedClass = schoolClassRepository.save(schoolClass);
        
        // Automatically assign all existing subjects to the new class
        subjectService.assignAllSubjectsToClass(savedClass.getId());
        
        return savedClass;
    }

    public SchoolClass updateClass(Long id, SchoolClass schoolClassDetails) {
        SchoolClass schoolClass = schoolClassRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Class not found"));

        schoolClass.setClassName(schoolClassDetails.getClassName());
        schoolClass.setClassLevel(schoolClassDetails.getClassLevel());
        schoolClass.setDescription(schoolClassDetails.getDescription());
        schoolClass.setCapacity(schoolClassDetails.getCapacity());

        return schoolClassRepository.save(schoolClass);
    }

    public void deleteClass(Long id) {
        SchoolClass schoolClass = schoolClassRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Class not found"));
        
        schoolClass.setIsActive(false);
        schoolClassRepository.save(schoolClass);
    }
    
    // Class enrollment methods
    public ClassEnrollmentDto enrollStudentInClass(ClassEnrollmentDto enrollmentDto) {
        Student student = studentRepository.findById(enrollmentDto.getStudentId())
                .orElseThrow(() -> new RuntimeException("Student not found"));
        
        SchoolClass schoolClass = schoolClassRepository.findById(enrollmentDto.getClassId())
                .orElseThrow(() -> new RuntimeException("Class not found"));
        
        // Check if class has capacity
        long currentStudentCount = studentRepository.countBySchoolClass(schoolClass);
        if (currentStudentCount >= schoolClass.getCapacity()) {
            throw new RuntimeException("Class is at full capacity");
        }
        
        // Enroll student in the class
        student.setSchoolClass(schoolClass);
        studentRepository.save(student);
        
        // Return enrollment details
        enrollmentDto.setStudentName(student.getFirstName() + " " + student.getLastName());
        enrollmentDto.setClassName(schoolClass.getClassName());
        enrollmentDto.setClassLevel("Level " + schoolClass.getClassLevel());
        
        return enrollmentDto;
    }
    
    public void removeStudentFromClass(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        
        student.setSchoolClass(null);
        studentRepository.save(student);
    }
    
    // Teacher assignment methods
    public TeacherAssignmentDto assignTeacherToClass(TeacherAssignmentDto assignmentDto) {
        Teacher teacher = teacherRepository.findById(assignmentDto.getTeacherId())
                .orElseThrow(() -> new RuntimeException("Teacher not found with ID: " + assignmentDto.getTeacherId()));
        
        SchoolClass schoolClass = schoolClassRepository.findById(assignmentDto.getClassId())
                .orElseThrow(() -> new RuntimeException("Class not found with ID: " + assignmentDto.getClassId()));
        
        // Assign teacher to class as class teacher
        schoolClass.setClassTeacher(teacher);
        SchoolClass savedClass = schoolClassRepository.save(schoolClass);
        
        // Also create TeacherClass assignment so teacher can create assignments/exams/timetables
        // Check if assignment already exists
        java.util.Optional<TeacherClass> existingAssignment = teacherClassRepository.findByTeacherIdAndSchoolClassId(
            teacher.getId(), schoolClass.getId());
        
        if (!existingAssignment.isPresent()) {
            TeacherClass teacherClass = new TeacherClass();
            teacherClass.setTeacher(teacher);
            teacherClass.setSchoolClass(schoolClass);
            teacherClass.setIsActive(true);
            teacherClassRepository.save(teacherClass);
        } else {
            // Reactivate if it was deactivated
            TeacherClass tc = existingAssignment.get();
            tc.setIsActive(true);
            teacherClassRepository.save(tc);
        }
        
        // Flush to ensure the database is updated immediately
        schoolClassRepository.flush();
        teacherClassRepository.flush();
        
        // Verify the assignment was saved correctly
        SchoolClass verifyClass = schoolClassRepository.findById(savedClass.getId())
                .orElseThrow(() -> new RuntimeException("Failed to verify class assignment"));
        if (verifyClass.getClassTeacher() == null || !verifyClass.getClassTeacher().getId().equals(teacher.getId())) {
            throw new RuntimeException("Failed to assign teacher to class - verification failed");
        }
        
        // Return assignment details
        assignmentDto.setTeacherName(teacher.getFirstName() + " " + teacher.getLastName());
        assignmentDto.setClassName(schoolClass.getClassName());
        assignmentDto.setClassLevel("Level " + schoolClass.getClassLevel());
        
        return assignmentDto;
    }
    
    // Assign teacher to class through TeacherClass relationship (without making them class teacher)
    public TeacherAssignmentDto assignTeacherToClassAsRegularTeacher(TeacherAssignmentDto assignmentDto) {
        Teacher teacher = teacherRepository.findById(assignmentDto.getTeacherId())
                .orElseThrow(() -> new RuntimeException("Teacher not found with ID: " + assignmentDto.getTeacherId()));
        
        SchoolClass schoolClass = schoolClassRepository.findById(assignmentDto.getClassId())
                .orElseThrow(() -> new RuntimeException("Class not found with ID: " + assignmentDto.getClassId()));
        
        // Check if assignment already exists
        java.util.Optional<TeacherClass> existingAssignment = teacherClassRepository.findByTeacherIdAndSchoolClassId(
            teacher.getId(), schoolClass.getId());
        
        TeacherClass teacherClass;
        if (existingAssignment.isPresent()) {
            teacherClass = existingAssignment.get();
            teacherClass.setIsActive(true);
        } else {
            teacherClass = new TeacherClass();
            teacherClass.setTeacher(teacher);
            teacherClass.setSchoolClass(schoolClass);
            teacherClass.setIsActive(true);
        }
        
        teacherClassRepository.save(teacherClass);
        teacherClassRepository.flush();
        
        // Return assignment details
        assignmentDto.setTeacherName(teacher.getFirstName() + " " + teacher.getLastName());
        assignmentDto.setClassName(schoolClass.getClassName());
        assignmentDto.setClassLevel("Level " + schoolClass.getClassLevel());
        
        return assignmentDto;
    }
    
    public void removeTeacherFromClass(Long classId) {
        SchoolClass schoolClass = schoolClassRepository.findById(classId)
                .orElseThrow(() -> new RuntimeException("Class not found"));
        
        // Remove class teacher assignment
        Teacher classTeacher = schoolClass.getClassTeacher();
        schoolClass.setClassTeacher(null);
        schoolClassRepository.save(schoolClass);
        
        // Also deactivate TeacherClass assignment if exists
        if (classTeacher != null) {
            java.util.Optional<TeacherClass> teacherClassAssignment = teacherClassRepository
                .findByTeacherIdAndSchoolClassId(classTeacher.getId(), classId);
            
            if (teacherClassAssignment.isPresent()) {
                TeacherClass tc = teacherClassAssignment.get();
                tc.setIsActive(false);
                teacherClassRepository.save(tc);
            }
        }
    }
    
    // Remove teacher from class through TeacherClass relationship only (without removing class teacher)
    public void removeTeacherFromClassAsRegularTeacher(Long teacherId, Long classId) {
        java.util.Optional<TeacherClass> teacherClassAssignment = teacherClassRepository
            .findByTeacherIdAndSchoolClassId(teacherId, classId);
        
        if (teacherClassAssignment.isPresent()) {
            TeacherClass tc = teacherClassAssignment.get();
            tc.setIsActive(false);
            teacherClassRepository.save(tc);
        } else {
            throw new RuntimeException("Teacher is not assigned to this class through TeacherClass relationship");
        }
    }
    
    // Get class with detailed information
    public ClassWithDetailsDto getClassWithDetails(Long classId) {
        SchoolClass schoolClass = schoolClassRepository.findById(classId)
                .orElseThrow(() -> new RuntimeException("Class not found"));
        
        ClassWithDetailsDto dto = new ClassWithDetailsDto();
        dto.setId(schoolClass.getId());
        dto.setClassName(schoolClass.getClassName());
        dto.setClassLevel(schoolClass.getClassLevel());
        dto.setDescription(schoolClass.getDescription());
        dto.setCapacity(schoolClass.getCapacity());
        dto.setIsActive(schoolClass.getIsActive());
        dto.setCreatedAt(schoolClass.getCreatedAt());
        dto.setUpdatedAt(schoolClass.getUpdatedAt());
        
        // Set class teacher information
        if (schoolClass.getClassTeacher() != null) {
            dto.setClassTeacherId(schoolClass.getClassTeacher().getId());
            dto.setClassTeacherName(schoolClass.getClassTeacher().getFirstName() + " " + schoolClass.getClassTeacher().getLastName());
            dto.setClassTeacherEmail(schoolClass.getClassTeacher().getEmail());
            dto.setClassTeacherSpecialization(schoolClass.getClassTeacher().getSpecialization());
        }
        
        // Get students in the class
        List<Student> students = studentRepository.findBySchoolClass(schoolClass);
        dto.setStudentCount(students.size());
        
        // Convert students to DTOs
        List<StudentDto> studentDtos = students.stream()
                .map(this::convertStudentToDto)
                .collect(Collectors.toList());
        dto.setStudents(studentDtos);
        
        return dto;
    }
    
    public List<ClassWithDetailsDto> getAllClassesWithDetails() {
        List<SchoolClass> classes = schoolClassRepository.findAll();
        return classes.stream()
                .map(this::convertToClassWithDetailsDto)
                .collect(Collectors.toList());
    }
    
    private ClassWithDetailsDto convertToClassWithDetailsDto(SchoolClass schoolClass) {
        ClassWithDetailsDto dto = new ClassWithDetailsDto();
        dto.setId(schoolClass.getId());
        dto.setClassName(schoolClass.getClassName());
        dto.setClassLevel(schoolClass.getClassLevel());
        dto.setDescription(schoolClass.getDescription());
        dto.setCapacity(schoolClass.getCapacity());
        dto.setIsActive(schoolClass.getIsActive());
        dto.setCreatedAt(schoolClass.getCreatedAt());
        dto.setUpdatedAt(schoolClass.getUpdatedAt());
        
        // Set class teacher information
        if (schoolClass.getClassTeacher() != null) {
            dto.setClassTeacherId(schoolClass.getClassTeacher().getId());
            dto.setClassTeacherName(schoolClass.getClassTeacher().getFirstName() + " " + schoolClass.getClassTeacher().getLastName());
            dto.setClassTeacherEmail(schoolClass.getClassTeacher().getEmail());
            dto.setClassTeacherSpecialization(schoolClass.getClassTeacher().getSpecialization());
        }
        
        // Get student count
        long studentCount = studentRepository.countBySchoolClass(schoolClass);
        dto.setStudentCount((int) studentCount);
        
        return dto;
    }
    
    private StudentDto convertStudentToDto(Student student) {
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
        dto.setEnrollmentDate(student.getEnrollmentDate());
        dto.setIsActive(student.getIsActive());
        dto.setCreatedAt(student.getCreatedAt());
        dto.setUpdatedAt(student.getUpdatedAt());
        
        if (student.getSchoolClass() != null) {
            dto.setClassId(student.getSchoolClass().getId());
            dto.setClassName(student.getSchoolClass().getClassName());
        }
        
        return dto;
    }
    
    public List<SchoolClass> getClassesWithoutTeacher() {
        return schoolClassRepository.findClassesWithoutTeacher();
    }
    
    public List<SchoolClass> getClassesWithTeacher() {
        return schoolClassRepository.findClassesWithTeacher();
    }
    
    public List<SchoolClass> getClassesByTeacher(Long teacherId) {
        System.out.println("SchoolClassService.getClassesByTeacher: Called with teacherId=" + teacherId);
        
        // Verify teacher exists
        if (teacherId == null) {
            System.err.println("SchoolClassService.getClassesByTeacher: teacherId is null");
            return List.of();
        }
        
        if (!teacherRepository.existsById(teacherId)) {
            System.err.println("SchoolClassService.getClassesByTeacher: Teacher with ID " + teacherId + " does not exist");
            // Return empty list instead of throwing exception - teacher might not have classes yet
            return List.of();
        }
        
        System.out.println("SchoolClassService.getClassesByTeacher: Teacher exists, querying classes...");
        
        try {
            java.util.Set<Long> classIds = new java.util.HashSet<>();
            java.util.List<SchoolClass> allAssignedClasses = new java.util.ArrayList<>();
            
            // 1. Get classes where teacher is class teacher
            List<SchoolClass> classTeacherClasses = schoolClassRepository.findByClassTeacherId(teacherId);
            System.out.println("SchoolClassService.getClassesByTeacher: Found " + (classTeacherClasses != null ? classTeacherClasses.size() : 0) + " classes where teacher is class teacher");
            
            if (classTeacherClasses != null && !classTeacherClasses.isEmpty()) {
                List<SchoolClass> activeClassTeacherClasses = classTeacherClasses.stream()
                    .filter(c -> c.getIsActive() == null || c.getIsActive())
                    .collect(Collectors.toList());
                
                for (SchoolClass cls : activeClassTeacherClasses) {
                    if (!classIds.contains(cls.getId())) {
                        classIds.add(cls.getId());
                        allAssignedClasses.add(cls);
                    }
                }
            }
            
            // 2. Get classes assigned through TeacherClass relationship
            List<TeacherClass> teacherClassAssignments = teacherClassRepository.findByTeacherIdAndIsActive(teacherId);
            System.out.println("SchoolClassService.getClassesByTeacher: Found " + (teacherClassAssignments != null ? teacherClassAssignments.size() : 0) + " teacher-class assignments");
            
            if (teacherClassAssignments != null && !teacherClassAssignments.isEmpty()) {
                for (TeacherClass tc : teacherClassAssignments) {
                    SchoolClass cls = tc.getSchoolClass();
                    if (cls != null && (cls.getIsActive() == null || cls.getIsActive())) {
                        if (!classIds.contains(cls.getId())) {
                            classIds.add(cls.getId());
                            allAssignedClasses.add(cls);
                        }
                    }
                }
            }
            
            System.out.println("SchoolClassService.getClassesByTeacher: Total unique classes assigned to teacher: " + allAssignedClasses.size());
            allAssignedClasses.forEach(c -> System.out.println("SchoolClassService.getClassesByTeacher: Assigned class - ID: " + c.getId() + ", Name: " + c.getClassName()));
            
            return allAssignedClasses;
        } catch (Exception e) {
            // Log the error for debugging but don't crash
            System.err.println("SchoolClassService.getClassesByTeacher: Error querying classes for teacher ID " + teacherId + ": " + e.getMessage());
            e.printStackTrace();
            return List.of();
        }
    }
    
    // Class advancement methods
    public ClassEnrollmentDto advanceStudentToNextLevel(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        
        if (student.getSchoolClass() == null) {
            throw new RuntimeException("Student is not currently assigned to a class");
        }
        
        SchoolClass currentClass = student.getSchoolClass();
        Integer currentLevel = currentClass.getClassLevel();
        
        // Find next level classes
        Integer nextLevel = currentLevel + 1;
        List<SchoolClass> nextLevelClasses = schoolClassRepository.findByClassLevelOrderByClassName(nextLevel);
        
        if (nextLevelClasses.isEmpty()) {
            throw new RuntimeException("No classes available for level " + nextLevel + ". Student is already at the highest level.");
        }
        
        // Determine which class in the next level to assign
        // If student is in Form 1A, assign to Form 2A, Form 1B -> Form 2B, etc.
        SchoolClass nextClass = determineNextClass(currentClass, nextLevelClasses);
        
        if (nextClass == null) {
            // If we can't determine, use the first available class
            nextClass = nextLevelClasses.get(0);
        }
        
        // Check capacity
        long currentStudentCount = studentRepository.countBySchoolClass(nextClass);
        if (currentStudentCount >= nextClass.getCapacity()) {
            throw new RuntimeException("Target class " + nextClass.getClassName() + " is at full capacity. Please choose a different class manually.");
        }
        
        // Advance student to next class
        student.setSchoolClass(nextClass);
        studentRepository.save(student);
        
        // Return enrollment details
        ClassEnrollmentDto enrollmentDto = new ClassEnrollmentDto();
        enrollmentDto.setStudentId(student.getId());
        enrollmentDto.setClassId(nextClass.getId());
        enrollmentDto.setStudentName(student.getFirstName() + " " + student.getLastName());
        enrollmentDto.setClassName(nextClass.getClassName());
        enrollmentDto.setClassLevel("Level " + nextClass.getClassLevel());
        
        return enrollmentDto;
    }
    
    public ClassEnrollmentDto advanceStudentToSpecificClass(Long studentId, Long targetClassId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        
        SchoolClass targetClass = schoolClassRepository.findById(targetClassId)
                .orElseThrow(() -> new RuntimeException("Target class not found"));
        
        // Check capacity
        long currentStudentCount = studentRepository.countBySchoolClass(targetClass);
        if (currentStudentCount >= targetClass.getCapacity()) {
            throw new RuntimeException("Target class " + targetClass.getClassName() + " is at full capacity");
        }
        
        // Assign student to target class
        student.setSchoolClass(targetClass);
        studentRepository.save(student);
        
        // Return enrollment details
        ClassEnrollmentDto enrollmentDto = new ClassEnrollmentDto();
        enrollmentDto.setStudentId(student.getId());
        enrollmentDto.setClassId(targetClass.getId());
        enrollmentDto.setStudentName(student.getFirstName() + " " + student.getLastName());
        enrollmentDto.setClassName(targetClass.getClassName());
        enrollmentDto.setClassLevel("Level " + targetClass.getClassLevel());
        
        return enrollmentDto;
    }
    
    private SchoolClass determineNextClass(SchoolClass currentClass, List<SchoolClass> nextLevelClasses) {
        String currentClassName = currentClass.getClassName();
        
        // Extract pattern from current class name (e.g., "Form 1A" -> "A", "Form 2B" -> "B")
        // Try to match the letter suffix
        String suffix = "";
        if (currentClassName.length() > 0) {
            char lastChar = currentClassName.charAt(currentClassName.length() - 1);
            if (Character.isLetter(lastChar)) {
                suffix = String.valueOf(lastChar);
            }
        }
        
        // Find matching class in next level with same suffix
        if (!suffix.isEmpty()) {
            for (SchoolClass nextClass : nextLevelClasses) {
                String nextClassName = nextClass.getClassName();
                if (nextClassName.endsWith(suffix)) {
                    return nextClass;
                }
            }
        }
        
        // If no match found, return first available
        return nextLevelClasses.isEmpty() ? null : nextLevelClasses.get(0);
    }
}





