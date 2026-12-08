# GitHub: жеке жоба, branch және Pull Request

Репозиторий ашық (public). Бір студенттің жеке жұмысы; басқа авторлардың үлесі ойдан қосылмайды.
Түзетулер `feat/coursework-compliance` тармағында жасалады, PR арқылы main-ге біріктіріледі.
`.github/workflows/ci.yml` push/PR кезінде JDK 17 және 21 үшін Maven тексеруін орындайды.

## Тарихтың шынайылығы

Бастапқы main: `fefaa8b`. Ол 38 commit қамтиды, күндері 2026-10-27, 11-06, 11-13,
11-20 және 11-27 болып бөлінген. Ескі upload/delete атаулары мен даталары өзгертілмейді.
Бұл сессиядағы жаңа жұмыстар 2026-12-08 күні мағыналы бөліктерге бөлінді:
Maven құрылымы, JSON саясаттар, build тексеруі, іске қосу, демо, JUnit, CI, UML,
зерттеу/талаптар, қорғау, нақты тексеру материалдары және README.

Жаңа бірнеше commit-тің бір күнде жасалуы оларды бүкіл семестрге таратып көрсетпейді.
Бұрынғы кезеңдердің маңызын оқытушы нақты diff арқылы бағалайды. GitHub тарихының бар болуы
барлық баллға кепілдік емес; commit мазмұны мен жобаға қатысу түсіндірілуі тиіс.

```bash
git log --date=short --pretty=format:"%h %ad %s"
git log --stat
```

## Репозиторий атауы

Талап: `java-project-<тегі>-14`. Қазіргі атау: `abac-nurbek-v14`.
Тегінің латынша жазылуы расталғаннан кейін GitHub → Settings → General → Repository name
ішінде атауды сәйкестендіру керек. Егер тегі Ерғали болса: `java-project-ergali-14`.
Атау өзгерген соң clone командасы/README badge және жергілікті origin URL жаңартылады.

## Келесі нақты жұмысқа branch/PR

```bash
git switch main
git pull --ff-only
git switch -c feature/policy-validation
# Нақты өзгеріс жасаңыз, сосын:
mvn clean verify
git add src docs
git commit -m "Validate policy input before evaluation"
git push -u origin feature/policy-validation
```

GitHub-та Pull requests → New pull request. PR-де нақты мінез-құлық пен тест нәтижесін
түсіндіріңіз. CI өткенін қарап, Merge pull request арқылы біріктіріңіз.
Commit санын сақтау керек болса, осы жобада squash орнына merge commit қолданыңыз.
Егер суреттегі командалық талап нақты бірнеше студентті көздесе, олардың өз branch/PR
үлесі қажет; бір адамның PR-і бірнеше адамның жұмысы ретінде көрсетілмейді.
