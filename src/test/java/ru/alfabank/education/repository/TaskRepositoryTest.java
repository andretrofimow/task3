package ru.alfabank.education.repository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.DataClassRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import ru.alfabank.education.dto.CreateTaskDTO;
import ru.alfabank.education.dto.TaskDTO;
import ru.alfabank.education.dto.UpdateTaskDTO;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskRepositoryTest {
    private final JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
    private final TaskRepository repository = new TaskRepository(jdbcTemplate);

    @Test
    void constructorCreatesTableIfNotExists() {
        verify(jdbcTemplate).execute(anyString());
    }

    @Test
    void findAllReturnsTasksMappedByJdbcTemplate() {
        TaskDTO expected = new TaskDTO(1, "title", "description", "status");
        when(jdbcTemplate.query(anyString(), any(DataClassRowMapper.class)))
                .thenReturn(List.of(expected));

        List<TaskDTO> result = repository.findAll();

        assertEquals(List.of(expected), result);
        verify(jdbcTemplate).query(anyString(), any(DataClassRowMapper.class));
    }

    @Test
    void findAllReturnsEmptyListWhenNoTasks() {
        when(jdbcTemplate.query(anyString(), any(DataClassRowMapper.class)))
                .thenReturn(List.of());

        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void searchByTitleOrDescriptionPassesPatternsToJdbcTemplate() {
        TaskDTO expected = new TaskDTO(2, "title", "description", "status");
        when(jdbcTemplate.query(anyString(), any(DataClassRowMapper.class), any(Object[].class)))
                .thenReturn(List.of(expected));

        List<TaskDTO> result = repository.searchByTitleOrDescription("foo");

        assertEquals(List.of(expected), result);
        verify(jdbcTemplate).query(
                anyString(),
                any(DataClassRowMapper.class),
                eq("%foo%"),
                eq("%foo%"));
    }

    @Test
    void saveInsertsTaskUsingDtoValues() {
        CreateTaskDTO dto = new CreateTaskDTO("title", "description", "status");

        repository.save(dto);

        verify(jdbcTemplate).update(
                anyString(),
                eq(dto.title()),
                eq(dto.description()),
                eq(dto.status()));
    }

    @Test
    void deleteByIdPassesIdToJdbcTemplate() {
        when(jdbcTemplate.update(anyString(), eq(10))).thenReturn(1);

        int result = repository.deleteById(10);

        assertEquals(1, result);
        verify(jdbcTemplate).update(anyString(), eq(10));
    }

    @Test
    void deleteByIdReturnsZeroWhenNoRowAffected() {
        when(jdbcTemplate.update(anyString(), eq(99))).thenReturn(0);

        assertEquals(0, repository.deleteById(99));
    }

    @Test
    void updatePassesDtoFieldsAndIdToJdbcTemplate() {
        UpdateTaskDTO dto = new UpdateTaskDTO(7, "title", "description", "status");
        when(jdbcTemplate.update(anyString(), eq(dto.title()), eq(dto.description()), eq(dto.status()), eq(dto.id())))
                .thenReturn(1);

        int result = repository.update(dto);

        assertEquals(1, result);
        verify(jdbcTemplate).update(
                anyString(),
                eq(dto.title()),
                eq(dto.description()),
                eq(dto.status()),
                eq(dto.id()));
    }

    @Test
    void constructorPropagatesExceptionWhenTableCreationFails() {
        doThrow(new IllegalStateException("db down"))
                .when(jdbcTemplate).execute(anyString());

        assertThrows(IllegalStateException.class, () -> new TaskRepository(jdbcTemplate));
    }
}