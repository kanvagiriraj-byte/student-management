package com.module1.studentmanagement.controller;

import com.module1.studentmanagement.model.Student;
import com.module1.studentmanagement.repository.StudentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentRepository studentRepository;

    public StudentController(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    // 1) Get all students
    @GetMapping
    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    // 2) Get student by id
    @GetMapping("/{id}")
    public Student getStudentById(@PathVariable Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found"));
    }

    // 3) Create student
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Student createStudent(@RequestBody Student student) {
        if (student.getFirstName() == null || student.getFirstName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "First name is required");
        }
        if (student.getEmail() == null || student.getEmail().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email is required");
        }
        if (studentRepository.existsByEmail(student.getEmail())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email already exists");
        }
        if (student.getCourse() == null || student.getCourse().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Course is required");
        }
        if (student.getEnrollmentDate() == null) {
            student.setEnrollmentDate(LocalDate.now());
        }

        return studentRepository.save(student);
    }

    // 4) Update student
    @PutMapping("/{id}")
    public Student updateStudent(@PathVariable Long id, @RequestBody Student updated) {
        Student existing = studentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found"));

        if (updated.getFirstName() != null && !updated.getFirstName().isBlank()) {
            existing.setFirstName(updated.getFirstName());
        }
        existing.setLastName(updated.getLastName());

        if (updated.getEmail() != null && !updated.getEmail().isBlank()
                && !updated.getEmail().equals(existing.getEmail())) {
            if (studentRepository.existsByEmail(updated.getEmail())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email already exists");
            }
            existing.setEmail(updated.getEmail());
        }

        if (updated.getCourse() != null && !updated.getCourse().isBlank()) {
            existing.setCourse(updated.getCourse());
        }

        existing.setAge(updated.getAge());

        if (updated.getEnrollmentDate() != null) {
            existing.setEnrollmentDate(updated.getEnrollmentDate());
        }

        return studentRepository.save(existing);
    }

    // 5) Delete student
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteStudent(@PathVariable Long id) {
        if (!studentRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found");
        }
        studentRepository.deleteById(id);
    }

    // 6) NEW: Get distinct list of courses
    @GetMapping("/courses")
    public List<String> getDistinctCourses() {
        return studentRepository.findAll().stream()
                .map(Student::getCourse)
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .distinct()
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .collect(Collectors.toList());
    }

    // 7) NEW: Search + filter students by name/course/age range
    // Example: /api/students/search?name=ram&course=BCA&minAge=18&maxAge=22
    @GetMapping("/search")
    public List<Student> searchStudents(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String course,
            @RequestParam(required = false) Integer minAge,
            @RequestParam(required = false) Integer maxAge
    ) {
        List<Student> all = studentRepository.findAll();

        String nameFilter = name != null ? name.trim().toLowerCase() : null;
        String courseFilter = course != null ? course.trim().toLowerCase() : null;

        return all.stream()
                .filter(s -> {
                    if (nameFilter != null && !nameFilter.isEmpty()) {
                        String fullName = ((s.getFirstName() != null ? s.getFirstName() : "") + " " +
                                (s.getLastName() != null ? s.getLastName() : "")).toLowerCase();
                        if (!fullName.contains(nameFilter)) return false;
                    }
                    if (courseFilter != null && !courseFilter.isEmpty()) {
                        String c = s.getCourse() != null ? s.getCourse().toLowerCase() : "";
                        if (!c.contains(courseFilter)) return false;
                    }
                    if (minAge != null && s.getAge() != null && s.getAge() < minAge) {
                        return false;
                    }
                    if (maxAge != null && s.getAge() != null && s.getAge() > maxAge) {
                        return false;
                    }
                    return true;
                })
                .collect(Collectors.toList());
    }

    // 8) NEW: Stats endpoint (total students, average age, count per course)
    @GetMapping("/stats")
    public Map<String, Object> getStats() {
        List<Student> all = studentRepository.findAll();

        long total = all.size();
        double avgAge = all.stream()
                .filter(s -> s.getAge() != null)
                .mapToInt(Student::getAge)
                .average()
                .orElse(0.0);

        Map<String, Long> courseCounts = all.stream()
                .collect(Collectors.groupingBy(
                        s -> s.getCourse() != null && !s.getCourse().isBlank()
                                ? s.getCourse()
                                : "Unknown",
                        Collectors.counting()
                ));

        Map<String, Object> result = new HashMap<>();
        result.put("totalStudents", total);
        result.put("averageAge", avgAge);
        result.put("courseCounts", courseCounts);
        return result;
    }
}
