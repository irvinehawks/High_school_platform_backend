package zw.siyansundu.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import zw.siyansundu.dto.TeacherDto;
import zw.siyansundu.entity.*;
import zw.siyansundu.repository.TeacherRepository;
import zw.siyansundu.repository.UserRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import zw.siyansundu.util.CredentialGenerator;

@Service
@Transactional
public class TeacherService {
    
    @Autowired
    private TeacherRepository teacherRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private AuthService authService;
    
    @Autowired
    private CredentialGenerator credentialGenerator;

    public List<TeacherDto> getAllTeachers() {
        return teacherRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public TeacherDto getTeacherById(Long id) {
        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));
        return convertToDto(teacher);
    }

    public Long getTeacherIdByUserId(Long userId) {
        return teacherRepository.findByUserId(userId)
                .map(Teacher::getId)
                .orElse(null);
    }

    public TeacherDto createTeacher(TeacherDto teacherDto) {
        // Check if employee number already exists
        if (teacherRepository.existsByEmployeeNumber(teacherDto.getEmployeeNumber())) {
            throw new RuntimeException("Employee number already exists");
        }

        Teacher teacher = new Teacher();
        teacher.setEmployeeNumber(teacherDto.getEmployeeNumber());
        teacher.setFirstName(teacherDto.getFirstName());
        teacher.setLastName(teacherDto.getLastName());
        teacher.setEmail(teacherDto.getEmail());
        teacher.setPhoneNumber(teacherDto.getPhoneNumber());
        teacher.setDateOfBirth(teacherDto.getDateOfBirth());
        teacher.setGender(teacherDto.getGender());
        teacher.setAddress(teacherDto.getAddress());
        teacher.setQualification(teacherDto.getQualification());
        teacher.setSpecialization(teacherDto.getSpecialization());
        teacher.setHireDate(teacherDto.getHireDate() != null ? 
                teacherDto.getHireDate() : LocalDate.now());
        teacher.setIsActive(true);

        // Create or auto-generate user account for teacher
        String username = teacherDto.getUsername();
        if (username == null || username.trim().isEmpty()) {
            username = credentialGenerator.generateUsername(
                teacher.getFirstName(),
                teacher.getLastName(),
                teacher.getEmployeeNumber(),
                candidate -> !userRepository.existsByUsername(candidate)
            );
        }
        String email = teacherDto.getEmail() != null ? teacherDto.getEmail() : 
                teacherDto.getEmployeeNumber() + "@siyansundu.edu";
        String password = teacherDto.getPassword();
        if (password == null || password.trim().isEmpty()) {
            password = credentialGenerator.generatePassword(12);
        }
        
        User user = authService.createUser(username, email, password, Role.TEACHER,
                teacherDto.getFirstName(), teacherDto.getLastName(), teacherDto.getPhoneNumber());
        
        // Set the user before saving the teacher
        teacher.setUser(user);
        Teacher savedTeacher = teacherRepository.save(teacher);

        TeacherDto response = convertToDto(savedTeacher);
        response.setUsername(username);
        response.setPassword(password);
        return response;
    }

    public TeacherDto updateTeacher(Long id, TeacherDto teacherDto) {
        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));

        // Update teacher details
        teacher.setFirstName(teacherDto.getFirstName());
        teacher.setLastName(teacherDto.getLastName());
        teacher.setEmail(teacherDto.getEmail());
        teacher.setPhoneNumber(teacherDto.getPhoneNumber());
        teacher.setDateOfBirth(teacherDto.getDateOfBirth());
        teacher.setGender(teacherDto.getGender());
        teacher.setAddress(teacherDto.getAddress());
        teacher.setQualification(teacherDto.getQualification());
        teacher.setSpecialization(teacherDto.getSpecialization());

        // Update isActive status if provided
        if (teacherDto.getIsActive() != null) {
            teacher.setIsActive(teacherDto.getIsActive());
            // Also update the associated user account status
            if (teacher.getUser() != null) {
                User user = teacher.getUser();
                user.setIsActive(teacherDto.getIsActive());
                user.setUpdatedAt(java.time.LocalDateTime.now());
                userRepository.save(user);
            }
        }

        Teacher updatedTeacher = teacherRepository.save(teacher);
        return convertToDto(updatedTeacher);
    }

    public TeacherDto updateTeacherStatus(Long id, Boolean isActive) {
        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));
        
        teacher.setIsActive(isActive);
        teacherRepository.save(teacher);
        
        // Also update the associated user account status
        if (teacher.getUser() != null) {
            User user = teacher.getUser();
            user.setIsActive(isActive);
            user.setUpdatedAt(java.time.LocalDateTime.now());
            userRepository.save(user);
        }
        
        return convertToDto(teacher);
    }

    public void deleteTeacher(Long id) {
        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));
        
        // Deactivate teacher
        teacher.setIsActive(false);
        teacherRepository.save(teacher);
        
        // Also deactivate the associated user account
        if (teacher.getUser() != null) {
            User user = teacher.getUser();
            user.setIsActive(false);
            user.setUpdatedAt(java.time.LocalDateTime.now());
            userRepository.save(user);
        }
    }

    public List<TeacherDto> searchTeachers(String name) {
        return teacherRepository.findByNameContaining(name).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<TeacherDto> getActiveTeachers() {
        return teacherRepository.findByIsActive(true).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    private TeacherDto convertToDto(Teacher teacher) {
        TeacherDto dto = new TeacherDto();
        dto.setId(teacher.getId());
        dto.setEmployeeNumber(teacher.getEmployeeNumber());
        dto.setFirstName(teacher.getFirstName());
        dto.setLastName(teacher.getLastName());
        dto.setEmail(teacher.getEmail());
        dto.setPhoneNumber(teacher.getPhoneNumber());
        dto.setDateOfBirth(teacher.getDateOfBirth());
        dto.setGender(teacher.getGender());
        dto.setAddress(teacher.getAddress());
        dto.setQualification(teacher.getQualification());
        dto.setSpecialization(teacher.getSpecialization());
        dto.setHireDate(teacher.getHireDate());
        dto.setIsActive(teacher.getIsActive());
        
        // Include username from User entity
        if (teacher.getUser() != null) {
            dto.setUsername(teacher.getUser().getUsername());
        }
        
        // Include assigned classes information
        if (teacher.getAssignedClasses() != null) {
            List<TeacherDto.ClassInfo> classInfos = teacher.getAssignedClasses().stream()
                    .map(this::convertToClassInfo)
                    .collect(Collectors.toList());
            dto.setAssignedClasses(classInfos);
            dto.setAssignedClassCount(classInfos.size());
        } else {
            dto.setAssignedClassCount(0);
        }
        
        return dto;
    }
    
    public List<TeacherDto> getAssignedTeachers() {
        return teacherRepository.findAssignedTeachers().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public List<TeacherDto> getTeachersWithClasses() {
        return teacherRepository.findAll().stream()
                .map(this::convertToDtoWithClasses)
                .collect(Collectors.toList());
    }
    
    public TeacherDto getTeacherWithClasses(Long id) {
        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));
        return convertToDtoWithClasses(teacher);
    }
    
    private TeacherDto convertToDtoWithClasses(Teacher teacher) {
        TeacherDto dto = convertToDto(teacher);
        
        // Eagerly fetch assigned classes
        if (teacher.getAssignedClasses() != null) {
            List<TeacherDto.ClassInfo> classInfos = teacher.getAssignedClasses().stream()
                    .map(this::convertToClassInfo)
                    .collect(Collectors.toList());
            dto.setAssignedClasses(classInfos);
            dto.setAssignedClassCount(classInfos.size());
        } else {
            dto.setAssignedClassCount(0);
        }
        
        return dto;
    }
    
    private TeacherDto.ClassInfo convertToClassInfo(SchoolClass schoolClass) {
        TeacherDto.ClassInfo classInfo = new TeacherDto.ClassInfo();
        classInfo.setId(schoolClass.getId());
        classInfo.setClassName(schoolClass.getClassName());
        classInfo.setClassLevel(schoolClass.getClassLevel());
        classInfo.setDescription(schoolClass.getDescription());
        classInfo.setCapacity(schoolClass.getCapacity());
        classInfo.setIsActive(schoolClass.getIsActive());
        return classInfo;
    }
}

