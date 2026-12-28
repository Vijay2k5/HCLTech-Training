package com.hcltech.testingdemo.service;

import com.hcltech.testingdemo.model.Student;
import com.hcltech.testingdemo.repository.StudentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private GradeCalculator gradeCalculator;

    @InjectMocks
    private StudentService studentService;

    @Test
    void testGetStudentGrade_Success() {
        Student mockStudent = new Student(101L, "Aarav Sharma", 82.0);
        when(studentRepository.findById(101L)).thenReturn(Optional.of(mockStudent));
        when(gradeCalculator.calculateGrade(82.0)).thenReturn("Distinction");

        String grade = studentService.getStudentGrade(101L);

        assertEquals("Distinction", grade);
        verify(studentRepository, times(1)).findById(101L);
        verify(gradeCalculator, times(1)).calculateGrade(82.0);
    }

    @Test
    void testGetStudentGrade_NotFound() {
        when(studentRepository.findById(999L)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> studentService.getStudentGrade(999L));
        assertTrue(ex.getMessage().contains("999"));
        verify(gradeCalculator, never()).calculateGrade(anyDouble());
    }

    @Test
    void testRegisterStudent_Success() {
        Student newStudent = new Student(102L, "Diya Nair", 74.0);
        when(studentRepository.save(newStudent)).thenReturn(newStudent);

        Student saved = studentService.registerStudent(newStudent);

        assertEquals("Diya Nair", saved.name());
        verify(studentRepository, times(1)).save(newStudent);
    }
}
