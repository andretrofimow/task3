package ru.alfabank.education.repository;

import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import ru.alfabank.education.dto.CreateTaskRequestDto;
import ru.alfabank.education.dto.TaskDto;
import ru.alfabank.education.dto.UpdateTaskRequestDto;

import java.util.List;
import java.util.Optional;

@Repository
public class TaskRepository {
    private final JdbcTemplate jdbcTemplate;

    private static final String CREATE_TABLE_SQL = """
            CREATE TABLE IF NOT EXISTS task (
                id          SERIAL PRIMARY KEY,
                title       VARCHAR(255) NOT NULL,
                description TEXT,
                status      VARCHAR(50) NOT NULL
            )
            """;

    private static final String INSERT_SQL = """
            INSERT INTO task (title, description, status)
            VALUES (?, ?, ?)
            """;

    private static final String FIND_ALL_SQL = """
            SELECT id, title, description, status
            FROM task
            """;

    private static final String FIND_BY_ID_SQL = """
            SELECT id, title, description, status
            FROM task
            WHERE id = ?
            """;

    private static final String DELETE_BY_ID_SQL = """
            DELETE FROM task WHERE id = ?
            """;

    private static final String UPDATE_SQL = """
            UPDATE task
            SET title = ?, description = ?, status = ?
            WHERE id = ?
            """;

    private static final String SEARCH_BY_TITLE_OR_DESCRIPTION_SQL = """
            SELECT id, title, description, status
            FROM task
            WHERE title ILIKE ? OR description ILIKE ?
            """;

    public TaskRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;

        createTableIfNotExists();
    }

    private void createTableIfNotExists() {
        jdbcTemplate.execute(CREATE_TABLE_SQL);
    }

    public List<TaskDto> findAll() {
        return jdbcTemplate.query(
                FIND_ALL_SQL,
                new BeanPropertyRowMapper<>(TaskDto.class)
        );
    }

    public Optional<TaskDto> findById(int id) {
        return jdbcTemplate.query(
                        FIND_BY_ID_SQL,
                        new BeanPropertyRowMapper<>(TaskDto.class),
                        id
                )
                .stream()
                .findFirst();
    }

    public List<TaskDto> searchByTitleOrDescription(String searchString) {
        String searchPattern = "%" + searchString + "%";

        return jdbcTemplate.query(
                SEARCH_BY_TITLE_OR_DESCRIPTION_SQL,
                new BeanPropertyRowMapper<>(TaskDto.class),
                searchPattern, // title
                searchPattern  // description
        );
    }

    public void save(CreateTaskRequestDto createTaskRequestDto) {
        jdbcTemplate.update(
                INSERT_SQL,
                createTaskRequestDto.getTitle(),
                createTaskRequestDto.getDescription(),
                createTaskRequestDto.getStatus()
        );
    }

    public int deleteById(int id) {
        return jdbcTemplate.update(
                DELETE_BY_ID_SQL,
                id
        );
    }

    public int update(int id, UpdateTaskRequestDto task) {
        return jdbcTemplate.update(
                UPDATE_SQL,
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                id
        );
    }
}
