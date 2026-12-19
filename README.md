# HikingMobileApp

### TEMA ALEASĂ (1 - alegerea temei)
Aplicație mobilă de ghidaj și planificare pentru trasee montane.

### SCENARIU DE UTILIZARE
- Un pasionat de drumeții montane, vrea să meargă sâmbătă pe munte, lângă Baia Mare.
- Deschide aplicația, selectează orasul sau apasa "In jurul meu" și alege traseul spre vârf, unde vede lungimea traseului, marcajul acestuia, detalii si vremea curenta.
- Poate salva traseul la favorite.
- Pe harta, isi observa pozitia curenta față de traseu.

### OBIECTIVE

- Afișarea traseelor montane dintr-o zonă selectată într-o listă cu numele și marcajul fiecărui traseu.
- Afișarea detaliilor unui traseu la selectarea lui din listă.
- Preluarea traseelor din OpenStreetMap (Waymarked Trails) și a vremii curente pentru zona traseului din Open-Meteo.
- Afișarea traseului pe hartă și a poziției curente a utilizatorului, folosind GPS-ul.
- Salvarea locală a traseelor favorite, păstrate după repornirea aplicației

## DEADLINES KB
### 2 - liste - DONE
### 3 - stocare dispozitiv - DONE
### 4 - accesare REST API - DONE
Munca s-a organizat cu issue-uri în GitHub Projects, câte un branch și un PR pentru fiecare issue.
<br>

## Funcționalități implementate
- alegerea orașului dintr-o listă și traseele marcate din aproximativ 25 km în jur;
- căutare după nume în listă;
- „În jurul meu”: traseele din jurul poziției telefonului, cu permisiunea cerută la rulare; dacă se refuză, aplicația merge mai departe cu orașele;
- detaliul traseului: nume, start - final, lungime, marcaj, descriere;
- harta traseului: linia traseului, startul și poziția utilizatorului;
- harta pe tot ecranul, cu zoom și mutare, deschisă prin apăsare pe harta din detaliu;
- vremea curentă la startul traseului: temperatură, vânt, descriere;
- favorite salvate cu Room, care rămân după repornire;
- mesaje „Se încarcă…” și eroare cu „Reîncearcă” când nu e internet

## API folosite
- Waymarked Trails (https://hiking.waymarkedtrails.org/), cu date din OpenStreetMap:
  - lista traseelor dintr-o zonă: api/v1/list/by_area;
  - detaliile unui traseu: api/v1/details/relation/{id}, adică lungimea, marcajul, descrierea și punctele traseului.
- Open-Meteo (https://api.open-meteo.com/v1/forecast): temperatura, codul meteo și vântul la coordonatele startului.
- Hărțile OpenStreetMap (tile.openstreetmap.org), prin biblioteca osmdroid.

Cererile se fac cu Retrofit, iar JSON-ul se citește cu kotlinx-serialization.

## Tehnologii

Kotlin, Jetpack Compose, Navigation Compose (rute type-safe), Room, ViewModel + StateFlow (MVVM), Retrofit + kotlinx-serialization, osmdroid, LocationManager (GPS).

## Instrucțiuni de rulare

1. `git clone` cu adresa repo-ului.
2. Îl deschizi în Android Studio și aștepți `Gradle Sync`.
3. Run pe emulator sau telefon cu Android 7.0+ (minSdk 24).
4. E nevoie de internet, pentru trasee, vreme și hărți.
5. Pentru „În jurul meu”: accepți permisiunea de locație și ții locația pornită. Pe emulator, locația se setează din Extended Controls (cele trei puncte) → Location.
6. Dacă emulatorul nu are internet: Device Manager → ⋮ → Cold Boot Now.

## Capturi de ecran
| Lista de trasee                                                         | În jurul meu | Detaliul traseului |
|-------------------------------------------------------------------------|---|---|
| <img src="capturi_ecran/lista.jpg" width="270" alt="Lista de trasee" /> | <img src="capturi_ecran/in-jurul-meu.jpg" width="270" alt="In jurul meu" /> | <img src="capturi_ecran/detaliu.jpg" width="270" alt="Detaliul traseului" /> |

| Harta pe tot ecranul | Favorite | Favorite goale                                                                |
|---|---|-------------------------------------------------------------------------------|
| <img src="capturi_ecran/harta.jpg" width="270" alt="Harta pe tot ecranul" /> | <img src="capturi_ecran/favorite.jpg" width="270" alt="Favorite" /> | <img src="capturi_ecran/favorite_gol.jpg" width="270" alt="Favorite goale" /> |
