package com.demo1.StudentManagement.dao;



import java.util.Collections;
import java.util.List;

import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import com.demo1.StudentManagement.entity.Student;
import com.demo1.StudentManagement.util.HibernateUtil;

/**
 * Data Access Object for {@link Student}.
 * All database operations are wrapped in explicit transactions.
 */
public class StudentDAO {

    // ─── CREATE ──────────────────────────────────────────────────────────────

    /**
     * Persists a new Student to the database.
     *
     * @param student the transient Student instance to save
     * @return the generated ID, or -1 on failure
     */
    public int save(Student student) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            int id = (int) session.save(student);
            tx.commit();
            return id;
        } catch (Exception e) {
            rollback(tx);
            System.err.println("Error saving student: " + e.getMessage());
            return -1;
        }
    }

    // ─── READ ─────────────────────────────────────────────────────────────────

    /**
     * Retrieves a Student by primary key.
     * Courses are eagerly loaded within the same session to avoid LazyInitializationException.
     *
     * @param id the student's primary key
     * @return the Student, or null if not found
     */
    public Student findById(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Student s = session.get(Student.class, id);
            if (s != null) {
                // Initialize the lazy collection while session is open
                org.hibernate.Hibernate.initialize(s.getCourses());
            }
            return s;
        } catch (Exception e) {
            System.err.println("Error finding student: " + e.getMessage());
            return null;
        }
    }

    /**
     * Returns all students with their courses eagerly loaded.
     *
     * @return list of all students, or empty list on error
     */
    public List<Student> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            // JOIN FETCH loads courses in the same SQL query (avoids N+1)
            Query<Student> query = session.createQuery(
                    "SELECT DISTINCT s FROM Student s LEFT JOIN FETCH s.courses", Student.class);
            return query.list();
        } catch (Exception e) {
            System.err.println("Error fetching students: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    // ─── UPDATE ───────────────────────────────────────────────────────────────

    /**
     * Updates an existing Student's name and age.
     *
     * @param id      the ID of the student to update
     * @param newName new name (null to keep existing)
     * @param newAge  new age (0 to keep existing)
     * @return true if updated successfully
     */
    public boolean update(int id, String newName, int newAge) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();

            Student student = session.get(Student.class, id);
            if (student == null) {
                System.out.println("  ⚠  No student found with ID " + id);
                tx.rollback();
                return false;
            }

            if (newName != null && !newName.isBlank()) {
				student.setName(newName);
			}
            if (newAge > 0) {
				student.setAge(newAge);
			}

            session.update(student);
            tx.commit();
            return true;

        } catch (Exception e) {
            rollback(tx);
            System.err.println("Error updating student: " + e.getMessage());
            return false;
        }
    }

    // ─── DELETE ───────────────────────────────────────────────────────────────

    /**
     * Deletes a Student by ID.
     * Also removes all rows in the join table referencing this student.
     *
     * @param id the student's primary key
     * @return true if deleted successfully
     */
    public boolean delete(int id) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();

            Student student = session.get(Student.class, id);
            if (student == null) {
                System.out.println("  ⚠  No student found with ID " + id);
                tx.rollback();
                return false;
            }

            // Clear join-table rows on the owning side before deleting
            student.getCourses().forEach(c -> c.getStudents().remove(student));
            student.getCourses().clear();

            session.delete(student);
            tx.commit();
            return true;

        } catch (Exception e) {
            rollback(tx);
            System.err.println("Error deleting student: " + e.getMessage());
            return false;
        }
    }

    /**
     * Enrolls a student in a course.
     *
     * @param studentId the student's ID
     * @param courseId  the course's ID
     * @return true if enrollment succeeded
     */
    public boolean enrollCourse(int studentId, int courseId) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();

            Student student = session.get(Student.class, studentId);
            com.demo1.StudentManagement.entity.Course course =
                    session.get(com.demo1.StudentManagement.entity.Course.class, courseId);

            if (student == null || course == null) {
                System.out.println("  ⚠  Student or Course not found.");
                tx.rollback();
                return false;
            }

            student.addCourse(course);
            session.update(student);
            tx.commit();
            return true;

        } catch (Exception e) {
            rollback(tx);
            System.err.println("Error enrolling student: " + e.getMessage());
            return false;
        }
    }

    // ─── Helpers ─────────────────────────────────────────────────────────────

    private void rollback(Transaction tx) {
        if (tx != null) {
            try { tx.rollback(); } catch (Exception ignored) {}
        }
    }
}
