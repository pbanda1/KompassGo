# KompassGo

Desktop aplikacija za studente koja iz zadanih aktivnosti (fiksnih i fleksibilnih) generira tjedni raspored, uz uračunato vrijeme putovanja između lokacija. Projekt Tima 02 iz kolegija Programsko inženjerstvo.

## Tehnologije i verzije

| Tehnologija | Verzija | Namjena |
|---|---|---|
| Java (JDK) | 25 | Jezik i runtime |
| JavaFX | 25.0.5 | Korisničko sučelje (FXML ekrani) |
| Maven | 3.9+ (ili Maven Wrapper iz projekta) | Build i ovisnosti |
| H2 | 2.3.232 | Ugrađena baza u datotečnom načinu |
| jBCrypt | 0.4 | Hashiranje lozinki |
| JUnit | 5.12.1 | Testovi |

Verzije su definirane u `pom.xml`. Ako se ondje promijene, ažurirati i ovu tablicu.

## Potrebni alati

- **JDK 25** (`java -version` mora pokazati 25)
- **IntelliJ IDEA** (ima ugrađen Maven) ili zasebno instaliran **Maven**
- **Scene Builder** za uređivanje FXML ekrana
- **Git**

## Pokretanje

```bash
git clone <link-na-repozitorij>
cd KompassGo
mvn clean javafx:run
```

Ako Maven nije instaliran, koristi Maven Wrapper koji je već u projektu:

```bash
# Windows
mvnw.cmd clean javafx:run

# macOS / Linux
./mvnw clean javafx:run
```

Iz IntelliJ-a: **Maven → Plugins → javafx → javafx:run**.

Testovi se pokreću naredbom:

```bash
mvn verify
```

## Baza podataka

- H2 u datotečnom načinu, JDBC URL: `jdbc:h2:file:./data/raspored`
- Baza se kreira automatski pri prvom pokretanju u mapi `data/`
- Mapa `data/` nije u gitu, pa svaki član ima svoju lokalnu bazu
- Za čistu bazu dovoljno je obrisati mapu `data/` i ponovno pokrenuti aplikaciju

## Struktura projekta

```
src/main/java/hr/algebra/kompassgo/
├── model/       # klase koje odgovaraju tablicama (Korisnik, Lokacija, Aktivnost)
├── dao/         # JDBC upiti prema bazi
├── service/      # poslovna logika i validacija
├── controller/   # JavaFX kontroleri ekrana
└── util/        # pomoćne klase (spajanje na bazu, prebacivanje ekrana)
src/main/resources/hr/algebra/kompassgo/
├── view/        # FXML ekrani
└── sql/         # schema.sql i data.sql
```

Smjer ovisnosti: **kontroler → servis → dao → baza**. Kontroler ne piše SQL.

## Pravila rada

- Grana `main` je zaštićena: promjene ulaze samo kroz **pull request** uz barem **jedan review**.
- Za svaki Jira zadatak nova grana iz `main`:
  `feature/SCRUM-<broj>-kratki-opis`, npr. `feature/SCRUM-40-maven-projekt`
- Commit poruka počinje Jira ključem, npr. `SCRUM-40 dodane ovisnosti u pom.xml`, kako bi se commit vidio u Jiri.
- Prije pull requesta lokalno mora proći `mvn verify`.
- Nakon merga grana se briše, a zadatak se u Jiri pomiče u **Done**.

## Oblikovni obrasci

Svaki član tima u svom dijelu projekta koristi po jedan kreacijski, strukturni i ponašajni obrazac.

### Procjena vremena putovanja (SCRUM-79), Karla Atlija

`TravelService` za dvije lokacije i način prijevoza vraća udaljenost, procijenjeno vrijeme i vrijeme dolaska.
Koordinate adresa dohvaća s OpenStreetMap Nominatim servisa. Koristit će ga generator rasporeda (E3).

