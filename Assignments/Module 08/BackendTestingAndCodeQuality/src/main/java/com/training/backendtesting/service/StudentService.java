package com.training.backendtesting.service;

import com.training.backendtesting.dto.StudentRequest;
import com.training.backendtesting.dto.StudentResponse;
import com.training.backendtesting.exception.StudentNotFoundException;
import com.training.backendtesting.model.Student;
import com.training.backendtesting.repository.StudentRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class StudentService {

    private final StudentRepository studentRepository;
    private final GradeCalculator gradeCalculator;

    public StudentService(StudentRepository studentRepository, GradeCalculator gradeCalculator) {
        this.studentRepository = studentRepository;
        this.gradeCalculator = gradeCalculator;
    }

    public StudentResponse createStudent(StudentRequest request) {
        Student student = studentRepository.save(new Student(request.name().trim(), request.marks()));
        return toResponse(student);
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> getAllStudents() {
        return studentRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public StudentResponse getStudentById(Long id) {
        return toResponse(findStudent(id));
    }

    @Transactional(readOnly = true)
    public String getStudentGrade(Long id) {
        return gradeCalculator.calculateGrade(findStudent(id).getMarks());
    }

    public void deleteStudent(Long id) {
        Student student = findStudent(id);
        studentRepository.delete(student);
    }

    private Student findStudent(Long id) {
        return studentRepository.findById(id).orElseThrow(() -> new StudentNotFoundException(id));
    }

    private StudentResponse toResponse(Student student) {
        return new StudentResponse(
                student.getId(),
                student.getName(),
                student.getMarks(),
                gradeCalculator.calculateGrade(student.getMarks()));
    }
}
