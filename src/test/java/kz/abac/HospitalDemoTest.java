package kz.abac;

import static org.junit.jupiter.api.Assertions.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import kz.abac.audit.AuditStats;
import kz.abac.repo.SqliteAuditRepository;

/** Exercises the shipped CLI entrypoint with real JSON, workers, JDBC and exports. */
class HospitalDemoTest {
    @TempDir Path directory;

    @Test
    void shippedDemoPersistsAndExportsAllEightDecisions() throws Exception {
        runDemo();
        try (var repository = openAudit()) {
            AuditStats stats = AuditStats.from(repository.findAll());
            assertEquals(8, stats.total());
            assertEquals(3, stats.permits());
            assertEquals(5, stats.denies());
            assertEquals(1, stats.emergencyPermits());
        }
        var rows = new ObjectMapper().readTree(directory.resolve("audit.json").toFile());
        assertEquals(8, rows.size());
        assertEquals(9, Files.readAllLines(directory.resolve("audit.csv")).size());
    }

    @Test
    void secondRunAppendsInsteadOfReplacingAudit() throws Exception {
        runDemo();
        runDemo();
        try (var repository = openAudit()) {
            AuditStats stats = AuditStats.from(repository.findAll());
            assertEquals(16, stats.total());
            assertEquals(6, stats.permits());
            assertEquals(10, stats.denies());
            assertEquals(16, repository.findAll().stream().map(r -> r.id()).distinct().count());
        }
        assertEquals(16, new ObjectMapper().readTree(directory.resolve("audit.json").toFile()).size());
    }

    @Test
    void malformedInputCreatesNoAuditDatabase() throws Exception {
        Path invalid = directory.resolve("invalid.json");
        Files.writeString(invalid, "[{\"role\": {\"nested\": true}}]");
        assertThrows(PolicyException.class, () -> HospitalDemo.main(new String[] {
                "policies-hospital.json", invalid.toString(), directory.resolve("rejected").toString()}));
        assertFalse(Files.exists(directory.resolve("rejected/audit.db")));
    }

    private void runDemo() throws Exception {
        HospitalDemo.main(new String[] {"policies-hospital.json", "data/requests-hospital.json", directory.toString()});
    }

    private SqliteAuditRepository openAudit() {
        return new SqliteAuditRepository("jdbc:sqlite:" + directory.resolve("audit.db"));
    }
}
