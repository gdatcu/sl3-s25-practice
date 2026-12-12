# Cheatsheet – Sesiunea 25: Self-Healing (Healenium) și AI local (Ollama)

Toate comenzile și setările folosite în **Curs 25 – Material auxiliar**, grupate pe unelte.
Coloana **Unde** trimite la secțiunea din material (ex. `2.3` = Capitolul 2, secțiunea 2.3; `CI` = folosită în [workflow-ul GitHub Actions](../.github/workflows/healenium.yml)).

Rulează comenzile din folderul proiectului (unde sunt `docker-compose-healenium.yaml` și `pom.xml`).
Varianta cu butoane de copiere: [Cheatsheet_S25.html](Cheatsheet_S25.html) (descarcă fișierul și deschide-l în browser).

## Cuprins

- [C.1 Docker Compose și containere](#c1-docker-compose-și-containere)
- [C.2 Baza de date Healenium (PostgreSQL)](#c2-baza-de-date-healenium-postgresql)
- [C.3 Maven: rularea testelor](#c3-maven-rularea-testelor)
- [C.4 Ollama (AI local)](#c4-ollama-ai-local)
- [C.5 Verificări rapide: adrese și curl](#c5-verificări-rapide-adrese-și-curl)
- [C.6 Setări de reținut](#c6-setări-de-reținut)
- [C.7 Fragmente de cod de reținut](#c7-fragmente-de-cod-de-reținut)

## C.1 Docker Compose și containere

| Comandă | Ce face | Unde |
|---|---|---|
| `docker compose -f docker-compose-healenium.yaml pull` | Descarcă cele 4 imagini (~2 GB). O dată, înainte de curs; din nou când schimbi versiunile. | 1.4, 4.2 |
| `docker compose -f docker-compose-healenium.yaml up -d` | Pornește tot stack-ul în fundal (-d = detached). | 1.4, 1.7 |
| `docker compose -f docker-compose-healenium.yaml ps` | Arată starea containerelor: trebuie să fie 4 „Up”, iar postgres-db „healthy”. | 1.7, 2.4 |
| `docker ps` | Toate containerele care rulează pe calculator, nu doar cele din compose. | 1.7 |
| `docker logs hlm-backend` | Log-urile backend-ului. Prima verificare când hlm-backend apare „Restarting”. | 1.8 |
| `docker logs hlm-backend 2>&1 \| tail -n 60` | Doar ultimele 60 de linii (Git Bash / Linux; în CI). | CI |
| `docker compose -f docker-compose-healenium.yaml down` | Oprește și șterge containerele. Datele din baza de date rămân. | 1.4 |
| `docker compose -f docker-compose-healenium.yaml down -v` | Oprește containerele și șterge volumele: istoricul Healenium dispare, ai nevoie de un nou Golden Run. | 1.8, 4.2 |

> ⚠️ docker compose se scrie cu spațiu. Varianta veche docker-compose (cu cratimă) nu mai este instalată implicit în Docker Desktop (1.4).

## C.2 Baza de date Healenium (PostgreSQL)

| Comandă | Ce face | Unde |
|---|---|---|
| `docker exec postgres-db psql -U healenium_user -d healenium -c "select class_name, method_name, locator from healenium.selector;"` | Selectorii salvați la Golden Run, cu clasa și metoda din Page Object. | 2.5 |
| `docker exec postgres-db psql -U healenium_user -d healenium -c "\dt healenium.*"` | Lista tabelelor din schema healenium (selector, healing, healing_result, report...). | 2.5, CI |
| `docker exec postgres-db psql -U healenium_user -d healenium -c "select * from healenium.healing_result limit 5;"` | Vindecările: selectorul nou, scorul și dacă a fost confirmată. | 3.3, CI |
| `docker exec postgres-db psql -U healenium_user -d healenium -c "select count(*) from healenium.healing;"` | Câte vindecări au avut loc. | CI |
| `docker exec postgres-db psql -U healenium_user -d healenium -c "\d healenium.healing_result"` | Structura unei tabele (coloane și tipuri). | CI |

> docker exec postgres-db rulează comanda în containerul bazei de date, deci nu ai nevoie de PostgreSQL instalat. Alternativ: DBeaver sau IntelliJ Database cu localhost:5432, user healenium_user, parola healenium_pass, baza healenium (2.5).

## C.3 Maven: rularea testelor

| Comandă | Ce face | Unde |
|---|---|---|
| `mvn test -Dtest=HealeniumLoginTest` | Golden Run: salvează amprenta elementelor. Rulează-l primul. | 2.4 |
| `mvn test -Dtest=HealingDemoTest` | Butonul „Login” devine „Sign in”: testul se vindecă (scor 0,98). | 3.2 |
| `mvn test -Dtest=AppBrokenDemoTest` | Schimbare care strică aplicația: testul pică, așa cum trebuie. | 3.2 |
| `mvn test -Dtest=RegisterHealedTest` | Soluția temei Register: Golden Run + sabotaj, în aceeași clasă. | 4.4, 4.6 |
| `mvn test -Dtest=DisableHealingTest` | Test negativ protejat cu @DisableHealing. | 4.1 |
| `mvn test -Dtest=FalsePositiveDemoTest` | Fără @DisableHealing, cu score-cap 0,6: Healenium refuză corect vindecarea. | 4.1 |
| `mvn test -Dtest=FalsePositiveDemoTest -Dscore-cap=0.2` | Același test cu prag prea mic: false positive. Doar pentru demonstrație! | 4.1 |
| `mvn test -Dheal-enabled=false` | Rulează testele cu vindecarea oprită, fără să schimbi codul. | 2.3 |
| `mvn -B -q test-compile` | Doar compilează testele (-B = fără culori/interacțiune, -q = silențios). Prima verificare în CI. | CI |

> În Windows PowerShell, pune între ghilimele argumentele -D care conțin un punct: mvn test "-Dscore-cap=0.2" "-Dtest=FalsePositiveDemoTest". Altfel PowerShell poate tăia argumentul la punct și Maven primește altceva. În Git Bash și CMD nu e nevoie.

## C.4 Ollama (AI local)

| Comandă | Ce face | Unde |
|---|---|---|
| `ollama run llama3.2:3b` | Pornește un chat cu modelul. La prima rulare descarcă modelul (~2 GB). Ieși cu /bye. | 3.4 |
| `ollama pull llama3.2:3b` | Doar descarcă modelul, fără să pornească chat-ul. | 3.6, CI |
| `ollama ls` | Modelele descărcate pe calculator și dimensiunea lor. | CLI Ollama |
| `ollama ps` | Modelele încărcate acum în memorie. | CLI Ollama |
| `ollama stop llama3.2:3b` | Descarcă modelul din memorie (eliberează RAM). | CLI Ollama |
| `ollama rm llama3.2:3b` | Șterge modelul de pe disc. | CLI Ollama |
| `ollama serve` | Pornește serverul Ollama (port 11434). Aplicația desktop îl pornește singură; în CI îl pornim explicit. | 3.6, CI |
| `curl http://localhost:11434/api/version` | Verifică dacă serverul Ollama răspunde. | CI |
| `ollama run llama3.2:3b "$(cat prompts/ollama-4-3-password-negative-tests.txt)"` | Trimite promptul din fișier (Git Bash / Linux). Așa am rulat promptul din 4.3. | 4.3, CI |
| `ollama run llama3.2:3b (Get-Content prompts\ollama-4-3-password-negative-tests.txt -Raw)` | Aceeași comandă în PowerShell. | 4.3 |

## C.5 Verificări rapide: adrese și curl

| Comandă | Ce face | Unde |
|---|---|---|
| http://localhost:4444/ui | Selenium Grid UI: nodul Chrome și sesiunile active. | 1.7 |
| http://localhost:7900 | Browserul „live” (noVNC): vezi ce face testul. | 2.4, 2.6 |
| http://localhost:7878/healenium/report/ | Raportul Healenium. Pagina „Self-Healing Automation” = backend pregătit. | 1.7, 3.3 |
| `curl -s http://localhost:4444/status` | Starea Grid-ului în JSON; "ready": true = poți rula teste. | CI |
| `curl -s -o /dev/null -w "%{http_code}" http://localhost:7878/healenium/report/` | Doar codul HTTP al raportului (orice în afară de 000 = backend-ul răspunde). | CI |

> În Windows PowerShell scrie curl.exe: acolo curl simplu poate fi un alias pentru Invoke-WebRequest, cu alți parametri. În Git Bash și CMD merge direct curl.

## C.6 Setări de reținut

| Setare | Ce face | Unde |
|---|---|---|
| `score-cap = 0.6` | Scorul minim pentru o vindecare. Nu-l coborî ca să „treacă” testele. | 2.3, 4.1 |
| `recovery-tries = 1` | Câți candidați încearcă Healenium. | 2.3 |
| `heal-enabled = true` | Pornește/oprește vindecarea (și din linia de comandă). | 2.3 |
| `hlm.server.url = http://localhost:7878` | Adresa backend-ului Healenium. | 2.3 |
| `hlm.imitator.url = http://localhost:8000` | Adresa selector-imitator. | 2.3 |
| `SPRING_LIQUIBASE_PASSWORD` | Parola pentru migrarea schemei în hlm-backend 4.0.0. Aceeași cu POSTGRES_PASSWORD. | 1.4, 1.8 |
| `SE_NODE_MAX_SESSIONS=2` | Câte browsere simultane acceptă nodul Chrome. | 1.4, 1.7 |
| `SE_VNC_NO_PASSWORD=true` | Pagina noVNC (7900) se deschide fără parolă. | 2.6 |
| `net.ipv6.conf.all.disable_ipv6=1` | IPv6 dezactivat în containerul Chrome, ca precauție. | 1.4, 2.7 |
| `SELENIUM_GRID_URL` | Variabilă de mediu: altă adresă pentru Grid (implicit http://localhost:4444). | 1.8, 2.3 |

## C.7 Fragmente de cod de reținut

| Cod | Ce face | Unde |
|---|---|---|
| `options.setCapability("webSocketUrl", true);` | Activează WebDriver BiDi. Fără el, Selenide 7 + Healenium: „Unable to create a BiDi connection”. | 2.3, 2.7 |
| `SelfHealingDriver driver = SelfHealingDriver.create(delegate);` | Îmbracă driverul în Healenium. | 2.3 |
| `WebDriverRunner.setWebDriver(driver);` | Selenide folosește driverul vindecator. | 2.3 |
| `changeAttribute("input[value='Login']", "value", "Sign in");` | Sabotajul din demo: simulează o schimbare făcută de developeri. | 3.2 |
| `@DisableHealing` | Pe metoda din Page Object: nimic apelat din ea nu se vindecă. | 4.1 |

---

Material: **Curs 25 – Material auxiliar** (QA School / QualiAdept). Cod: https://github.com/gdatcu/sl3-s25-practice
