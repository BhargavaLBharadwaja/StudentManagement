package com.demo1.StudentManagement;



import java.util.List;
import java.util.Scanner;

import com.demo1.StudentManagement.dao.CourseDAO;
import com.demo1.StudentManagement.dao.StudentDAO;
import com.demo1.StudentManagement.entity.Course;
import com.demo1.StudentManagement.entity.Student;
import com.demo1.StudentManagement.util.HibernateUtil;

/**
 * Entry point for the Student Management System.
 *
 * Provides a command-line menu to perform CRUD operations on
 * students and courses, plus course-enrollment management.
 *
 * Run with:
 *   mvn package -q
 *   java -jar target/student-management-1.0-SNAPSHOT-jar-with-dependencies.jar
 */
public class App {

    private static final StudentDAO studentDAO = new StudentDAO();
    private static final CourseDAO  courseDAO  = new CourseDAO();
    private static final Scanner    scanner    = new Scanner(System.in);

    // ═══════════════════════════════════════════════════════════════════════
    //  MAIN MENU
    // ═══════════════════════════════════════════════════════════════════════

    public static void main(String[] args) {
        printBanner();

        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = readInt("Enter choice: ");

            switch (choice) {
                case 1  -> studentMenu();
                case 2  -> courseMenu();
                case 3  -> enrollMenu();
                case 0  -> running = false;
                default -> System.out.println("  ⚠  Invalid option. Try again.\n");
            }
        }

