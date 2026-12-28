package com.training.backendtesting.controller;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.training.backendtesting.dto.StudentRequest;
import com.training.backendtesting.dto.StudentResponse;
import com.training.backendtesting.exception.StudentNotFoundException;
import com.training.backendtesting.service.StudentService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(StudentController.class)
class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StudentService studentService;

    @Test
    void registersStudent() throws Exception {
        // Arrange
        when(studentService.createStudent(new StudentRequest("Asha", 84)))
                .thenReturn(new StudentResponse(1L, "Asha", 84, "A"));

        // Act and Assert
        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Asha\",\"marks\":84}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Asha"))
                .andExpect(jsonPath("$.marks").value(84))
                .andExpect(jsonPath("$.grade").value("A"));
    }

    @Test
    void retrievesAllStudents() throws Exception {
        // Arrange
        when(studentService.getAllStudents())
                .thenReturn(List.of(new StudentResponse(1L, "Asha", 84, "A")));

        // Act and Assert
        mockMvc.perform(get("/api/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Asha"))
                .andExpect(jsonPath("$[0].grade").value("A"));
    }

    @Test
    void retrievesStudentById() throws Exception {
        // Arrange
        when(studentService.getStudentById(1L))
                .thenReturn(new StudentResponse(1L, "Asha", 84, "A"));

        // Act and Assert
        mockMvc.perform(get("/api/students/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Asha"));
    }

    @Test
    void rejectsInvalidStudentInput() throws Exception {
        // Arrange, Act, Assert
        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\" \",\"marks\":101}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void returnsNotFoundForMissingStudent() throws Exception {
        // Arrange
        when(studentService.getStudentById(404L)).thenThrow(new StudentNotFoundException(404L));

        // Act and Assert
        mockMvc.perform(get("/api/students/404"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Student with ID 404 was not found"));
    }

    @Test
    void returnsStudentGrade() throws Exception {
        // Arrange
        when(studentService.getStudentGrade(1L)).thenReturn("A+");

        // Act and Assert
        mockMvc.perform(get("/api/students/1/grade"))
                .andExpect(status().isOk())
                .andExpect(content().string("A+"));
    }

    @Test
    void deletesStudent() throws Exception {
        // Arrange
        doNothing().when(studentService).deleteStudent(1L);

        // Act and Assert
        mockMvc.perform(delete("/api/students/1"))
                .andExpect(status().isNoContent());
        verify(studentService).deleteStudent(1L);
    }

    @Test
    void returnsNotFoundWhenDeletingMissingStudent() throws Exception {
        // Arrange
        doThrow(new StudentNotFoundException(404L)).when(studentService).deleteStudent(404L);

        // Act and Assert
        mockMvc.perform(delete("/api/students/404"))
                .andExpect(status().isNotFound());
    }
}
