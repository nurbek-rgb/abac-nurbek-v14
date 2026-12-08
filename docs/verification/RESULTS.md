# Нақты тексеру нәтижесі — 2026-12-08

Java: Eclipse Temurin 17.0.21.1; Maven 3.9.9; Linux x86_64.
Қазіргі нәтижелер `current/` ішінде. Басқа baseline/fixed файлдары — бұрынғы қауіпсіздік
тексеруінің тарихи материалдары; ағымдағы build нәтижесі ретінде қолданылмайды.

## Maven

```bash
mvn -B -ntp clean verify
```

**BUILD SUCCESS — 102 tests, 0 failures, 0 errors, 0 skipped.**
Осы ортада Maven Central үшін жергілікті proxy/truststore параметрлері қолданылды;
олар репозиторийге қосылмайды және кәдімгі компьютерде қажет емес.
Толық журнал: [maven-verify.txt](current/maven-verify.txt).

| Тест класы | Tests | Failures | Errors | Skipped |
|---|---:|---:|---:|---:|
| kz.abac.AuditIntegrationTest | 6 | 0 | 0 | 0 |
| kz.abac.BatchEvaluatorTest | 5 | 0 | 0 | 0 |
| kz.abac.ConditionNodeTest | 8 | 0 | 0 | 0 |
| kz.abac.HospitalDemoTest | 3 | 0 | 0 | 0 |
| kz.abac.HospitalPoliciesTest | 9 | 0 | 0 | 0 |
| kz.abac.MissingAttributeSecurityTest | 22 | 0 | 0 | 0 |
| kz.abac.PolicyEngineTest | 6 | 0 | 0 | 0 |
| kz.abac.PolicyLoaderTest | 10 | 0 | 0 | 0 |
| kz.abac.StrictPolicyInputTest | 10 | 0 | 0 | 0 |
| kz.abac.ThreeValuedLogicTest | 16 | 0 | 0 | 0 |
| kz.abac.repo.InMemoryAuditRepositoryTest | 3 | 0 | 0 | 0 |
| kz.abac.repo.SqliteAuditRepositoryTest | 4 | 0 | 0 | 0 |

## Орындалған бағдарлама

```bash
java -jar target/abac-policy-engine-1.1.0-all.jar
sh run.sh --hospital
```

- `mvn compile exec:java -Dexec.mainClass=kz.abac.HospitalDemo` да сәтті орындалды.
- Негізгі демо: 6 сценарий; device жоқ соңғы сұраныс DENY.
- Аурухана демосы: 8 сұраныс, 3 PERMIT, 5 DENY; H3 = 1.
- SQLite: 8 жазба; `PRAGMA integrity_check` → `ok`; schema.sql-мен сәйкестігі тексерілді.
- CSV: header + 8 жол; JSON: 8 объект.
- Екі рет іске қосқандағы 16 жазбаның сақталуы HospitalDemoTest арқылы тексерілді.
- Windows run.bat кодын тексердік; Linux ортасында Windows batch іске қосылған жоқ.
- PlantUML бастапқы файлдарынан барлық UML/ДҚ PNG қайта жасалды.

[Main журналы](current/main-demo.txt) · [Hospital журналы](current/hospital-demo.txt) ·
[SQLite тексеруі](current/sqlite-check.txt) · [CSV](current/audit.csv) · [JSON](current/audit.json)

GitHub Actions JDK 17 және 21-де `mvn clean verify`, JAR және DB/JSON smoke check орындайды.
Нақты соңғы мәртебені репозиторийдің Actions бетінен қараңыз; осы статикалық есеп
болашақ commit-тердің тексеруін алмастырмайды.