        HibernateUtil.shutdown();
        System.out.println("\n  Goodbye! 👋\n");
    }

    private static void printBanner() {
        System.out.println("""
                ╔══════════════════════════════════════════════════╗
                ║       STUDENT MANAGEMENT SYSTEM  (Hibernate)     ║
                ╚══════════════════════════════════════════════════╝
                """);
    }

    private static void printMainMenu() {
        System.out.println("""
                ┌─────────────────────────────┐
                │         MAIN  MENU          │
                ├─────────────────────────────┤
                │  1. Student Operations      │
                │  2. Course  Operations      │
                │  3. Enroll Student in Course│
                │  0. Exit                    │
                └─────────────────────────────┘""");
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  STUDENT SUBMENU
    // ═══════════════════════════════════════════════════════════════════════

    private static void studentMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("""
                    \n┌─────────────────────────────┐
                    │       STUDENT  MENU         │
                    ├─────────────────────────────┤
                    │  1. Add  Student            │
                    │  2. List All Students       │
                    │  3. Update Student          │
                    │  4. Delete Student          │
                    │  0. ← Back                  │
                    └─────────────────────────────┘""");

            int choice = readInt("Enter choice: ");
            switch (choice) {
                case 1  -> addStudent();
                case 2  -> listStudents();
                case 3  -> updateStudent();
                case 4  -> deleteStudent();
                case 0  -> back = true;
                default -> System.out.println("  ⚠  Invalid option.\n");
            }
        }
    }

    private static void addStudent() {
        System.out.println("\n── Add New Student ──────────────────");
        String name = readString("  Name : ");
        int    age  = readInt("  Age  : ");

        Student s = new Student(name, age);
        int id    = studentDAO.save(s);
        if (id != -1) {
            System.out.printf("  ✔  Student added with ID %d%n%n", id);
        }
    }

    private static void listStudents() {
        System.out.println("\n── All Students ─────────────────────");
        List<Student> list = studentDAO.findAll();
        if (list.isEmpty()) {
            System.out.println("  (no students found)\n");
        } else {
            list.forEach(System.out::println);
            System.out.printf("%n  Total: %d student(s)%n%n", list.size());
        }
    }

    private static void updateStudent() {
        System.out.println("\n── Update Student ───────────────────");
        int    id   = readInt("  Student ID  : ");
        String name = readString("  New name (Enter to skip): ");
        int    age  = readIntOptional("  New age  (0  to skip) : ");

        boolean ok = studentDAO.update(id, name.isBlank() ? null : name, age);
        System.out.println(ok ? "  ✔  Student updated.\n" : "  ✘  Update failed.\n");
    }

    private static void deleteStudent() {
        System.out.println("\n── Delete Student ───────────────────");
        int id = readInt("  Student ID to delete: ");
        System.out.print("  Are you sure? (y/n): ");
        if (scanner.nextLine().trim().equalsIgnoreCase("y")) {
            boolean ok = studentDAO.delete(id);
            System.out.println(ok ? "  ✔  Student deleted.\n" : "  ✘  Delete failed.\n");
        } else {
            System.out.println("  Cancelled.\n");
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  COURSE SUBMENU
    // ═══════════════════════════════════════════════════════════════════════

    private static void courseMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("""
                    \n┌─────────────────────────────┐
                    │        COURSE  MENU         │
                    ├─────────────────────────────┤
                    │  1. Add  Course             │
                    │  2. List All Courses        │
                    │  3. Update Course           │
                    │  4. Delete Course           │
                    │  0. ← Back                  │
                    └─────────────────────────────┘""");

            int choice = readInt("Enter choice: ");
            switch (choice) {
                case 1  -> addCourse();
                case 2  -> listCourses();
                case 3  -> updateCourse();
                case 4  -> deleteCourse();
                case 0  -> back = true;
                default -> System.out.println("  ⚠  Invalid option.\n");
            }
        }
    }

    private static void addCourse() {
        System.out.println("\n── Add New Course ───────────────────");
        String name    = readString("  Course name  : ");
        double credits = readDouble("  Credit hours : ");

        Course c = new Course(name, credits);
        int id   = courseDAO.save(c);
        if (id != -1) {
            System.out.printf("  ✔  Course added with ID %d%n%n", id);
        }
    }

    private static void listCourses() {
        System.out.println("\n── All Courses ──────────────────────");
        List<Course> list = courseDAO.findAll();
        if (list.isEmpty()) {
            System.out.println("  (no courses found)\n");
        } else {
            list.forEach(System.out::println);
            System.out.printf("%n  Total: %d course(s)%n%n", list.size());
        }
    }

    private static void updateCourse() {
        System.out.println("\n── Update Course ────────────────────");
        int    id      = readInt("  Course ID          : ");
        String name    = readString("  New name    (Enter to skip): ");
        double credits = readDoubleOptional("  New credits (0 to skip)   : ");

        boolean ok = courseDAO.update(id, name.isBlank() ? null : name, credits);
        System.out.println(ok ? "  ✔  Course updated.\n" : "  ✘  Update failed.\n");
    }

    private static void deleteCourse() {
        System.out.println("\n── Delete Course ────────────────────");
        int id = readInt("  Course ID to delete: ");
        System.out.print("  Are you sure? (y/n): ");
        if (scanner.nextLine().trim().equalsIgnoreCase("y")) {
            boolean ok = courseDAO.delete(id);
            System.out.println(ok ? "  ✔  Course deleted.\n" : "  ✘  Delete failed.\n");
        } else {
            System.out.println("  Cancelled.\n");
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  ENROLL SUBMENU
    // ═══════════════════════════════════════════════════════════════════════

    private static void enrollMenu() {
        System.out.println("\n── Enroll Student in Course ─────────");
        listStudents();
        listCourses();

        int studentId = readInt("  Student ID : ");
        int courseId  = readInt("  Course  ID : ");

        boolean ok = studentDAO.enrollCourse(studentId, courseId);
        System.out.println(ok ? "  ✔  Enrollment successful.\n" : "  ✘  Enrollment failed.\n");
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  INPUT HELPERS
    // ═══════════════════════════════════════════════════════════════════════

    private static String readString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int v = Integer.parseInt(scanner.nextLine().trim());
                return v;
            } catch (NumberFormatException e) {
                System.out.println("  ⚠  Please enter a valid integer.");
            }
        }
    }

    private static int readIntOptional(String prompt) {
        System.out.print(prompt);
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Double.parseDouble(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("  ⚠  Please enter a valid number.");
            }
        }
    }

    private static double readDoubleOptional(String prompt) {
        System.out.print(prompt);
        try {
            return Double.parseDouble(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}