# HikingMobileApp

### TEMA ALEASĂ (1 - alegerea temei)
Aplicație mobilă de ghidaj și planificare pentru trasee montane.

### SCENARIU DE UTILIZARE
- Un pasionat de drumeții montane, vrea să meargă sâmbătă pe munte, lângă Baia Mare.
- Deschide aplicația, selectează Munții Igniș și alege traseul spre vârf, unde vede lungimea și marcajul traseului și prognoza meteo pentru sâmbătă.
- Sâmbătă, pe traseu, accesează detaliile salvate offline și își verifică poziția GPS la bifurcații, pentru a nu se îndepărta de traseu.
- Seara marchează tura ca parcursă și adaugă o notiță în istoric, pentru drumețiile viitoare.

### OBIECTIVE

- Afișarea traseelor montane dintr-o zonă selectată într-o listă cu numele, lungimea și marcajul fiecărui traseu.
- Afișarea detaliilor unui traseu la selectarea lui din listă.
- Salvarea locală a traseelor favorite și a turelor parcurse, păstrate după repornirea aplicației.
- Preluarea traseelor din OpenStreetMap (Overpass API) și a prognozei meteo pentru zona traseului din Open-Meteo.
- Afișarea traseului pe hartă și a poziției curente a utilizatorului, folosind GPS-ul.

## DEADLINES KB
### 2 - liste - DONE
### 3 - stocare dispozitiv - DONE
### 4 - accesare REST API - in progress
<br>

## Funcționalități implementate
- Listă cu trasee montane (nume, lungime, marcaj).
- Ecran de detaliu la selectarea unui traseu, cu buton de întoarcere.
- Trasee favorite salvate local cu Room, păstrate după repornirea aplicației.
- Vremea curentă la punctul de start al traseului (temperatură, vânt, descriere), cu mesaj de încărcare și de eroare când nu e internet.

## API folosit
- Open-Meteo (https://open-meteo.com/): vremea curentă după coordonatele traseului. Nu cere cheie API.
- Cererile se fac cu Retrofit, iar răspunsul JSON e citit cu kotlinx-serialization.
## Stadiu actual proiect
| Listă trasee | Ecran detalii traseu | Ecran favorite gol |
|---|---|---|
| <img width="270" height="570" alt="Screenshot_20261124_201750_com example hikingmobileapp" src="https://github.com/user-attachments/assets/271e4120-67b0-4085-b997-9bacef4b001c" />| <img width="270" height="570" alt="Screenshot_20261124_201757_com example hikingmobileapp" src="https://github.com/user-attachments/assets/8aab12a9-0d8f-4112-88f5-2b749ccebe82" />| <img width="270" height="570" alt="Screenshot_20261124_201805_com example hikingmobileapp" src="https://github.com/user-attachments/assets/9b6547dd-6812-447e-bd9e-ac0ad685778c" />|

| Traseu adăugat la favorite | Trasee favorite |
|---|---|
| <img width="270" height="570" alt="Screenshot_20261124_201812_com example hikingmobileapp" src="https://github.com/user-attachments/assets/f5797c44-f62c-4371-a4fa-9cf9e2e3b61b" /> | <img width="270" height="570" alt="Screenshot_20261124_202019_com example hikingmobileapp" src="https://github.com/user-attachments/assets/daa9cf79-d55d-4385-b1a2-8b97578d5841" />
