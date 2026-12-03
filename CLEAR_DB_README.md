# Clear Database Data

This guide explains how to clear all data from the H2 database while preserving the schema and table structure.

## Quick Start

### Option 1: Using PowerShell Script (Recommended)

1. **Start your backend application** (if not already running):
   ```powershell
   ./mvnw spring-boot:run
   ```

2. **Run the clear database script**:
   ```powershell
   .\clear-db.ps1
   ```

3. **Follow the on-screen instructions** to:
   - Open H2 Console in your browser
   - Connect to the database
   - Execute the SQL commands

### Option 2: Manual H2 Console Method

1. **Start your backend application**:
   ```powershell
   ./mvnw spring-boot:run
   ```

2. **Open H2 Console** in your browser:
   ```
   http://localhost:8080/h2-console
   ```

3. **Connect with these settings**:
   - **JDBC URL**: `jdbc:h2:file:./data/siyansundu_db`
   - **Username**: `sa`
   - **Password**: `password`

4. **Execute the SQL script**:
   - Open `clear-db-data.sql` file
   - Copy all the SQL commands
   - Paste into H2 Console
   - Click **Run**

### Option 3: Direct SQL Execution

If you prefer to execute SQL directly:

1. Open H2 Console: `http://localhost:8080/h2-console`
2. Connect with the credentials above
3. Copy and paste these commands:

```sql
SET REFERENTIAL_INTEGRITY FALSE;

DELETE FROM assignment_submissions;
DELETE FROM results;
DELETE FROM parent_students;
DELETE FROM student_subjects;
DELETE FROM class_subjects;
DELETE FROM teacher_subjects;
DELETE FROM teacher_classes;
DELETE FROM assignments;
DELETE FROM exams;
DELETE FROM timetables;
DELETE FROM students;
DELETE FROM teachers;
DELETE FROM parents;
DELETE FROM school_classes;
DELETE FROM subjects;
DELETE FROM users;

SET REFERENTIAL_INTEGRITY TRUE;
```

## What Gets Cleared

This will delete all records from these tables:
- `assignment_submissions` - Student assignment submissions
- `results` - Exam results
- `assignments` - Assignment details
- `exams` - Exam information
- `timetables` - Class schedules
- `students` - Student records
- `teachers` - Teacher records
- `parents` - Parent records
- `school_classes` - Class information
- `subjects` - Subject information
- `users` - User accounts
- Junction tables (parent_students, student_subjects, class_subjects, teacher_subjects, teacher_classes)

## What Gets Preserved

- ✅ All table structures and schemas
- ✅ Foreign key relationships
- ✅ Indexes and constraints
- ✅ Database configuration

## After Clearing

1. **Restart your backend** (if needed)
2. **Default admin account will be recreated**:
   - Username: `admin`
   - Password: `admin123`
3. **Start adding fresh data** through your application

## Important Notes

- ⚠️ **Make sure your backend is running** before accessing H2 Console
- ⚠️ **Backup your data** if needed before clearing (copy the `data/siyansundu_db.mv.db` file)
- ⚠️ This action **cannot be undone** - all data will be permanently deleted
- ✅ The database schema will be automatically recreated if needed when you restart the backend

## Troubleshooting

### H2 Console not accessible?
- Make sure backend is running on port 8080
- Check `application.properties` has `spring.h2.console.enabled=true`

### Foreign key constraint errors?
- The SQL script disables referential integrity temporarily
- If you get errors, make sure you're running the full script, not partial commands

### Database locked?
- Stop your backend application before clearing
- Or use the H2 Console method while backend is running (it handles locks better)

