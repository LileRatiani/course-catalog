package com.example.course_catalog.service;

import com.example.course_catalog.dto.InstructorForm;
import com.example.course_catalog.entity.Course;
import com.example.course_catalog.entity.Instructor;
import com.example.course_catalog.exception.BusinessRuleException;
import com.example.course_catalog.exception.NotFoundException;
import com.example.course_catalog.repository.CourseRepository;
import com.example.course_catalog.repository.InstructorRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class InstructorService {

    private static final Logger log = LoggerFactory.getLogger(InstructorService.class);

    private final InstructorRepository instructorRepository;
    private final CourseRepository courseRepository;

    // Constructor injection: Spring sees this constructor and passes in the
    // repository beans automatically. No @Autowired needed (only one constructor).
    public InstructorService(InstructorRepository instructorRepository,
                             CourseRepository courseRepository) {
        this.instructorRepository = instructorRepository;
        this.courseRepository = courseRepository;
    }

    // ---------- Read operations ----------

    @Transactional(readOnly = true)
    public List<Instructor> findAll() {
        return instructorRepository.findAllByOrderByLastNameAsc();
    }

    @Transactional(readOnly = true)
    public Instructor findById(Long id) {
        return instructorRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("error.instructor.notFound", id));
    }

    @Transactional(readOnly = true)
    public List<Course> findCoursesOf(Long instructorId) {
        findById(instructorId); // throws NotFoundException if the instructor does not exist
        return courseRepository.findByInstructorIdOrderByTitleAsc(instructorId);
    }

    // ---------- Write operations (modify data -> @Transactional) ----------

    @Transactional
    public Instructor create(InstructorForm form) {
        String email = normalizeEmail(form.getEmail());
        if (instructorRepository.existsByEmail(email)) {
            throw BusinessRuleException.onField("email", "error.instructor.emailTaken");
        }
        Instructor instructor = new Instructor();
        copyFormToEntity(form, instructor);
        Instructor saved = instructorRepository.save(instructor); // INSERT
        log.info("Instructor created: id={}", saved.getId());
        return saved;
    }

    @Transactional
    public Instructor update(Long id, InstructorForm form) {
        Instructor instructor = findById(id);
        String email = normalizeEmail(form.getEmail());
        if (instructorRepository.existsByEmailAndIdNot(email, id)) {
            throw BusinessRuleException.onField("email", "error.instructor.emailTaken");
        }
        copyFormToEntity(form, instructor);
        log.info("Instructor updated: id={}", id);
        // No save() needed: "instructor" was loaded inside this transaction, so
        // Hibernate tracks it ("dirty checking") and runs the UPDATE automatically
        // when the transaction commits at the end of this method.
        return instructor;
    }

    @Transactional
    public void delete(Long id) {
        Instructor instructor = findById(id);
        long courseCount = courseRepository.countByInstructorId(id);
        if (courseCount > 0) {
            throw new BusinessRuleException("error.instructor.hasCourses", instructor.getFullName(), courseCount);
        }
        instructorRepository.delete(instructor); // DELETE
        log.info("Instructor deleted: id={}", id);
    }

    // ---------- Helpers ----------

    private void copyFormToEntity(InstructorForm form, Instructor instructor) {
        instructor.setFirstName(form.getFirstName().trim());
        instructor.setLastName(form.getLastName().trim());
        instructor.setEmail(normalizeEmail(form.getEmail()));
        instructor.setBio(form.getBio() == null || form.getBio().isBlank() ? null : form.getBio().trim());
    }

    // "Anna@Mail.com " and "anna@mail.com" should count as the same email
    private String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }
}