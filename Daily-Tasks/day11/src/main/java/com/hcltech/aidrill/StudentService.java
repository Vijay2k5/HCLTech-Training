package com.hcltech.aidrill;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class StudentService {
    // Fix #1: Map<String, Student> for O(1) lookup & duplicate-ID protection instead of ArrayList
    private final Map<String, Student> studentsByRoll = new LinkedHashMap<>();

    public void registerStudent(Student student) {
        // Fix #2: Explicit null guard instead of letting NullPointerException occur silently later
        Objects.requireNonNull(student, "Student must not be null");
        if (studentsByRoll.containsKey(student.getRollNumber())) {
            throw new IllegalStateException("Duplicate roll number: " + student.getRollNumber());
        }
        studentsByRoll.put(student.getRollNumber(), student);
    }

    // Fix #3: Return Optional<Student> instead of returning raw null on missing ID
    public Optional<Student> findByRollNumber(String rollNumber) {
        if (rollNumber == null || rollNumber.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(studentsByRoll.get(rollNumber.trim()));
    }

    // Fix #4: Propagate domain exception instead of swallowing errors in catch (Exception e) {}
    public void enrollInCourse(String rollNumber, String courseCode) {
        Student student = findByRollNumber(rollNumber)
                .orElseThrow(() -> new IllegalArgumentException("Student not found: " + rollNumber));
        student.enrollCourse(courseCode);
    }

    // Fix #5: Do NOT sort internal collection in-place; copy first and handle negative/oversized limit
    public List<Student> getTopPerformers(int limit) {
        if (limit <= 0) {
            return Collections.emptyList();
        }
        List<Student> copy = new ArrayList<>(studentsByRoll.values());
        copy.sort(Comparator.comparingDouble(Student::getGpa).reversed()
                .thenComparing(Student::getRollNumber));
        return Collections.unmodifiableList(copy.subList(0, Math.min(limit, copy.size())));
    }

    // Fix #6: Return unmodifiable view instead of exposing internal values directly
    public List<Student> getAllStudents() {
        return List.copyOf(studentsByRoll.values());
    }
}