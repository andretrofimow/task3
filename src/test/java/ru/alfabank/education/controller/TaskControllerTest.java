package ru.alfabank.education.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.alfabank.education.dto.CreateTaskRequestDto;
import ru.alfabank.education.dto.CreateTaskResponseDto;
import ru.alfabank.education.dto.DeleteTaskResponseDto;
import ru.alfabank.education.dto.TaskDto;
import ru.alfabank.education.dto.UpdateTaskRequestDto;
import ru.alfabank.education.dto.UpdateTaskResponseDto;
import ru.alfabank.education.exception.TaskNotFoundException;
import ru.alfabank.education.service.TaskService;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TaskController.class)
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private TaskService taskService;

    @Test
    @DisplayName("GET /api/tasks возвращает список задач")
    void getTasksReturnsList() throws Exception {
        when(taskService.getTasks()).thenReturn(List.of(
                new TaskDto(1, "title", "OPEN").description("description")));

        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title").value("title"))
                .andExpect(jsonPath("$[0].description").value("description"))
                .andExpect(jsonPath("$[0].status").value("OPEN"));
    }

    @Test
    @DisplayName("GET /api/tasks/search возвращает совпадения по query")
    void searchTasksReturnsMatches() throws Exception {
        when(taskService.searchTasks("alpha")).thenReturn(List.of(
                new TaskDto(2, "alpha", "OPEN").description("desc")));

        mockMvc.perform(get("/api/tasks/search").param("query", "alpha"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(2))
                .andExpect(jsonPath("$[0].title").value("alpha"));

        verify(taskService).searchTasks("alpha");
    }

    @Test
    @DisplayName("GET /api/tasks/{id} возвращает задачу")
    void getTaskReturnsTask() throws Exception {
        when(taskService.getTask(1)).thenReturn(new TaskDto(1, "title", "OPEN").description("description"));

        mockMvc.perform(get("/api/tasks/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("title"));
    }

    @Test
    @DisplayName("GET /api/tasks/{id} возвращает 404, если задачи нет")
    void getTaskReturnsNotFound() throws Exception {
        when(taskService.getTask(99)).thenThrow(new TaskNotFoundException(99));

        mockMvc.perform(get("/api/tasks/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Задача с id 99 не найдена"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @DisplayName("POST /api/tasks создаёт задачу и возвращает 201")
    void createTaskReturnsCreated() throws Exception {
        var request = new CreateTaskRequestDto("title", "OPEN").description("description");
        when(taskService.createTask(any(CreateTaskRequestDto.class)))
                .thenReturn(new CreateTaskResponseDto("Создана новая задача"));

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Создана новая задача"));

        verify(taskService).createTask(request);
    }

    @Test
    @DisplayName("PUT /api/tasks/{id} обновляет задачу")
    void updateTaskReturnsUpdated() throws Exception {
        var request = new UpdateTaskRequestDto("new", "DONE").id(1).description("nd");
        when(taskService.updateTask(anyInt(), any(UpdateTaskRequestDto.class)))
                .thenReturn(new UpdateTaskResponseDto("Задача обновлена"));

        mockMvc.perform(put("/api/tasks/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Задача обновлена"));

        verify(taskService).updateTask(1, request);
    }

    @Test
    @DisplayName("PUT /api/tasks/{id} возвращает 404, если задачи нет")
    void updateTaskReturnsNotFound() throws Exception {
        var request = new UpdateTaskRequestDto("new", "DONE").id(99).description("nd");
        when(taskService.updateTask(anyInt(), any(UpdateTaskRequestDto.class)))
                .thenThrow(new TaskNotFoundException(99));

        mockMvc.perform(put("/api/tasks/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Задача с id 99 не найдена"));
    }

    @Test
    @DisplayName("DELETE /api/tasks/{id} удаляет задачу")
    void deleteTaskReturnsDeleted() throws Exception {
        when(taskService.deleteTask(1)).thenReturn(new DeleteTaskResponseDto("Задача удалена"));

        mockMvc.perform(delete("/api/tasks/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Задача удалена"));

        verify(taskService).deleteTask(1);
    }

    @Test
    @DisplayName("DELETE /api/tasks/{id} возвращает 404, если задачи нет")
    void deleteTaskReturnsNotFound() throws Exception {
        when(taskService.deleteTask(99)).thenThrow(new TaskNotFoundException(99));

        mockMvc.perform(delete("/api/tasks/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Задача с id 99 не найдена"));
    }
}
