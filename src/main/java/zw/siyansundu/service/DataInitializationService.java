package zw.siyansundu.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;
import zw.siyansundu.entity.*;
import zw.siyansundu.repository.SchoolClassRepository;

@Service
public class DataInitializationService implements CommandLineRunner {
    
    private static final Logger logger = LoggerFactory.getLogger(DataInitializationService.class);
    
    @Autowired
    private SchoolClassService schoolClassService;
    
    @Autowired
    private AuthService authService;
    
    @Autowired
    private SubjectService subjectService;
    
    @Autowired
    private SchoolClassRepository schoolClassRepository;

    @Override
    public void run(String... args) throws Exception {
        initializeData();
    }

    private void initializeData() {
        logger.info("Initializing application data...");
        
        // Create default admin user
        try {
            logger.info("Creating default admin user...");
            authService.createUser("admin", "admin@siyansundu.edu", "admin123", Role.ADMIN,
                    "System", "Administrator", "1234567890");
            logger.info("Default admin user created successfully");
        } catch (Exception e) {
            logger.info("Admin user already exists: {}", e.getMessage());
        }

        // Create school classes (Form 1 to Form 6) - must be created before subjects are assigned
        createSchoolClasses();

        // Auto-seed compulsory ZIMSEC subjects (7 core subjects)
        // Note: This must come after classes are created so subjects can be assigned to classes
        try {
            logger.info("Initializing compulsory ZIMSEC subjects...");
            subjectService.initializeCompulsorySubjects();
            
            // Automatically assign all subjects (including compulsory ones) to all classes
            logger.info("Assigning all subjects to all classes...");
            subjectService.assignAllSubjectsToAllClasses();
            
            logger.info("Compulsory ZIMSEC subjects initialized and assigned to all classes successfully");
        } catch (Exception e) {
            logger.warn("Error initializing compulsory subjects: {}", e.getMessage());
        }

        // No student/staff seeding. They are created via browser signup like teacher.

        logger.info("Data initialization completed");
    }

    private void createSchoolClasses() {
        String[] classNames = {"Form 1A", "Form 1B", "Form 2A", "Form 2B", "Form 3A", "Form 3B", 
                              "Form 4A", "Form 4B", "Form 5A", "Form 5B", "Form 6A", "Form 6B"};
        
        for (int i = 0; i < classNames.length; i++) {
            try {
                SchoolClass schoolClass = new SchoolClass();
                schoolClass.setClassName(classNames[i]);
                schoolClass.setClassLevel((i / 2) + 1); // 1, 1, 2, 2, 3, 3, etc.
                schoolClass.setDescription("Class " + classNames[i]);
                schoolClass.setCapacity(30);
                schoolClass.setIsActive(true); // Explicitly set as active
                schoolClassService.createClass(schoolClass);
                logger.info("Created class: {}", classNames[i]);
            } catch (Exception e) {
                logger.debug("Class {} already exists or error creating: {}", classNames[i], e.getMessage());
                // Class already exists - try to update it to ensure it's active
                try {
                    SchoolClass existingClass = schoolClassRepository.findByClassName(classNames[i]).orElse(null);
                    if (existingClass != null && (existingClass.getIsActive() == null || !existingClass.getIsActive())) {
                        existingClass.setIsActive(true);
                        schoolClassRepository.save(existingClass);
                        logger.info("Updated class {} to be active", classNames[i]);
                    }
                } catch (Exception updateException) {
                    logger.debug("Could not update class {}: {}", classNames[i], updateException.getMessage());
                }
            }
        }
    }
}


