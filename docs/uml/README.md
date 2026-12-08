# UML мен кодтың сәйкестігі

PNG файлдары осы папкадағы PlantUML бастапқы файлдарынан жасалады. Сурет пен код бір нұсқаны сипаттайды.

| Диаграмма элементі | Нақты Java коды |
|---|---|
| RuleNode, үш мәнді логика | `src/main/java/kz/abac/RuleNode.java`, `MatchResult.java` |
| Condition/AND/OR/NOT | `ConditionNode`, `AndNode`, `OrNode`, `NotNode` implements RuleNode |
| Саясаттар ағашы және deny-overrides | `Policy.condition`, `PolicyEngine.policies`, `PolicyEngine.evaluate` |
| JSON оқу | `PolicyLoader.load/parse`, `RequestLoader.load` |
| Параллель бағалау | `BatchEvaluator.evaluateAll`, `ExecutorService`, `Future` |
| Аудитті міндетті сақтау | `AuditedEngine.evaluate`: engine → repository.save → return |
| Generic CRUD | `Repository<T>`; `save` ID жоқта INSERT, барда UPDATE |
| SQLite және memory іске асырулары | `SqliteAuditRepository`, `InMemoryAuditRepository` |
| Агрегация және экспорт | `AuditStats.from`, `AuditExporter.toCsv/toJson` |
| Use Case: жүктеу/бағалау | `Main.main`, `HospitalDemo.main` |
| Use Case: batch/аудит/есеп | `HospitalDemo.main` — іске қосу соңында бәрін орындайды |
| Sequence: NOT(device) | `data/security-policy.json`, `MissingAttributeSecurityTest`, `StrictPolicyInputTest` |
| ДҚ кестесі | `SqliteAuditRepository` CREATE TABLE ↔ `../db/schema.sql` |

Class диаграммасында оқуға ыңғайлы болу үшін entry point `Main`, `HospitalDemo`,
`PolicyException`/`AuditException` (екеуі де `RuntimeException` мұрагерлері),
`AttributeContext.Builder`, `ConditionNode.Operator` және private helper әдістері көрсетілмеген.
`BatchEvaluator` және `SqliteAuditRepository` — `AutoCloseable` іске асырулары.
`Decision`, `AuditRecord`, `AuditStats` — Java record; көрсетілген public әдістер record accessors.

Use Case диаграммасы консольдік жұмысты сипаттайды. Дәрігер/мейірбике/тіркеуші —
JSON сұранысындағы домен рөлдері; жеке login интерфейсі немесе медицина карталарын сақтау жоқ.
Қарапайым `Main` аудитсіз бағалайды, ал `HospitalDemo` әр шешімді SQLite-ге жазады.

Қайта жасау (PlantUML және Graphviz орнатылғанда):

```bash
java -jar plantuml.jar -charset UTF-8 -tpng docs/uml/*.puml docs/db/schema.puml
```
