package ua.ivanenko.course.integration;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

/** На чистій базі Liquibase сам створює таблицю, view і функцію (ddl-auto: validate). */
class LiquibaseMigrationIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void allChangeSetsAreApplied() {
        Integer applied = jdbc.queryForObject("SELECT count(*) FROM databasechangelog", Integer.class);
        assertThat(applied).isGreaterThanOrEqualTo(7);
    }

    @Test
    void tableViewAndFunctionExist() {
        assertThat(jdbc.queryForObject(
                "SELECT count(*) FROM information_schema.tables WHERE table_name = 'courses'",
                Integer.class)).isEqualTo(1);
        assertThat(jdbc.queryForObject(
                "SELECT count(*) FROM information_schema.views WHERE table_name = 'courses_big'",
                Integer.class)).isEqualTo(1);
        assertThat(jdbc.queryForObject(
                "SELECT count(*) FROM pg_proc WHERE proname = 'count_courses_by_instructor'",
                Integer.class)).isEqualTo(1);
    }
}
