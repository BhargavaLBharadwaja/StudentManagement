package com.demo1.StudentManagement.entity;


import java.util.ArrayList;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;
import javax.persistence.Table;

/**
 * Student entity mapped to the 'students' table.
 * Has a Many-to-Many relationship with Course via 'student_courses' join table.
 */
@Entity
@Table(name = "students")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "age", nullable = false)
    private int age;

    /**
     * Many-to-Many: A student can enroll in many courses.
     * The join table 'student_courses' holds (student_id, course_id) pairs.
     * CascadeType.PERSIST  → saving a student also saves new courses attached to it.
     * FetchType.LAZY       → courses are loaded only when accessed (avoids N+1).
     */
    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
    @JoinTable(
            name = "student_courses",
            joinColumns        = @JoinColumn(name = "student_id"),
            inverseJoinColumns = @JoinColumn(name = "course_id")
    )
    private List<Course> courses = new ArrayList<>();

    // ─── Constructors ────────────────────────────────────────────────────────

    public Student() {}

    public Student(String name, int age) {
        this.name = name;
        this.age  = age;
    }

    // ─── Helpers ─────────────────────────────────────────────────────────────

    /** Enrolls this student in a course (keeps both sides in sync). */
    public void addCourse(Course course) {
        if (!courses.contains(course)) {
            courses.add(course);
            course.getStudents().add(this);
        }
    }

    /** Removes this student from a course (keeps both sides in sync). */
    public void removeCourse(Course course) {
        courses.remove(course);
        course.getStudents().remove(this);
    }

    // ─── Getters & Setters ───────────────────────────────────────────────────

    public int getId()               { return id; }
    public void setId(int id)        { this.id = id; }

    public String getName()          { return name; }
    public void setName(String name) { this.name = name; }

    public int getAge()              { return age; }
    public void setAge(int age)      { this.age = age; }

    public List<Course> getCourses() { return courses; }
    public void setCourses(List<Course> courses) { this.courses = courses; }

    // ─── toString ────────────────────────────────────────────────────────────

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("  Student [ID: %d] %-25s Age: %d", id, name, age));
        if (!courses.isEmpty()) {
            sb.append("\n    └─ Enrolled Courses:");
            for (Course c : courses) {
                sb.append(String.format("\n         • %s (%.1f credit hrs)", c.getCourseName(), c.getCreditHours()));
            }
        }
        return sb.toString();
    }
}
