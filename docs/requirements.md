# Талаптар және тексерілетін дәлелдер

Негіз: пайдаланушы берген 100 балдық рубрика және міндетті технологиялар суреті.
Суреттің оң жағы қиылған: көрінбейтін мәтін дәлме-дәл қалпына келтірілді деп есептелмейді.
SQLite үшін CRUD, файлдар үшін CSV **және** JSON, көпағындылық үшін ExecutorService таңдалды.

## Бағалау рубрикасы

| Критерий | Балл | Жобадағы дәлел |
|---|---:|---|
| Research: ұйым, акторлар, талаптар | 15 | [research.md](research.md), осы талаптар тізімі |
| UML: Use Case, Class, Sequence | 20 | [uml/](uml/), PNG + `.puml`, [кодқа сәйкестік](uml/README.md) |
| Жұмыс істейтін Java функционалы | 20 | Main, HospitalDemo, JSON саясаттары, [тексеру](verification/RESULTS.md) |
| ООП, коллекциялар, exception, файл | 15 | Төмендегі технологиялар кестесі |
| Код сапасы | 5 | `kz.abac`, `kz.abac.audit`, `kz.abac.repo` пакеттері; immutable модельдер |
| GitHub құрылым, README, тарих | 10 | [README](../README.md), [GitHub рәсімі](solo-work.md), нақты commits/PR/Actions |
| Қорғау: баяндама, демо, жауаптар | 15 | [defense.md](defense.md); қорғауды студент өзі орындайды |
| JUnit | +5 | `src/test/java/kz/abac`, Maven Surefire, Actions |

Бұл — дәлелдердің картасы. Соңғы балды оқытушы қояды.

## Міндетті технологиялар

| Талап | Іске асырылған бөлік | Тексеру |
|---|---|---|
| ООП, интерфейстер, полиморфизм | `RuleNode` → Condition/And/Or/Not; `Repository<T>` → memory/SQLite | Class UML, PolicyEngineTest |
| Инкапсуляция және мұрагерлік | private final, immutable көшірмелер; PolicyException/AuditException extends RuntimeException | RuleNode және AttributeContext; exception tests |
| List, Set, Map; Generics | List саясаттар; Set бірегей ID/рөлдер; Map атрибуттар; Repository<T> | PolicyLoader, AuditStats, Repository |
| Stream API | filter/count; groupingBy/counting; рөлдер жиыны; findWhere | AuditIntegrationTest, repository tests |
| SQLite + JDBC + CRUD | PreparedStatement; save=INSERT/UPDATE, find=SELECT, delete=DELETE | SqliteAuditRepositoryTest, AuditIntegrationTest |
| Файлдар | PolicyLoader/RequestLoader JSON оқу; AuditExporter CSV/JSON жазу | HospitalDemoTest, StrictPolicyInputTest |
| Көпағындылық | ExecutorService, Future; нәтижелер реті; synchronized repository; shutdown | BatchEvaluatorTest; 200 SQLite және 500 memory жазба |
| Maven және кемінде 3 JUnit тест | Стандартты src құрылымы; failIfNoTests=true; JDK 17+ | `mvn clean verify`; [RESULTS](verification/RESULTS.md) |
| Branch / Pull Request | `feat/coursework-compliance` тармағы және PR | GitHub-тағы нақты өзгерістер |
| ДҚ схемасы | [db/schema.sql](db/schema.sql), PNG және PlantUML | SqliteAuditRepository CREATE TABLE-мен сәйкес |

Жеке репозиторий бір студентке тиесілі. Branch/PR жұмыс тәсілі қолданылады;
басқа студенттер қатыспаса, командалық үлес ойдан көрсетілмейді. Егер оқытушы нақты
бірлескен жұмысты міндеттесе, топ мүшелерінің өз үлесі бөлек қажет.

## Функционалдық қабылдау өлшемдері

| ID | Шарт | Күтілетін нәтиже |
|---|---|---|
| F1 | Дәрігер, өз бөлімі, corporate, read | PERMIT / H1 |
| F2 | Дәрігер, басқа бөлім, emergency=false | DENY |
| F3 | Дәрігер, басқа бөлім, emergency=true, corporate, read | PERMIT / H3; аудитте сақталады |
| F4 | Мейірбике, өз бөлімі, 08:00–18:00, corporate, read | PERMIT / H2; 18:00 кірмейді |
| F5 | Мейірбике prescribe / тіркеуші read | DENY / H4 немесе H5 |
| F6 | Missing/blank device, оның ішінде NOT(device) | INDETERMINATE → дәлелденбеген рұқсат → DENY |
| F7 | PERMIT пен нақты немесе ықтимал DENY қатар | DENY басым |
| F8 | Дерекқор жазылмайды | AuditException; рұқсат қайтарылмайды |
| F9 | Бос аудитке 8 hospital сұраныс | 3 PERMIT, 5 DENY; 8 SQLite/JSON жазба |
| F10 | Сол демоны қайта орындау | 16 жазба; 6 PERMIT, 10 DENY |
| F11 | JSON конфигурациясы қате | PolicyException, нөлден өздігінен рұқсат жасалмайды |

## Шектеулер

Қауіпсіздік ережелері — оқу моделінің жорамалдары; UMC-нің ішкі ережелері емес.
Жүйе identity provider, login, нақты медициналық жазбалар және UI бермейді.
Атрибуттардың шынайылығын сыртқы жүйе растауы керек. SQLite CRUD оқу талабын көрсетуге
арналған: аудит tamper-proof емес. Batch толығымен бір транзакция емес.
Негізгі `policies.json` ішіндегі NOT(device=unknown) — NOT семантикасының демонстрациясы;
аурухана саясаттары нақты `device=corporate` шартымен шектеледі.
