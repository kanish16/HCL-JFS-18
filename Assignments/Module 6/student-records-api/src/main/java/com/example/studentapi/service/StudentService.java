package com.example.studentapi.service;

import com.example.studentapi.dto.StudentPatchRequest;
import com.example.studentapi.dto.StudentRequest;
import com.example.studentapi.dto.StudentResponse;
import com.example.studentapi.entity.StudentEntity;
import com.example.studentapi.exception.DuplicateStudentException;
import com.example.studentapi.exception.StudentNotFoundException;
import com.example.studentapi.repository.StudentRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public List<StudentResponse> findAll(String department) {
        List<StudentEntity> students = department == null || department.isBlank()
                ? studentRepository.findAll(Sort.by(Sort.Direction.ASC, "id"))
                : studentRepository.findByDepartmentIgnoreCaseOrderByIdAsc(department.trim());
        return students.stream().map(this::toResponse).toList();
    }

    public StudentResponse findById(Long id) {
        return toResponse(getStudent(id));
    }

    @Transactional
    public StudentResponse create(StudentRequest request) {
        ensureUnique(request.rollNumber(), request.email(), null);
        StudentEntity student = new StudentEntity(null, request.rollNumber(), request.fullName(),
                request.email(), request.department(), request.semester(), request.cgpa(), true, null);
        return toResponse(studentRepository.save(student));
    }

    @Transactional
    public StudentResponse replace(Long id, StudentRequest request) {
        StudentEntity student = getStudent(id);
        ensureUnique(request.rollNumber(), request.email(), id);
        student.setRollNumber(request.rollNumber());
        student.setFullName(request.fullName());
        student.setEmail(request.email());
        student.setDepartment(request.department());
        student.setSemester(request.semester());
        student.setCgpa(request.cgpa());
        return toResponse(studentRepository.save(student));
    }

    @Transactional
    public StudentResponse patch(Long id, StudentPatchRequest request) {
        StudentEntity student = getStudent(id);
        if (request.email() != null && studentRepository.existsByEmailAndIdNot(request.email(), id)) {
            throw new DuplicateStudentException("email", request.email());
        }
        if (request.fullName() != null) {
            student.setFullName(request.fullName());
        }
        if (request.email() != null) {
            student.setEmail(request.email());
        }
        if (request.department() != null) {
            student.setDepartment(request.department());
        }
        if (request.semester() != null) {
            student.setSemester(request.semester());
        }
        if (request.cgpa() != null) {
            student.setCgpa(request.cgpa());
        }
        if (request.active() != null) {
            student.setActive(request.active());
        }
        return toResponse(studentRepository.save(student));
    }

    @Transactional
    public void delete(Long id) {
        StudentEntity student = getStudent(id);
        studentRepository.delete(student);
    }

    private StudentEntity getStudent(Long id) {
        return studentRepository.findById(id).orElseThrow(() -> new StudentNotFoundException(id));
    }

    private void ensureUnique(String rollNumber, String email, Long currentId) {
        boolean duplicateRollNumber = currentId == null
                ? studentRepository.existsByRollNumber(rollNumber)
                : studentRepository.existsByRollNumberAndIdNot(rollNumber, currentId);
        if (duplicateRollNumber) {
            throw new DuplicateStudentException("roll number", rollNumber);
        }

        boolean duplicateEmail = currentId == null
                ? studentRepository.existsByEmail(email)
                : studentRepository.existsByEmailAndIdNot(email, currentId);
        if (duplicateEmail) {
            throw new DuplicateStudentException("email", email);
        }
    }

    private StudentResponse toResponse(StudentEntity student) {
        return new StudentResponse(student.getId(), student.getRollNumber(), student.getFullName(),
                student.getEmail(), student.getDepartment(), student.getSemester(),
                student.getCgpa(), student.getActive());
    }
}
