package com.demo1.StudentManagement.dao;

import java.util.Collections;
import java.util.List;

import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import com.demo1.StudentManagement.entity.Course;
import com.demo1.StudentManagement.util.HibernateUtil;

/**
 * Data Access Object for {@link Course}.
 * All database operations are wrapped in explicit transactions.
 */
public class CourseDAO {

    // ─── CREATE ──────────────────────────────────────────────────────────────

    /**
     * Persists a new Course to the database.
     *
     * @param course the transient Course instance to save
     * @return the generated ID, or -1 on failure
     */
    public int save(Course course) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            int id = (int) session.save(course);
            tx.commit();
            return id;
        } catch (Exception e) {
            rollback(tx);
            System.err.println("Error saving course: " + e.getMessage());
            return -1;
        }
    }

    // ─── READ ─────────────────────────────────────────────────────────────────

    /**
     * Retrieves a Course by primary key.
     * Students are eagerly loaded within the same session.
     *
     * @param id the course's primary key
     * @return the Course, or null if not found
     */
    public Course findById(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Course c = session.get(Course.class, id);
            if (c != null) {
                org.hibernate.Hibernate.initialize(c.getStudents());
            }
            return c;
        } catch (Exception e) {
            System.err.println("Error finding course: " + e.getMessage());
            return null;
        }
    }

    /**
     * Returns all courses with their enrolled student counts eagerly loaded.
     *
     * @return list of all courses, or empty list on error
     */
    public List<Course> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            // LEFT JOIN FETCH loads students in one query
            Query<Course> query = session.createQuery(
                    "SELECT DISTINCT c FROM Course c LEFT JOIN FETCH c.students", Course.class);
            return query.list();
        } catch (Exception e) {
            System.err.println("Error fetching courses: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    // ─── UPDATE ───────────────────────────────────────────────────────────────

    /**
     * Updates an existing Course's name and/or credit hours.
     *
     * @param id          the ID of the course to update
     * @param newName     new course name (null / blank to keep existing)
     * @param newCredits  new credit hours (0 to keep existing)
     * @return true if updated successfully
     */
    public boolean update(int id, String newName, double newCredits) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();

            Course course = session.get(Course.class, id);
            if (course == null) {
                System.out.println("  ⚠  No course found with ID " + id);
                tx.rollback();
                return false;
            }

            if (newName != null && !newName.isBlank()) {
				course.setCourseName(newName);
			}
            if (newCredits > 0) {
				course.setCreditHours(newCredits);
			}

            session.update(course);
            tx.commit();
            return true;

        } catch (Exception e) {
            rollback(tx);
            System.err.println("Error updating course: " + e.getMessage());
            return false;
        }
    }

    // ─── DELETE ───────────────────────────────────────────────────────────────

    /**
     * Deletes a Course by ID.
     * Also removes all rows in the join table referencing this course.
     *
     * @param id the course's primary key
     * @return true if deleted successfully
     */
    public boolean delete(int id) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();

            Course course = session.get(Course.class, id);
            if (course == null) {
                System.out.println("  ⚠  No course found with ID " + id);
                tx.rollback();
                return false;
            }

            // Remove this course from every enrolled student's list (owning side)
            for (com.demo1.StudentManagement.entity.Student s : course.getStudents()) {
                s.getCourses().remove(course);
            }
            course.getStudents().clear();

            session.delete(course);
            tx.commit();
            return true;

        } catch (Exception e) {
            rollback(tx);
            System.err.println("Error deleting course: " + e.getMessage());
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