package com.training.backendtesting.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.training.backendtesting.dto.StudentRequest;
import com.training.backendtesting.dto.StudentResponse;
import com.training.backendtesting.exception.StudentNotFoundException;
import com.training.backendtesting.model.Student;
import com.training.backendtesting.repository.StudentRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private GradeCalculator gradeCalculator;

    @InjectMocks
    private StudentService studentService;

    @Test
    void createsStudent() {
        // Arrange
        Student savedStudent = student(1L, "Asha", 84);
        when(studentRepository.save(org.mockito.ArgumentMatchers.any(Student.class))).thenReturn(savedStudent);
        when(gradeCalculator.calculateGrade(84)).thenReturn("A");

        // Act
        StudentResponse response = studentService.createStudent(new StudentRequest("Asha", 84));

        // Assert
        assertNotNull(response);
        assertEquals(1L, response.id());
        assertEquals("A", response.grade());
        verify(studentRepository).save(org.mockito.ArgumentMatchers.any(Student.class));
    }

    @Test
    void retrievesAllStudents() {
        // Arrange
        when(studentRepository.findAll()).thenReturn(List.of(student(1L, "Asha", 84)));
        when(gradeCalculator.calculateGrade(84)).thenReturn("A");

        // Act
        List<StudentResponse> responses = studentService.getAllStudents();

        // Assert
        assertEquals(1, responses.size());
        assertTrue(responses.stream().anyMatch(response -> response.name().equals("Asha")));
        verify(studentRepository).findAll();
    }

    @Test
    void returnsFalseForEmptyStudentList() {
        // Arrange
        when(studentRepository.findAll()).thenReturn(List.of());

        // Act
        List<StudentResponse> responses = studentService.getAllStudents();

        // Assert
        assertFalse(responses.iterator().hasNext());
        verify(studentRepository).findAll();
    }

    @Test
    void retrievesStudentById() {
        // Arrange
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student(1L, "Asha", 84)));
        when(gradeCalculator.calculateGrade(84)).thenReturn("A");

        // Act
        StudentResponse response = studentService.getStudentById(1L);

        // Assert
        assertEquals("Asha", response.name());
        assertEquals(84, response.marks());
        verify(studentRepository).findById(1L);
    }

    @Test
    void throwsWhenStudentDoesNotExist() {
        // Arrange
        when(studentRepository.findById(404L)).thenReturn(Optional.empty());

        // Act and Assert
        assertThrows(StudentNotFoundException.class, () -> studentService.getStudentById(404L));
        verify(gradeCalculator, never()).calculateGrade(org.mockito.ArgumentMatchers.anyInt());
        verify(studentRepository, never()).delete(org.mockito.ArgumentMatchers.any(Student.class));
    }

    @Test
    void returnsGradeForStudent() {
        // Arrange
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student(1L, "Asha", 84)));
        when(gradeCalculator.calculateGrade(84)).thenReturn("A");

        // Act
        String grade = studentService.getStudentGrade(1L);

        // Assert
        assertEquals("A", grade);
        verify(studentRepository).findById(1L);
    }

    @Test
    void deletesExistingStudent() {
        // Arrange
        Student existingStudent = student(1L, "Asha", 84);
        when(studentRepository.findById(1L)).thenReturn(Optional.of(existingStudent));

        // Act
        studentService.deleteStudent(1L);

        // Assert
        verify(studentRepository).delete(existingStudent);
    }

    @Test
    void throwsWhenDeletingMissingStudent() {
        // Arrange
        when(studentRepository.findById(404L)).thenReturn(Optional.empty());

        // Act and Assert
        assertThrows(StudentNotFoundException.class, () -> studentService.deleteStudent(404L));
        verify(studentRepository, never()).delete(org.mockito.ArgumentMatchers.any(Student.class));
    }

    private Student student(Long id, String name, Integer marks) {
        Student student = new Student(name, marks);
        student.setId(id);
        return student;
    }
}
