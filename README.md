# ABAC Policy Engine — 14-нұсқа

[![Java CI](https://github.com/nurbek-rgb/abac-nurbek-v14/actions/workflows/ci.yml/badge.svg)](https://github.com/nurbek-rgb/abac-nurbek-v14/actions/workflows/ci.yml)

**Ауруханадағы жазбаларға қолжетімділікті атрибуттар арқылы басқарудың консольдік оқу жобасы.**
Java 17+, Maven, SQLite/JDBC, JSON, Stream API, ExecutorService және JUnit 5.

Зерттеу ұйымы — **University Medical Center (UMC)**. Қозғалтқыш қызметкер рөлін,
бөлімін, құрылғысын, әрекетін, уақытын және шұғыл жағдайын тексеріп, **PERMIT / DENY**
шешімін себебімен береді. Ережелер Java кодында бекітілмейді: олар JSON-нан оқылады.
Нақты ұйымның ішкі деректері/пациент деректері қолданылмаған; H1–H5 — оқу моделінің ережелері.
[Зерттеу](docs/research.md) · [Талаптар мен бағалау](docs/requirements.md) · [Қорғау](docs/defense.md)

## Іске қосу

**JDK 17 немесе жоғары**, **Maven 3.8.6 немесе жоғары** керек. Алғашқы build тәуелділіктерді
интернеттен жүктейді. Командаларды `pom.xml` орналасқан папкада орындаңыз.

```bash
git clone https://github.com/nurbek-rgb/abac-nurbek-v14.git
cd abac-nurbek-v14
java -version
mvn -version
mvn clean verify
java -jar target/abac-policy-engine-1.1.0-all.jar
java -jar target/abac-policy-engine-1.1.0-all.jar --hospital
```

Қысқа командалар:

| Орта | Негізгі 6 сценарий | Ауруханадағы 8 сұраныс |
|---|---|---|
| Windows CMD | `run.bat` | `run.bat --hospital` |
| Windows PowerShell | `.\run.bat` | `.\run.bat --hospital` |
| Linux / macOS | `sh run.sh` | `sh run.sh --hospital` |

JAR жоқ болса, launcher алдымен Maven тексеруімен жинайды. Java кодын өзгерткеннен
кейін **`mvn clean verify` арқылы қайта жинаңыз**. Саясат JSON файлдары әр іске қосуда қайта оқылады.

### IntelliJ IDEA

1. File → Open → репозиторийдің **pom.xml** файлын жоба ретінде ашыңыз.
2. Project SDK және Maven Runner JRE → **JDK 17+**; Maven жобасын reload жасаңыз.
3. `src/main/java/kz/abac/Main.java` немесе `HospitalDemo.java` → Run.
4. Working directory — `pom.xml` тұрған папка.

Maven арқылы екі entry point та қолжетімді:

```bash
mvn compile exec:java
mvn compile exec:java -Dexec.mainClass=kz.abac.HospitalDemo
```

### Өз сұраныстарыңмен

```bash
java -jar target/abac-policy-engine-1.1.0-all.jar policies.json
java -jar target/abac-policy-engine-1.1.0-all.jar --hospital policies-hospital.json data/requests-hospital.json output/demo-01
```

`--hospital` соңындағы аргументтер: саясат файлы, сұраныстар файлы, нәтижелер папкасы.
Жаңа папкада **3 PERMIT, 5 DENY**, SQLite-де **8 жазба**, H3 арқылы шұғыл рұқсат **1** болады.
Қайта орындағанда журналға қосылады: **16 жазба**. Экран «осы іске қосу» және «жиналған аудит»
нәтижесін бөлек көрсетеді. CSV/JSON бүкіл жиналған журналдан қайта жасалады.

## Экран суреттері

Төмендегі суреттер — нақты Java/Maven орындау журналдарының оқуға ыңғайланған көрінісі.
Бұл консольдік жоба; веб-интерфейс көрсетілмейді. Толық мәтіндер [verification/current](docs/verification/current/)
ішінде, қайта түсіру құралы — [capture-screenshots.py](scripts/capture-screenshots.py).

### Қолжетімділік шешімдері

![Алты нақты ABAC сценарийі](docs/screenshots/main-demo.png)

### SQLite аудиті және Stream есебі

![Аурухана демосы: 3 PERMIT және 5 DENY](docs/screenshots/hospital-demo.png)

### JUnit тексеруі

![102 JUnit тесті: 0 қате](docs/screenshots/maven-verify.png)

## Құрылым

```text
src/main/java/kz/abac/       саясат қозғалтқышы, ережелер, loaders, демо, batch
src/main/java/kz/abac/audit/ аудит моделі, Stream статистикасы, CSV/JSON экспорт
src/main/java/kz/abac/repo/  Repository<T>, memory және SQLite CRUD
src/test/java/kz/abac/      JUnit 5 тесттері
data/                      JSON сұраныстар, NOT қауіпсіздік мысалы
docs/research.md            ұйымды зерттеу, акторлар, талаптардың негізі
docs/requirements.md        100 балдық рубрика мен технологиялар картасы
docs/uml/                   Use Case / Class / Sequence: PNG + PlantUML
docs/db/                    SQLite схемасы: PNG + SQL + PlantUML
docs/screenshots/           нақты орындау нәтижелерінің суреттері
docs/verification/current/ нақты тест және демо журналдары
docs/defense.md             баяндама, демо және сұрақ–жауап
.github/workflows/ci.yml    Java 17/21 CI
policies.json               негізгі P1–P4 демонстрациялық саясаттар
policies-hospital.json      H1–H5 аурухана саясаты
pom.xml                    Maven конфигурациясы
run.bat / run.sh            іске қосу
.gitignore                 target/, .idea/, *.class, output/ және т.б.
```

## Суреттегі міндетті технологиялар

| Талап | Нақты іске асыру |
|---|---|
| ООП | RuleNode интерфейсі, төрт іске асыруы, полиморфизм; private final; exception мұрагерлігі |
| Коллекциялар және Generics | List саясаттар/нәтижелер, Set ID/рөлдер, Map атрибуттар, Repository<T> |
| Stream API | AuditStats: filter/count/groupingBy; Repository.findWhere; CSV/JSON mapping |
| SQLite + JDBC + CRUD | SqliteAuditRepository: INSERT, SELECT, UPDATE, DELETE; PreparedStatement |
| Файлдар | PolicyLoader/RequestLoader JSON оқу; AuditExporter CSV/JSON жазу |
| Көпағындылық | BatchEvaluator: ExecutorService + Future; synchronized аудит |
| Maven + JUnit | **102 тест өтті**, стандарт src құрылымы, тест жоқ болса build тоқтайды |
| Branch / Pull Request | feat/coursework-compliance; GitHub Actions; [жұмыс тәртібі](docs/solo-work.md) |
| Зерттеу, UML, ДҚ, қорғау | docs/research.md, docs/uml, docs/db, docs/defense.md |

Суреттің оң жағы қиылған; көрінген талаптар мен қабылданған жорамалдар [requirements.md](docs/requirements.md) ішінде.

## UML және деректер қоры

[Use Case](docs/uml/use-case.png) · [Class](docs/uml/class.png) · [Sequence](docs/uml/sequence.png) ·
[SQLite схемасы](docs/db/schema.png) · [Кодпен сәйкестік кестесі](docs/uml/README.md)

Әр PNG-нің өңделетін `.puml` бастапқы файлы жанында сақталған.
Дерекқорда бір `audit_records` кестесі бар: id, timestamp, attributes_json, effect, policy_id, reason.
Пациенттің медициналық карталарын сақтайтын кестелер жоқ; сұраныстың атрибуттары ғана аудитке жазылады.

## Қауіпсіздік логикасы

- Нақты сәйкес DENY кез келген PERMIT-тен басым.
- DENY шартын тексеруге дерек жетпесе, рұқсат берілмейді.
- Шарттар `TRUE / FALSE / INDETERMINATE` қайтарады; **NOT(INDETERMINATE) = INDETERMINATE**.
- Ешбір PERMIT дәлелденбесе → default DENY.
- OR ішінде басқа толық дәлелденген TRUE тармағы рұқсат шартын қанағаттандыра алады.
- AuditedEngine аудитті жаза алмаса, exception шығады, PERMIT қайтарылмайды.

`policies.json` ішіндегі NOT(device=unknown) — үш мәнді логиканың демонстрациясы;
ол барлық бейтаныс device атауын шектейтін whitelist емес. Аурухана саясаттарында
нақты **device=corporate** шарты қолданылады. Бұл толық XACML іске асыруы емес.

## Тексеру және GitHub тарихы

`mvn clean verify`: **102 тест, 0 failures, 0 errors, 0 skipped**.
[Нақты есеп](docs/verification/RESULTS.md), [Actions](https://github.com/nurbek-rgb/abac-nurbek-v14/actions).
CI JDK 17/21-де тесттерді, дайын JAR-ды және SQLite/JSON нәтижесін тексереді.

Бұрынғы 38 commit 2026 жылғы қазан–қараша күндерімен сақталды. Жаңа түзетулер 2026-12-08 күні
мағыналы commit-терге бөлінген; бұрынғы даталар өзгертілген жоқ.
Репозиторий public. **Атау талабы әлі бөлек:** `java-project-<тегі>-14`;
тегінің латынша жазылуы расталғанда атауын ауыстыру керек. [GitHub рәсімі](docs/solo-work.md).

## Шектеулер

Бұл — консольдік оқу моделі. Login, UI, желілік API және нақты пациент базасы жоқ.
`role/device/emergency` атрибуттарының шынайылығын сыртқы жүйе растауы тиіс.
Шұғыл рұқсаттар аудитке түседі, бірақ emergency белгісін қозғалтқыш өздігінен тексермейді.
SQLite аудиті өзгермейтін журнал емес: CRUD оқу үшін ашық. Batch бір атомарлы транзакция емес.
Қорғау мен соңғы бағалауды студент және оқытушы орындайды.
