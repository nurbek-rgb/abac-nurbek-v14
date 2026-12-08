package kz.abac;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.TreeMap;
import kz.abac.audit.AuditExporter;
import kz.abac.audit.AuditStats;
import kz.abac.audit.AuditedEngine;
import kz.abac.repo.SqliteAuditRepository;

/** JSON requests -> concurrent evaluation -> durable audit -> Stream reports. */
public final class HospitalDemo {
    private HospitalDemo() {}

    public static void main(String[] args) throws IOException {
        Path policies = Path.of(args.length > 0 ? args[0] : "policies-hospital.json");
        Path requests = Path.of(args.length > 1 ? args[1] : "data/requests-hospital.json");
        Path output = Path.of(args.length > 2 ? args[2] : "output");
        // Validate inputs before creating a database or starting workers.
        PolicyEngine engine = new PolicyEngine(PolicyLoader.load(policies));
        List<AttributeContext> contexts = RequestLoader.load(requests);
        Files.createDirectories(output);
        System.out.println("ABAC | Ауруханадағы қолжетімділікті тексеру");
        System.out.println("Сұраныс: " + contexts.size() + " | Worker: 4 | SQLite аудит");
        try (var repository = new SqliteAuditRepository("jdbc:sqlite:" + output.resolve("audit.db").toAbsolutePath())) {
            var audited = new AuditedEngine(engine, repository);
            try (var batch = new BatchEvaluator(audited::evaluate, 4)) {
                List<Decision> decisions = batch.evaluateAll(contexts);
                for (int i = 0; i < decisions.size(); i++) {
                    System.out.println((i + 1) + ". " + decisions.get(i));
                }
                long permits = decisions.stream().filter(Decision::isPermit).count();
                System.out.printf("Осы іске қосу: %d PERMIT / %d DENY%n", permits, decisions.size() - permits);
            }
            var records = repository.findAll();
            AuditStats stats = AuditStats.from(records);
            System.out.printf("Жиналған аудит: %d жазба | %d PERMIT / %d DENY | H3: %d%n",
                    stats.total(), stats.permits(), stats.denies(), stats.emergencyPermits());
            System.out.println("Рөлдер бойынша (Stream API): " + new TreeMap<>(stats.byRole()));
            AuditExporter.toCsv(records, output.resolve("audit.csv"));
            AuditExporter.toJson(records, output.resolve("audit.json"));
            System.out.println("Файлдар: " + output.resolve("audit.db") + ", "
                    + output.resolve("audit.csv") + ", " + output.resolve("audit.json"));
        }
    }
}
