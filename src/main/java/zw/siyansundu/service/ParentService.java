package zw.siyansundu.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import zw.siyansundu.dto.ParentDto;
import zw.siyansundu.entity.*;
import zw.siyansundu.repository.*;
import zw.siyansundu.util.CredentialGenerator;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ParentService {
    
    @Autowired
    private ParentRepository parentRepository;
    
    @Autowired
    private ParentStudentRepository parentStudentRepository;
    
    @Autowired
    private StudentRepository studentRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private AuthService authService;
    
    @Autowired
    private CredentialGenerator credentialGenerator;

    public List<ParentDto> getAllParents() {
        return parentRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public ParentDto getParentById(Long id) {
        Parent parent = parentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Parent not found"));
        return convertToDto(parent);
    }

    public Long getParentIdByUserId(Long userId) {
        return parentRepository.findByUserId(userId)
                .map(Parent::getId)
                .orElse(null);
    }

    public ParentDto createParent(ParentDto parentDto) {
        // Validate that student numbers are provided
        if (parentDto.getStudentNumbers() == null || parentDto.getStudentNumbers().isEmpty()) {
            throw new RuntimeException("At least one student number must be provided");
        }

        // Create parent entity
        Parent parent = new Parent();
        parent.setFirstName(parentDto.getFirstName());
        parent.setLastName(parentDto.getLastName());
        parent.setEmail(parentDto.getEmail());
        parent.setPhoneNumber(parentDto.getPhoneNumber());
        parent.setAddress(parentDto.getAddress());
        parent.setRelationshipType(parentDto.getRelationshipType());
        parent.setIsActive(true);

        // Create or auto-generate user account for parent
        String username = parentDto.getUsername();
        if (username == null || username.trim().isEmpty()) {
            username = credentialGenerator.generateUsername(
                parent.getFirstName(),
                parent.getLastName(),
                null, // No employee/student number for parents
                candidate -> !userRepository.existsByUsername(candidate)
            );
        }
        String email = parentDto.getEmail() != null ? parentDto.getEmail() : 
                username + "@siyansundu.edu";
        String password = parentDto.getPassword();
        if (password == null || password.trim().isEmpty()) {
            password = credentialGenerator.generatePassword(12);
        }
        
        User user = authService.createUser(username, email, password, Role.PARENT,
                parentDto.getFirstName(), parentDto.getLastName(), parentDto.getPhoneNumber());
        
        // Set the user before saving the parent
        parent.setUser(user);
        Parent savedParent = parentRepository.save(parent);

        // Link parent to students by student number
        for (String studentNumber : parentDto.getStudentNumbers()) {
            Student student = studentRepository.findByStudentNumber(studentNumber)
                    .orElseThrow(() -> new RuntimeException("Student with number " + studentNumber + " not found"));
            
            // Check if relationship already exists
            ParentStudent existingLink = parentStudentRepository
                    .findByParentIdAndStudentId(savedParent.getId(), student.getId())
                    .orElse(null);
            
            if (existingLink == null) {
                ParentStudent parentStudent = new ParentStudent();
                parentStudent.setParent(savedParent);
                parentStudent.setStudent(student);
                parentStudent.setRelationshipType(parentDto.getRelationshipType());
                parentStudentRepository.save(parentStudent);
            }
        }

        // Return DTO with generated credentials
        ParentDto response = convertToDto(savedParent);
        response.setUsername(username);
        response.setPassword(password);
        return response;
    }

    public ParentDto updateParent(Long id, ParentDto parentDto) {
        Parent parent = parentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Parent not found"));

        // Update parent details
        parent.setFirstName(parentDto.getFirstName());
        parent.setLastName(parentDto.getLastName());
        parent.setEmail(parentDto.getEmail());
        parent.setPhoneNumber(parentDto.getPhoneNumber());
        parent.setAddress(parentDto.getAddress());
        parent.setRelationshipType(parentDto.getRelationshipType());

        // Update isActive status if provided
        if (parentDto.getIsActive() != null) {
            parent.setIsActive(parentDto.getIsActive());
            // Also update the associated user account status
            if (parent.getUser() != null) {
                User user = parent.getUser();
                user.setIsActive(parentDto.getIsActive());
                user.setUpdatedAt(LocalDateTime.now());
                userRepository.save(user);
            }
        }

        // Update student links if provided
        if (parentDto.getStudentNumbers() != null && !parentDto.getStudentNumbers().isEmpty()) {
            // Remove existing links
            List<ParentStudent> existingLinks = parentStudentRepository.findByParentId(id);
            parentStudentRepository.deleteAll(existingLinks);

            // Create new links
            for (String studentNumber : parentDto.getStudentNumbers()) {
                Student student = studentRepository.findByStudentNumber(studentNumber)
                        .orElseThrow(() -> new RuntimeException("Student with number " + studentNumber + " not found"));
                
                ParentStudent parentStudent = new ParentStudent();
                parentStudent.setParent(parent);
                parentStudent.setStudent(student);
                parentStudent.setRelationshipType(parentDto.getRelationshipType());
                parentStudentRepository.save(parentStudent);
            }
        }

        Parent updatedParent = parentRepository.save(parent);
        return convertToDto(updatedParent);
    }

    public ParentDto updateParentStatus(Long id, Boolean isActive) {
        Parent parent = parentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Parent not found"));
        
        parent.setIsActive(isActive);
        parentRepository.save(parent);
        
        // Also update the associated user account status
        if (parent.getUser() != null) {
            User user = parent.getUser();
            user.setIsActive(isActive);
            user.setUpdatedAt(LocalDateTime.now());
            userRepository.save(user);
        }
        
        return convertToDto(parent);
    }

    public void deleteParent(Long id) {
        Parent parent = parentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Parent not found"));
        
        // Deactivate parent
        parent.setIsActive(false);
        parentRepository.save(parent);
        
        // Also deactivate the associated user account
        if (parent.getUser() != null) {
            User user = parent.getUser();
            user.setIsActive(false);
            user.setUpdatedAt(LocalDateTime.now());
            userRepository.save(user);
        }
    }

    public List<ParentDto> searchParents(String name) {
        return parentRepository.findByNameContaining(name).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<ParentDto> getActiveParents() {
        return parentRepository.findByIsActive(true).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    private ParentDto convertToDto(Parent parent) {
        ParentDto dto = new ParentDto();
        dto.setId(parent.getId());
        dto.setFirstName(parent.getFirstName());
        dto.setLastName(parent.getLastName());
        dto.setEmail(parent.getEmail());
        dto.setPhoneNumber(parent.getPhoneNumber());
        dto.setAddress(parent.getAddress());
        dto.setRelationshipType(parent.getRelationshipType());
        dto.setIsActive(parent.getIsActive());
        dto.setCreatedAt(parent.getCreatedAt());
        dto.setUpdatedAt(parent.getUpdatedAt());
        
        // Include username from User entity
        if (parent.getUser() != null) {
            dto.setUsername(parent.getUser().getUsername());
        }
        
        // Include linked students information
        if (parent.getParentStudents() != null && !parent.getParentStudents().isEmpty()) {
            List<ParentDto.StudentInfo> studentInfos = parent.getParentStudents().stream()
                    .map(ps -> {
                        ParentDto.StudentInfo info = new ParentDto.StudentInfo();
                        Student student = ps.getStudent();
                        info.setId(student.getId());
                        info.setStudentNumber(student.getStudentNumber());
                        info.setFirstName(student.getFirstName());
                        info.setLastName(student.getLastName());
                        if (student.getSchoolClass() != null) {
                            info.setClassName(student.getSchoolClass().getClassName());
                        }
                        info.setRelationshipType(ps.getRelationshipType());
                        return info;
                    })
                    .collect(Collectors.toList());
            dto.setStudents(studentInfos);
        }
        
        return dto;
    }
}

