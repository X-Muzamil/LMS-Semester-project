# StudentLMS - University Learning Management System

Java 17+, Java Swing, MySQL, JDBC and Maven. Ten data structure and algorithm concepts are implemented by hand (no Collections Framework, no regex, no Stream API).

## Setup

1. Install JDK 17 or newer, Maven and MySQL 8.
2. Run the SQL script: `mysql -u root -p < database/student_lms.sql`
3. Open `src/main/resources/database.properties` and set your MySQL user and password.
4. Build and run:
   - `mvn compile exec:java`
   - or `mvn package` then `java -jar target/StudentLMS-1.0.jar`

## Default administrator

- Email: `admin1@gmail.com` (typing `admin1` is enough)
- Password: `Admin@123`

Teachers are created by the administrator. Students register themselves or are added by the administrator.

## Manual testing checklist

### Authentication
- [ ] Register with username only (`ali123`): @gmail.com is added automatically.
- [ ] Register with `ali@yahoo.com`, `abcdef`, `123456`, `ali 123`: each is rejected with a clear message.
- [ ] Register with a password lacking a letter, number, special character, or with fewer than 8 characters: rejected.
- [ ] Register with mismatching confirm password: rejected.
- [ ] Register the same email or roll number twice: rejected.
- [ ] Show checkbox reveals and hides the password.
- [ ] Login as admin, as a teacher and as a student: each opens its own dashboard.
- [ ] In the database, `users.password_hash` and `users.salt` are hex text, never the plain password.

### DSA concepts
- [ ] Dynamic Array: Admin > Students loads more than 4 students (array grows automatically).
- [ ] Singly Linked List: Admin > Enrollments, right table lists enrolled students; teacher dashboard shows students of a course.
- [ ] Doubly Linked List: Teacher > Attendance, Previous and Next move between students in both directions.
- [ ] Stack: mark 3 students, press Undo Last 3 times; each status goes back in reverse order. Undo stack counter updates.
- [ ] Queue: Admin > Enrollments, select 3 students, press Enroll Selected; the summary lists them in the order processed.
- [ ] Heap: Admin > Reports, choose Top 5 - Heap; top students appear in descending average.
- [ ] Hash Table: Admin > Students, search type Student ID; the student is found.
- [ ] Binary Search Tree: Admin > Students, press Show BST Traversal; Inorder shows roll numbers in sorted order, node count and height are displayed.
- [ ] Sorting: sort by Name, Roll Number and Marks with each of the four algorithms, ascending and descending; results are identical across algorithms.
- [ ] Searching: search by name (linear) and by roll number (binary) in Admin > Students.

### Administrator
- [ ] Dashboard counts change after adding students, teachers, courses and enrollments.
- [ ] Add, edit and delete a student, a teacher and a course; delete asks for confirmation.
- [ ] Assign a teacher to a course.
- [ ] Reports: Top 5 with Selection Sort and with Heap give the same students; full ranking works with all four sorts; course enrollment report shows counts.

### Teacher
- [ ] Dashboard lists assigned courses; selecting a course lists its students.
- [ ] Attendance: load a course and date, mark Present, Absent and Late, Save, reload the same date: statuses are kept. Change a status and Save again: it updates.
- [ ] Marks: enter marks, total, percentage, grade and GPA update; values above the limits (10, 10, 30, 50) are rejected; Save, reload and values remain.

### Student
- [ ] Dashboard shows enrolled courses, attendance percentage and GPA.
- [ ] My Courses shows courses with teachers.
- [ ] Attendance shows history and statistics per course.
- [ ] Marks and GPA shows breakdown, grade and overall GPA.
- [ ] Profile update works; Change Password works and the new password works at next login.
