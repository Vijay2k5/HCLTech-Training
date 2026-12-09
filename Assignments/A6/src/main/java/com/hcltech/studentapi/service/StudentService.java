package com.hcltech.studentapi.service;

import com.hcltech.studentapi.dto.*;
import com.hcltech.studentapi.entity.Student;
import com.hcltech.studentapi.exception.*;
import com.hcltech.studentapi.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentService {

    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    public List<StudentResponseDTO> getAllStudents() {
        return repository.findAll().stream()
                .map(this::toResponseDTO)
                .toList();
    }

    public StudentResponseDTO getStudentById(Long id) {
        Student student = findOrThrow(id);
        return toResponseDTO(student);
    }

    public StudentResponseDTO createStudent(StudentRequestDTO dto) {
        if (repository.existsByEmail(dto.email())) {
            throw new DuplicateEmailException("Email already registered: " + dto.email());
        }
        Student student = new Student(dto.fullName(), dto.email(), dto.department(), dto.marks());
        return toResponseDTO(repository.save(student));
    }

    public StudentResponseDTO updateStudent(Long id, StudentRequestDTO dto) {
        Student existing = findOrThrow(id);
        if (!existing.getEmail().equalsIgnoreCase(dto.email()) && repository.existsByEmail(dto.email())) {
            throw new DuplicateEmailException("Email already in use: " + dto.email());
        }
        existing.setFullName(dto.fullName());
        existing.setEmail(dto.email());
        existing.setDepartment(dto.department());
        existing.setMarks(dto.marks());
        return toResponseDTO(repository.save(existing));
    }

    public StudentResponseDTO patchStudent(Long id, StudentPatchDTO dto) {
        Student existing = findOrThrow(id);
        if (dto.fullName() != null)
            existing.setFullName(dto.fullName());
        if (dto.email() != null) {
            if (!existing.getEmail().equalsIgnoreCase(dto.email()) && repository.existsByEmail(dto.email())) {
                throw new DuplicateEmailException("Email already in use: " + dto.email());
            }
            existing.setEmail(dto.email());
        }
        if (dto.department() != null)
            existing.setDepartment(dto.department());
        if (dto.marks() != null)
            existing.setMarks(dto.marks());
        return toResponseDTO(repository.save(existing));
    }

    public void deleteStudent(Long id) {
        Student existing = findOrThrow(id);
        repository.delete(existing);
    }

    private Student findOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + id));
    }

    private StudentResponseDTO toResponseDTO(Student s) {
        String grade = switch ((int) (s.getMarks() / 10)) {
            case 10, 9 -> "A+";
            case 8 -> "A";
            case 7 -> "B";
            case 6 -> "C";
            case 5 -> "D";
            default -> "F";
        };
        return new StudentResponseDTO(
                s.getId(), s.getFullName(), s.getEmail(), s.getDepartment(), s.getMarks(), grade);
    }
}
