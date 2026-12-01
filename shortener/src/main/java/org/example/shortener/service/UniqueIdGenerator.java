package org.example.shortener.service;

import jakarta.annotation.PostConstruct;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;

@Component
public class UniqueIdGenerator {
    private static final String SEQUENCE = "short_url_code_seq";
    // 62^6: the first generated ID encodes to a 7-character Base62 code
    private static final long START = 56_800_235_584L;

    private final JdbcTemplate jdbc;

    public UniqueIdGenerator(DataSource dataSource) {
        this.jdbc = new JdbcTemplate(dataSource);
    }

    // Creates the sequence on first startup, so no manual SQL is needed
    @PostConstruct
    void createSequenceIfMissing() {
        jdbc.execute("CREATE SEQUENCE IF NOT EXISTS " + SEQUENCE
                + " START WITH " + START + " INCREMENT BY 1");
    }

    public long nextId() {
        Long id = jdbc.queryForObject("SELECT nextval('" + SEQUENCE + "')", Long.class);
        if (id == null) throw new IllegalStateException("Could not generate an ID");
        return id;
    }
}
