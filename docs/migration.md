# Репозиторийді қалпына келтіру

2026-12-08 алдында main тармағында Java файлдары `main/`, тесттер `test/` ішінде тұрған.
Maven стандартты `src/main/java`, `src/test/java` іздейтіндіктен олар жиналмаған.
`policies.json` жоқ, `policies-hospital.json` өшірілген, ал run.bat жоқ dist JAR-ын іздеген.

Қазіргі құрылым:

- `main/` → `src/main/java/kz/abac/`, пакет атаулары сақталды.
- `test/` → `src/test/java/kz/abac/`, JUnit тесттері Maven арқылы табылады.
- H1–H5 саясаттары бұрынғы `5bf59e6` commit-тен қайтарылды.
- `policies.json` төрт демо сценарийлік саясатпен қайта жасалды; ол NOT семантикасын көрсетеді.
- run.bat/run.sh енді `target/abac-policy-engine-1.1.0-all.jar` қолданады.
- Maven Surefire `failIfNoTests=true`: тесттер жоқ build енді сәтті деп саналмайды.
- Ескі тексеру файлдары тарихи материал ретінде қалды; ағымдағы дәлелдер `verification/current/` ішінде.

Таза clone үшін `mvn clean verify`, кейін `run.bat --hospital` немесе `sh run.sh --hospital`.
Саясат өзгерісі бірден оқылады; Java код өзгерсе JAR-ды `mvn clean verify` арқылы қайта жинаңыз.
