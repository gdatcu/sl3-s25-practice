# SL3 – Sesiunea 25: Self-Healing Automation (Healenium) și Local LLMs

Proiect Maven (Java 21, Selenide + TestNG) folosit în **Curs 25 – Material auxiliar**.
Testele rulează pe **hapifyMe** (`https://apps.qualiadept.eu/hapifyme`) printr-un **Selenium Grid**
în Docker, iar **Healenium** „vindecă” selectorii stricați.

> Testele **nu au nevoie de credențiale** și **nu creează conturi**: folosesc un cont inexistent
> (mesajul „Email or password was incorrect”) și emailuri diferite la înregistrare („Emails don't match.”).

## Cheatsheet

Toate comenzile din sesiune (Docker Compose, PostgreSQL, Maven, Ollama, `curl`), explicate și cu trimitere la secțiunea din material:

- 🌍 **Online (pentru cursanți):** https://gdatcu.github.io/sl3-s25-practice/ – GitHub Pages, cu butoane „Copiază”
- 📄 [docs/CHEATSHEET.md](docs/CHEATSHEET.md) – se citește direct pe GitHub
- 🌐 [docs/Cheatsheet_S25.html](docs/Cheatsheet_S25.html) – cu butoane „Copiază”; descarcă fișierul (butonul *Download raw file*) și deschide-l în browser

## Ce pornește Docker

| Container | Imagine | Port | Rol |
|---|---|---|---|
| `postgres-db` | `postgres:15.5-alpine` | 5432 | „Memoria”: selectori, istoric, vindecări |
| `hlm-backend` | `healenium/hlm-backend:4.0.0` | 7878 | „Creierul” + raportul de vindecare |
| `selector-imitator` | `healenium/hlm-selector-imitator:1.6` | 8000 | Construiește selectorul CSS pentru elementul găsit |
| `selenium-chrome` | `selenium/standalone-chrome:4.54.0-20261124` | 4444, 7900 | Browserul (Selenium Grid) |

```bash
docker compose -f docker-compose-healenium.yaml up -d
docker compose -f docker-compose-healenium.yaml ps
```

- Selenium Grid UI: http://localhost:4444/ui
- Browserul „live” (noVNC): http://localhost:7900
- Raportul Healenium: http://localhost:7878/healenium/report/

## Ordinea de rulare (contează!)

```bash
mvn test -Dtest=HealeniumLoginTest     # 1. Golden Run: Healenium salvează selectorii corecți
mvn test -Dtest=HealingDemoTest        # 2. Butonul "Login" devine "Sign in" -> testul se vindecă
mvn test -Dtest=RegisterHealedTest     # 3. Tema "Register" (golden + healed, în aceeași clasă)
mvn test -Dtest=DisableHealingTest     # 4. Test negativ cu @DisableHealing
```

Demo-uri (doar afișează rezultatul):

```bash
mvn test -Dtest=AppBrokenDemoTest                        # schimbare care strică aplicația, nu doar testul
mvn test -Dtest=FalsePositiveDemoTest                    # score-cap 0.6: nicio vindecare greșită
mvn test -Dtest=FalsePositiveDemoTest -Dscore-cap=0.2    # score-cap prea mic: false positive
```

## Probleme întâlnite la verificarea proiectului

| Eroare | Cauză | Soluție |
|---|---|---|
| `hlm-backend` repornește: `password authentication failed for user "healenium_user"` | Backend-ul 4.0.0 folosește o parolă separată pentru migrarea schemei | `SPRING_LIQUIBASE_PASSWORD` = aceeași parolă ca `POSTGRES_PASSWORD` |
| `UndeclaredThrowableException ... Unable to create a BiDi connection` | Selenide 7 cere WebDriver BiDi prin `SelfHealingDriver` | `options.setCapability("webSocketUrl", true)` |
| `NoClassDefFoundError: com/google/inject/Injector` | TestNG 7.12 nu mai aduce Guice, dar Healenium inspectează clasele TestNG | dependența `com.google.inject:guice` (scope test) |
| `Element not found {#emailId}` (intermitent; uneori pică aproape toate testele) | Protecția anti-bot a serverului de hosting (Imunify360) trimite browserului automatizat o pagină de verificare în locul aplicației | Deschide sursa salvată în `target/selenide-reports/*.html`: dacă titlul e „One moment, please...” (formularul `wsidchk-form`), e blocarea serverului, nu un bug. Rulează din nou peste câteva minute; nu ocoli protecția din cod. Soluția definitivă: o excepție pe server pentru aplicația de test. IPv6 dezactivat în `selenium-chrome` a rămas doar ca precauție |

## Ollama (Capitolul 3.4 / 4.3)

Job-ul `ollama` din GitHub Actions rulează `llama3.2:3b` pe CPU (fără GPU) cu prompturile din `prompts/`.
Local: `ollama run llama3.2:3b` (aprox. 2 GB).
