package ru.alfabank.education.repository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import ru.alfabank.education.dto.CreateTaskRequestDto;
import ru.alfabank.education.dto.TaskDto;
import ru.alfabank.education.dto.UpdateTaskRequestDto;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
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
        verify(jdbcTemplate).execute(contains("CREATE TABLE IF NOT EXISTS task"));
    }

    @Test
    void findAllReturnsTasksMappedByJdbcTemplate() {
        TaskDto expected = new TaskDto(1, "title", "status").description("description");
        when(jdbcTemplate.query(contains("SELECT"), any(BeanPropertyRowMapper.class)))
                .thenReturn(List.of(expected));

        List<TaskDto> result = repository.findAll();

        assertEquals(List.of(expected), result);
        verify(jdbcTemplate).query(contains("SELECT id, title, description, status"),
                any(BeanPropertyRowMapper.class));
    }

    @Test
    void findAllReturnsEmptyListWhenNoTasks() {
        when(jdbcTemplate.query(contains("SELECT"), any(BeanPropertyRowMapper.class)))
                .thenReturn(List.of());

        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void findByIdReturnsTaskWhenRowExists() {
        TaskDto expected = new TaskDto(5, "title", "OPEN").description("description");
        when(jdbcTemplate.query(contains("WHERE id = ?"), any(BeanPropertyRowMapper.class), eq(5)))
                .thenReturn(List.of(expected));

        assertEquals(Optional.of(expected), repository.findById(5));
        verify(jdbcTemplate).query(contains("WHERE id = ?"), any(BeanPropertyRowMapper.class), eq(5));
    }

    @Test
    void findByIdReturnsEmptyWhenRowMissing() {
        when(jdbcTemplate.query(contains("WHERE id = ?"), any(BeanPropertyRowMapper.class), eq(99)))
                .thenReturn(List.of());

        assertTrue(repository.findById(99).isEmpty());
    }

    @Test
    void searchByTitleOrDescriptionPassesPatternsToJdbcTemplate() {
        var expected = new TaskDto(2, "title", "status").description("description");
        when(jdbcTemplate.query(contains("ILIKE"), any(BeanPropertyRowMapper.class),
                eq("%foo%"), eq("%foo%")))
                .thenReturn(List.of(expected));

        List<TaskDto> result = repository.searchByTitleOrDescription("foo");

        assertEquals(List.of(expected), result);
        verify(jdbcTemplate).query(
                contains("title ILIKE ? OR description ILIKE ?"),
                any(BeanPropertyRowMapper.class),
                eq("%foo%"),
                eq("%foo%"));
    }

    @Test
    void saveInsertsTaskUsingDtoValues() {
        var dto = new CreateTaskRequestDto("title", "status").description("description");

        repository.save(dto);

        verify(jdbcTemplate).update(
                contains("INSERT INTO task"),
                eq(dto.getTitle()),
                eq(dto.getDescription()),
                eq(dto.getStatus()));
    }

    @Test
    void deleteByIdPassesIdToJdbcTemplate() {
        when(jdbcTemplate.update(contains("DELETE FROM task"), eq(10))).thenReturn(1);

        int result = repository.deleteById(10);

        assertEquals(1, result);
        verify(jdbcTemplate).update(contains("DELETE FROM task"), eq(10));
    }

    @Test
    void deleteByIdReturnsZeroWhenNoRowAffected() {
        when(jdbcTemplate.update(contains("DELETE FROM task"), eq(99))).thenReturn(0);

        assertEquals(0, repository.deleteById(99));
    }

    @Test
    void updatePassesDtoFieldsAndPathIdToJdbcTemplate() {
        var dto = new UpdateTaskRequestDto("title", "status").id(999).description("description");
        when(jdbcTemplate.update(contains("UPDATE task"),
                eq(dto.getTitle()), eq(dto.getDescription()), eq(dto.getStatus()), eq(7)))
                .thenReturn(1);

        int result = repository.update(7, dto);

        assertEquals(1, result);
        verify(jdbcTemplate).update(
                contains("UPDATE task"),
                eq(dto.getTitle()),
                eq(dto.getDescription()),
                eq(dto.getStatus()),
                eq(7));
    }

    @Test
    void constructorPropagatesExceptionWhenTableCreationFails() {
        doThrow(new IllegalStateException("db down"))
                .when(jdbcTemplate).execute(contains("CREATE TABLE"));

        assertThrows(IllegalStateException.class, () -> new TaskRepository(jdbcTemplate));
    }
}
