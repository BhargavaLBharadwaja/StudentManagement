package com.demo1.StudentManagement.entity;


import java.util.ArrayList;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToMany;
import javax.persistence.Table;

/**
 * Course entity mapped to the 'courses' table.
 * Has a Many-to-Many relationship with Student via 'student_courses' join table.
 */
@Entity
@Table(name = "courses")
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;

    @Column(name = "course_name", nullable = false, length = 150)
    private String courseName;

    @Column(name = "credit_hours", nullable = false)
    private double creditHours;

    /**
     * Inverse side of the Many-to-Many relationship (mappedBy = owning side field).
     * Hibernate manages the join table through the Student side.
     */
    @ManyToMany(mappedBy = "courses", fetch = FetchType.LAZY)
    private List<Student> students = new ArrayList<>();

    // ─── Constructors ────────────────────────────────────────────────────────

    public Course() {}

    public Course(String courseName, double creditHours) {
        this.courseName  = courseName;
        this.creditHours = creditHours;
    }

    // ─── Getters & Setters ───────────────────────────────────────────────────

    public int getId()                     { return id; }
    public void setId(int id)              { this.id = id; }

    public String getCourseName()          { return courseName; }
    public void setCourseName(String n)    { this.courseName = n; }

    public double getCreditHours()         { return creditHours; }
    public void setCreditHours(double h)   { this.creditHours = h; }

    public List<Student> getStudents()     { return students; }
    public void setStudents(List<Student> s) { this.students = s; }

    // ─── toString ────────────────────────────────────────────────────────────

    @Override
    public String toString() {
        return String.format("  Course  [ID: %d] %-35s Credit Hours: %.1f  |  Enrolled: %d student(s)",
                id, courseName, creditHours, students.size());
    }
}