| Obrazac | Vrsta | Klasa | Problem koji rješava | Zašto baš taj obrazac |
|---|---|---|---|---|
| **Builder** | kreacijski | `model/value/TravelEstimate` (`TravelEstimate.Builder`) | Rezultat procjene ima šest podataka, a vrijeme polaska je neobavezno. Konstruktor sa šest parametara lako se pobrka. | Objekt se slaže imenovanim koracima, a `build()` provjerava da su obavezni podaci postavljeni. Gotov objekt je nepromjenjiv. |
| **Adapter** | strukturni | `adapter/NominatimGeoLocatorAdapter` | Nominatim odgovara svojim XML formatom, a naš kod očekuje `Coordinates` preko sučelja `GeoLocator`. | Prevodi tuđe sučelje u naše. Zamjena servisa (npr. Google Maps) znači novi adapter, a `TravelService` se ne mijenja. |
| **Proxy** | strukturni | `proxy/CachingGeoLocatorProxy` | Nominatim dopušta 1 zahtjev u sekundi, svaki traje, a bez interneta ništa ne radi. | Ima isto sučelje kao adapter i stoji ispred njega. Pamti pronađene adrese, pa se servis pita jednom po adresi, a već korištene lokacije rade i bez interneta. |
| **Strategy** | ponašajni | `_interface/TravelTimeStrategy`, `strategy/WalkingStrategy`, `BicycleStrategy`, `PublicTransportStrategy`, `CarStrategy` | Vrijeme putovanja računa se drukčije za svaki način prijevoza. | Svaki način je zasebna klasa s istim sučeljem. `TravelService` bira strategiju prema `TravelMode`, bez `switch`-a, a novi način prijevoza je nova klasa. |

Spajanje svih dijelova je na jednom mjestu, u `TravelService.createDefault()`. Testovi koriste lažne implementacije (lambde), pa rade bez interneta.

**Kako isprobati:** pokreni aplikaciju na ekranu Lokacije i klikni **Vrijeme putovanja** (privremeni dijalog, SCRUM-86):

    mvnw javafx:run "-Djavafx.args=--start=location-view"


### Korisnički račun (SCRUM-89), Pino Banda

`AccountFacade` registrira i prijavljuje korisnika, a `UserSession` pamti tko je prijavljen u cijeloj aplikaciji.
Lozinke se hashiraju s BCryptom u `UserService`, a podaci se spremaju preko `IUserRepository`. Ekran registracije (M1-01) koristi samo fasadu.

| Obrazac | Vrsta | Klasa | Problem koji rješava | Zašto baš taj obrazac |
|---|---|---|---|---|
| **Singleton** | kreacijski | `session/UserSession` | Svi ekrani moraju vidjeti istog prijavljenog korisnika. Kad bi svaki ekran čuvao svoju kopiju, nakon odjave bi neki i dalje prikazivao starog korisnika. | Postoji točno jedna sesija s jednom pristupnom točkom `getInstance()`. Holder idiom je lijen i thread-safe bez `synchronized`. |
| **Facade** | strukturni | `facade/AccountFacade` (`RegistrationResult`) | Registracija treba tri dijela ispravnim redom: `RegistrationValidator`, `UserService` (duplikat e-maila, hash, spremanje) i `UserSession`. Isto bi se ponavljalo na ekranima prijave i profila. | Ekran zove jednu metodu (`register`, `login`, `logout`) i ne zna redoslijed ni iznimke iza nje. Dijelovi iza fasade i dalje se mogu koristiti zasebno. |
| **Observer** | ponašajni | `_interface/SessionListener`, `session/UserSession`, `session/SessionLogListener` | Na prijavu i odjavu treba reagirati više dijelova aplikacije (log, a kasnije glavni ekran i učitavanje lokacija). Kad bi ih `UserSession` zvao izravno, ovisio bi o svima njima. | `UserSession` samo obavijesti prijavljene slušatelje. Nova reakcija na prijavu je nova klasa koja implementira `SessionListener`, a sesija se ne mijenja. |

Spajanje je na jednom mjestu, u `AccountFacade.createDefault()`, a `SessionLogListener` se prijavljuje u `App.init()`. Testovi (`UserSessionTest`, `AccountFacadeTest`) koriste repozitorij u memoriji, pa rade bez baze.

**Kako isprobati:** pokreni aplikaciju, registriraj novog korisnika i u konzoli provjeri red `User logged in: ...` (zapisao ga je observer):

    mvnw javafx:run

## Tim

KompassGo Team: Pino Banda, Karla Atlija, Iva Miloš, Andrej Vladimir Bučko
Sveučilište Algebra Bernays
