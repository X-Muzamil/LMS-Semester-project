package lms.util;

import lms.model.Student;
import lms.model.Teacher;
import lms.model.User;

public class SessionManager {

    private static User currentUser = null;
    private static Student currentStudent = null;
    private static Teacher currentTeacher = null;

    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static void setCurrentStudent(Student student) {
        currentStudent = student;
    }

    public static Student getCurrentStudent() {
        return currentStudent;
    }

    public static void setCurrentTeacher(Teacher teacher) {
        currentTeacher = teacher;
    }

    public static Teacher getCurrentTeacher() {
        return currentTeacher;
    }

    public static void clear() {
        currentUser = null;
        currentStudent = null;
        currentTeacher = null;
    }
}
