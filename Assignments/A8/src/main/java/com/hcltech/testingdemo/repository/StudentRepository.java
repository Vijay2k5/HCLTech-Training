package com.hcltech.testingdemo.repository;

import com.hcltech.testingdemo.model.Student;
import java.util.Optional;

public interface StudentRepository {
    Optional<Student> findById(Long id);

    Student save(Student student);
}
