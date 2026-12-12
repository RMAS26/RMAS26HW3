# Zadaća 3 – Pronađi i popravi

ViewModel, mreža, Room, DataStore i Firebase u aplikaciji koja „skoro radi"

|                     |                                                                                |
|---------------------|--------------------------------------------------------------------------------|
| **Predmet:**        | Razvoj mobilnih aplikacija i servisa (RMAS), 2026/27                           |
| **Objava:**         | subota, 12.12.2026. u 23:00                                                    |
| **Rok za predaju:** | subota, 19.12.2026. u 23:59 (zadnji commit na `main` granu)                    |
| **Odbrana:**        | uživo, u posebnom terminu van laba (termin se objavljuje na Google Classroomu) |

## 0. O čemu je ova zadaća

U Zadaći 1 i 2 pisali ste kod od nule. U stvarnom poslu je češće obrnuto: dobijete tuđu aplikaciju koja **skoro** radi, korisnici se žale da aplikacija „ponekad čudno radi", a vi morate naći kada, gdje i zašto.

Dobijate **gotovu aplikaciju koja se kompajlira i pokreće**. U njoj je ukupno **8 grešaka**. Za svaku grešku trebate naći **simptom** (šta korisnik vidi), **uzrok** (koja linija koda i zašto) i **ispravku**, i sve to objasniti vlastitim riječima. Ne gradite novu aplikaciju i ne prepisujete postojeću: čitate kod, testirate i radite **najmanju ispravku** koja rješava problem.

Svaki student radi **jednu od dvije verzije**, A ili B. **Verziju vam dodjeljujemo mi**, a spisak je na Google Classroomu. Obje imaju istu strukturu, iste vrste grešaka i isti broj bodova.

VERZIJA A

### Kud ćemo vikendom? – planer izleta

Spremite svoja omiljena mjesta za izlet (Jahorina, Neum, Prokoško jezero…), a aplikacija za svako pokaže prognozu za 7 dana, ocijeni svaki dan i predloži najbolji dan za izlet.

Više mrežnih poziva (pretraga mjesta + prognoza), keš prognoze za rad bez interneta.

VERZIJA B

### Putni novčanik

Na putovanju (Erasmus, ekskurzija, ljeto u Evropi) bilježite troškove u valuti u kojoj ste platili, a aplikacija sve preračunava u KM po kursu ECB-a i pokaže koliko ste potrošili, ukupno i po kategoriji.

Više korisnikovog unosa (troškovi u Firestoreu), keš kursne liste.

| Verzija | Tema                               | Bodovi           |
|---------|------------------------------------|------------------|
| **A**   | Kud ćemo vikendom? – planer izleta | 4 + 6 na odbrani |
| **B**   | Putni novčanik                     | 4 + 6 na odbrani |

Dodijeljenu verziju upišite u `README.md` (polje `Verzija zadaće / Version:`) i to uradite kao **prvi commit**. Zadaća urađena u verziji koja vam nije dodijeljena se ne boduje.

Kako se aplikacija **treba** ponašati opisano je u pravilima i referentnim primjerima vaše verzije (poglavlje 6 ili 7). To je vaš jedini orijentir kad niste sigurni je li nešto greška. Ispravna aplikacija se ne objavljuje.

## 1. Pravila o AI-ju

- **AI smijete koristiti** za izradu zadaće.
- **Odbrana je bez AI-ja.** Za svaku grešku morate objasniti: kako ste je reproducirali, koja linija je bila pogrešna, **zašto** je to dovelo do simptoma, i zašto vaša ispravka radi. Ako ne znate objasniti grešku i ispravku, ta greška se ne priznaje, čak i ako je ispravljena.
- Na odbrani biramo **2 od vaših 8 grešaka** koje objašnjavate, i ne znate unaprijed koje. Zato morate razumjeti svih 8.
- Na odbrani ubacujemo i **novu grešku** u vašu aplikaciju, a vi je nalazite i ispravljate uživo, sami. Ovaj dio nosi najviše bodova (poglavlje 9).

**Savjet:** AI je dobar u tome da „popravi" kod tako što ga prepiše. To nije cilj. Ako AI predloži da promijenite 40 linija, gotovo sigurno ste izgubili pravu grešku iz vida, a na odbrani je nećete znati objasniti. Dobra ispravka je obično 1–5 linija. Najkorisnije je pitati AI *„šta radi ova funkcija i u kojoj situaciji bi mogla dati pogrešan rezultat?“*, a ne *„popravi mi aplikaciju"*.

## 2. Gradivo

Zadaća koristi samo ono što je rađeno na predavanjima. Prije nego krenete, ponovite:

| Predavanje | Tema                                              |
|------------|---------------------------------------------------|
| P6         | ViewModel, lifecycle, `viewModelScope`            |
| P7         | Mreža, korutine, stanja Loading / Success / Error |
| P8         | Room (Entity, DAO, Flow, migracije), DataStore    |
| P9         | Repository, Firebase Auth i Firestore             |

## 3. Kako je aplikacija složena

Obje verzije imaju istu strukturu, kao na predavanjima:

```
Compose ekran  (prikaz + događaji)
      ↓ ↑
ViewModel      (stanje ekrana)
      ↓ ↑
Repository     (mreža ili keš?)
   ↓       ↓            ↓            ↓
API        Room         DataStore    Firestore
(Retrofit) (lokalni keš) (postavke)  (podaci korisnika)

Firebase Auth: prijava emailom i lozinkom
```

Room, DataStore i Firestore koristi repository. Firebase Auth određuje čiji su podaci.

Pravilo za podatke, u obje verzije:

| Gdje          | Šta tu živi                                             | Zašto baš tu                                                         |
|---------------|---------------------------------------------------------|----------------------------------------------------------------------|
| **Firestore** | ono što korisnik sam napravi (mjesta, troškovi)         | pripada korisniku, vidi se i na drugom telefonu nakon prijave        |
| **Room**      | zadnji podaci s API-ja (prognoza, kursna lista)         | da aplikacija radi i bez interneta, uz oznaku koliko su podaci stari |
| **DataStore** | postavke (jedinice, sortiranje, valuta prikaza)         | postavka ovog telefona, ostaje i nakon restarta aplikacije           |
| **ViewModel** | stanje ekrana (unos u polju, Loading / Success / Error) | preživi rotaciju, nestaje kad korisnik napusti ekran                 |

Rezultati računanja (ocjena dana, iznos u KM, zbirovi) se **ne čuvaju** nigdje. Računaju se iz podataka svaki put, kao u Zadaći 2.

## 4. Početak rada

1.  **Klonirajte repozitorij** s Classmojija. U njemu su dva projekta: `VerzijaA_KudCemoVikendom` i `VerzijaB_PutniNovcanik`. U Android Studiju otvorite **samo folder svoje verzije** (**File → Open**). Projekat je već napravljen, ne pravite novi. `README.md` je u korijenu repozitorija.
2.  **Napravite svoj Firebase projekat.** Fajl `app/google-services.json` u repozitoriju je privremen: s njim se projekat kompajlira, ali prijava ne radi.
    1.  Na <https://console.firebase.google.com> napravite novi projekat (Google Analytics ne treba).
    2.  **Build → Authentication → Get started → Sign-in method → Email/Password** → uključiti → **Save**.
    3.  **Build → Firestore Database → Create database** (Standard, lokacija `eur3`, production mode). U kartici **Rules** zalijepite pravila ispod i kliknite **Publish**.
    4.  **Project Overview → Add app → Android**. Package name mora biti tačno `ba.rmas.izlet` (verzija A) ili `ba.rmas.novcanik` (verzija B). Ostala polja ostavite prazna.
    5.  Preuzmite `google-services.json` i njime zamijenite fajl u folderu `app/` svoje verzije. Korake za dodavanje SDK-a preskočite, sve je već u projektu.

    ```
    rules_version = '2';
    service cloud.firestore {
      match /databases/{database}/documents {
        match /users/{userId}/{document=**} {
          allow read, write: if request.auth != null;
        }
      }
    }
    ```

    Ova pravila su namjerno jednostavna i **nisu dio zadaće**. Ne mijenjajte ih.
3.  **Ne nadograđujte verzije** (Gradle, biblioteke) i **ne dodajte nove biblioteke**. Sve što treba je već tu. Žuta upozorenja „A newer version of … is available" ignorišite.
4.  Pokrenite aplikaciju i napravite testni nalog. Email može biti izmišljen, a ne koristite lozinku koju koristite negdje drugdje.
5.  Pokrenite sve unit testove: desni klik na `app/src/test` → **Run 'Tests in…'**. Test koji pada je trag, ne smetnja.

### 4.1 Alati koji pomažu

- **Logcat** (filter na ime paketa aplikacije): ako se aplikacija sruši, ovdje je izuzetak i **tačna linija** u vašem kodu. Uvijek prvo pogledajte Logcat.
- **App Inspection → Database Inspector**: vidite šta je stvarno u Room bazi, uživo, dok koristite aplikaciju. 
- **Breakpoint + Debug**: zaustavite izvršavanje u repositoryju i pogledajte šta je stiglo s API-ja.

## 5. Kako tražiti greške

O greškama znate ovo:

- Ima ih tačno **8**, i raspoređene su kroz **sve slojeve** aplikacije (ekran, ViewModel, repository, mreža, Room, DataStore, Firebase, logika).
- **Nijedna nije greška kompajliranja.** Sve se pokažu tek kad se aplikacija koristi.
- Neke se vide odmah, a neke tek u određenim situacijama. **Koje su to situacije, otkrijte sami**: razmislite šta sve mobilna aplikacija u stvarnom korištenju mora izdržati (predavanja P6–P9).
- Greške su **nezavisne**: ispravka jedne ne otkriva i ne kvari drugu. Svaku možete naći i ispraviti posebno.
- U kodu nema komentara koji otkrivaju greške. Komentari koji postoje su tačni.

### 5.1 Plan testiranja

Plan testiranja pravite **sami**. Kao prvi dio predaje, u `README.md` napišite listu situacija u kojima ste testirali aplikaciju i zašto baš te. Za svaku situaciju zapišite šta ste očekivali po pravilima iz uputa, a šta se desilo.

Testirajte **svaki ekran**, a ne samo ono što vam „sumnjivo" izgleda. Pokrenite i sve unit testove u `src/test`.

**Testove ne mijenjate.** Ako unit test pada, greška je u kodu aplikacije, a ne u testu. Testovi su napisani prema pravilima iz ovih uputa. Ispravka koja „popravi" test tako što promijeni očekivanu vrijednost se ne priznaje.

### 5.2 Od simptoma do uzroka

Kad nađete simptom, pratite podatak kroz slojeve, **odozgo prema dolje**: šta ekran prikazuje → odakle mu to (koje stanje u ViewModelu) → ko puni to stanje (repository) → odakle repository uzima podatke (API, Room, Firestore, DataStore). Na svakom koraku se zapitajte: *gdje ovaj podatak živi, ko ga mijenja, i koliko dugo traje?* To su ista pitanja kao u Zadaći 2, samo na više slojeva.

## 6. Verzija A – Kud ćemo vikendom? (planer izleta)

Korisnik spremi svoja mjesta za izlet, a aplikacija za svako mjesto pokaže prognozu za narednih 7 dana, svaki dan ocijeni kao Odličan, Dobar ili Loš za izlet i predloži najbolji dan. Prognoza se kešira, pa se zadnja prognoza vidi i na planini bez signala.

### 6.1 Ekrani

1.  **Prijava:** email i lozinka (Firebase Auth), dugmad „Prijava" i „Novi nalog".
2.  **Moja mjesta:** lista spremljenih mjesta. Za svako: ime, regija, današnja maksimalna temperatura, ikona vremena, ocjena današnjeg dana i preporuka („Najbolji dan: subota"). Dugme za dodavanje mjesta, dugme za brisanje kod svakog mjesta, ikona za postavke.
3.  **Dodaj mjesto:** TextField za pretragu. Rezultati dolaze s Open-Meteo Geocoding API-ja i prikazuju se kao „Neum, Federacija Bosne i Hercegovine, Bosna i Hercegovina". Klik na rezultat dodaje mjesto u moja mjesta i vraća na listu.
4.  **Detalji mjesta:** prognoza za 7 dana. Za svaki dan: datum i dan u sedmici, ikona, min/max temperatura, padavine (mm), najjači vjetar (km/h) i ocjena dana. Ispod: „Osvježeno: 09.12. u 14:32" i dugme „Osvježi".
5.  **Postavke:** jedinica temperature (°C / °F), sortiranje liste (po imenu / po današnjoj temperaturi), odjava.

### 6.2 Gdje su podaci

| Podatak                                                    | Gdje se čuva                                                           | Zašto                                                              |
|------------------------------------------------------------|------------------------------------------------------------------------|--------------------------------------------------------------------|
| Moja mjesta (id, ime, regija, država, latitude, longitude) | Firestore, `users/{uid}/places/{id}`, gdje je `id` iz Geocoding API-ja | pripadaju korisniku i vide se i na drugom telefonu                 |
| Prognoza po mjestu i danu + vrijeme osvježavanja           | Room                                                                   | da se vidi i bez interneta, uz oznaku vremena zadnjeg osvježavanja |
| Jedinica temperature, sortiranje                           | DataStore                                                              | postavka ovog telefona                                             |

### 6.3 API (bez ključa)

**Pretraga mjesta** (Open-Meteo Geocoding):

    https://geocoding-api.open-meteo.com/v1/search?name=Neum&count=10&language=hr

Iz odgovora se koriste polja `results[].id`, `name`, `admin1` (regija), `country`, `latitude`, `longitude`. Ako ništa nije nađeno, polja `results` **nema** u odgovoru.

**Prognoza** (koordinate iz pretrage se upisuju u drugi poziv):

    https://api.open-meteo.com/v1/forecast?latitude=42.92&longitude=17.61&daily=weather_code,temperature_2m_max,temperature_2m_min,precipitation_sum,wind_speed_10m_max&timezone=auto&forecast_days=7

Odgovor ima objekat `daily` sa **paralelnim listama**: `time[i]` je datum, a `temperature_2m_max[i]`, `precipitation_sum[i]`… su vrijednosti za taj isti dan. Temperature su u °C, vjetar u km/h, padavine u mm. API uvijek vraća °C; °F se računa u aplikaciji.

Ikona vremena prema `weather_code`:

|          |       |                    |        |       |        |           |                   |            |
|----------|-------|--------------------|--------|-------|--------|-----------|-------------------|------------|
| Kod      | 0     | 1–3                | 45, 48 | 51–67 | 71–77  | 80–82     | 85–86             | 95–99      |
| Značenje | vedro | djelimično oblačno | magla  | kiša  | snijeg | pljuskovi | snježni pljuskovi | grmljavina |

### 6.4 Pravila

#### Ocjena dana za izlet

Pravila se provjeravaju **ovim redom**:

1.  Loš ako važi **bilo šta** od: padavine ≥ 5,0 mm; vjetar ≥ 50 km/h; `weather_code` ≥ 95 (grmljavina).
2.  Odličan ako važi **sve**: padavine \< 1,0 mm; vjetar \< 30 km/h; maksimalna temperatura od 15 do 28 °C (uključivo).
3.  Inače Dobar.

Ocjena se uvijek računa iz vrijednosti u °C, bez obzira na izabranu jedinicu prikaza.

#### Preporuka

Najbolji dan od 7 dana prognoze je dan s najboljom ocjenom (Odličan \> Dobar \> Loš). Ako ih je više s istom ocjenom, bira se **najraniji**. Ako su svi dani Loš, prikazuje se „Ove sedmice nema dobrog dana za izlet". Danas se računa kao dan prognoze.

#### Temperatura

- Prikazuje se kao cijeli broj, zaokružen na najbliži cijeli broj, **pola ide naviše** (21,5 → 22; −2,5 → −2).
- °F = °C × 9/5 + 32, računa se iz **nezaokružene** vrijednosti u °C, pa se tek onda zaokružuje.

#### Sortiranje liste „Moja mjesta"

- **Po imenu:** abecedno, velika i mala slova nisu bitna.
- **Po današnjoj temperaturi:** najtoplije prvo, po nezaokruženoj vrijednosti. Isti iznos → po imenu. Mjesto za koje još nema prognoze ide na kraj.

#### Mreža i keš

- Pri otvaranju liste i detalja, i na dugme „Osvježi", aplikacija pokušava dohvatiti svježu prognozu. Ako uspije, upisuje je u Room i prikazuje **iz Rooma**.
- Ako mreža ne uspije, prikazuje se zadnja prognoza iz Rooma i traka „Nema interneta – prognoza od 09.12. u 14:32".
- Ako ni u Roomu nema ništa za to mjesto: poruka „Prognoza nije dostupna bez interneta" i dugme „Pokušaj ponovo". Indikator učitavanja nikad ne ostaje zauvijek.
- Ponovno osvježavanje ne pravi duple redove u kešu: novi podaci za isto mjesto i dan zamjenjuju stare.
- Dodavanje mjesta koje je već u listi ne pravi duplikat.

### 6.5 Referentni primjeri (verzija A)

Ove vrijednosti su i u unit testovima.

#### Ocjena dana

| \#  | Padavine (mm) | Vjetar (km/h) | Max °C | weather_code | Ocjena  | Zašto                                  |
|-----|---------------|---------------|--------|--------------|---------|----------------------------------------|
| A1  | 0,0           | 12            | 22,0   | 1            | Odličan | sve u granicama                        |
| A2  | 0,8           | 25            | 15,0   | 2            | Odličan | 15 °C je uključeno                     |
| A3  | 1,0           | 10            | 20,0   | 61           | Dobar   | padavine nisu \< 1,0                   |
| A4  | 0,0           | 30            | 24,0   | 0            | Dobar   | vjetar nije \< 30                      |
| A5  | 0,0           | 8             | 29,0   | 0            | Dobar   | pretoplo                               |
| A6  | 4,9           | 49            | 10,0   | 80           | Dobar   | ispod svih granica za Loš              |
| A7  | 5,0           | 5             | 20,0   | 63           | Loš     | padavine ≥ 5,0                         |
| A8  | 0,2           | 50            | 18,0   | 3            | Loš     | vjetar ≥ 50                            |
| A9  | 0,0           | 10            | 24,0   | 95           | Loš     | grmljavina, iako je sve ostalo odlično |

#### Preporuka

| \#  | Ocjene od danas (7 dana)                      | Preporuka                               |
|-----|-----------------------------------------------|-----------------------------------------|
| A10 | Loš, Dobar, Odličan, Dobar, Odličan, Loš, Loš | 3\. dan (prvi Odličan)                  |
| A11 | Dobar, Loš, Dobar, Loš, Loš, Loš, Loš         | danas (prvi Dobar)                      |
| A12 | sve Loš                                       | „Ove sedmice nema dobrog dana za izlet" |

#### Temperatura

|              |      |      |      |      |     |      |
|--------------|------|------|------|------|-----|------|
| °C iz API-ja | 21,5 | 21,4 | −3,7 | −2,5 | 0,0 | 28,0 |
| Prikaz °C    | 22   | 21   | −4   | −2   | 0   | 28   |
| Prikaz °F    | 71   | 71   | 25   | 28   | 32  | 82   |

#### Sortiranje

Današnje max temperature: Jahorina −2,5 · Neum 14,6 · Vlašić 3,0 · Bjelašnica −4,1 · Mostar 12,0 · Prokoško jezero (nema prognoze).

| Sortiranje     | Redoslijed                                                                              |
|----------------|-----------------------------------------------------------------------------------------|
| po imenu       | Bjelašnica, Jahorina, Mostar, Neum, Prokoško jezero, Vlašić                             |
| po temperaturi | Neum (15), Mostar (12), Vlašić (3), Jahorina (−2), Bjelašnica (−4), Prokoško jezero (–) |

## 7. Verzija B – Putni novčanik

Na putovanju plaćate u eurima, forintama, frankama, funtama… Na kraju niko ne zna koliko je stvarno potrošeno. Korisnik bilježi svaki trošak **u valuti u kojoj je platio**, a aplikacija sve preračunava u KM (ili EUR) po zadnjem kursu Evropske centralne banke i pokaže zbir, ukupno i po kategoriji.

### 7.1 Ekrani

1.  **Prijava:** email i lozinka (Firebase Auth), dugmad „Prijava" i „Novi nalog".
2.  **Troškovi:** lista troškova. Za svaki: opis, datum, kategorija, iznos u originalnoj valuti („38500,00 HUF") i preračunati iznos („183,66 KM"). Iznad liste: **ukupno** u valuti prikaza i zbir **po kategoriji**. Dugme „Dodaj trošak", klik na trošak otvara uređivanje.
3.  **Trošak (dodaj / uredi):** opis (TextField), iznos (TextField), valuta (izbor), kategorija (izbor), datum. Dugmad „Spremi" i „Obriši" (obriši samo kod uređivanja). Uživo prikazuje i preračunati iznos („≈ 183,66 KM").
4.  **Kursna lista:** kursevi za podržane valute prema EUR, datum kursa („Kurs ECB na dan 08.12.2026"), dugme „Osvježi".
5.  **Postavke:** valuta prikaza (KM / EUR), sortiranje liste (najnoviji prvo / najveći iznos prvo), odjava.

### 7.2 Gdje su podaci

| Podatak                                                                              | Gdje se čuva                           | Zašto                                                                            |
|--------------------------------------------------------------------------------------|----------------------------------------|----------------------------------------------------------------------------------|
| Troškovi (opis, iznos u feninzima/centima, valuta, kategorija, datum, vrijeme unosa) | Firestore, `users/{uid}/expenses/{id}` | pripadaju korisniku; na putu se unose s telefona, a kod kuće pregledaju s drugog |
| Kursna lista + datum kursa + vrijeme osvježavanja                                    | Room                                   | da preračunavanje radi i bez interneta (roaming!)                                |
| Valuta prikaza, sortiranje                                                           | DataStore                              | postavka ovog telefona                                                           |

U Firestore se sprema trošak **u originalnoj valuti**, nikad preračunat. Iznos u KM se računa pri prikazu, iz troška i kursne liste.

### 7.3 API (bez ključa)

**Kursna lista** (Frankfurter, podaci Evropske centralne banke):

    https://api.frankfurter.dev/v1/latest?from=EUR

    { "amount": 1.0, "base": "EUR", "date": "2026-12-08",
      "rates": { "CHF": 0.94, "GBP": 0.835, "HUF": 410.0, "USD": 1.05, ... } }

`rates["HUF"] = 410.0` znači: **1 EUR = 410 HUF**. Kurs ECB-a se objavljuje radnim danima, pa je `date` često jučerašnji ili petak.

**KM nije na listi ECB-a.** KM je vezana za euro fiksnim kursom, pa aplikacija sama dodaje: **1 EUR = 1,95583 KM**. Podržane valute: KM, EUR, USD, CHF, GBP, HUF, CZK, TRY.

### 7.4 Pravila

#### Iznos troška

Iznos u polju je ispravan ako (isto kao cijena u Zadaći 2):

- ima samo cifre i najviše jedan decimalni separator (prihvata se **i zarez i tačka**);
- ima najviše dvije decimale;
- veći je od 0 i najviše 100000,00.

Neispravan iznos prikazuje grešku ispod polja, a „Spremi" je onemogućeno. Onemogućeno je i dok je opis prazan (razmaci se ne računaju).

#### Preračunavanje

- Iznosi se čuvaju kao `Int` u najmanjoj jedinici (centi, feninzi, filiri…): 38500,00 HUF = `3850000`. Kurs je `Double`, ali **rezultat se odmah zaokružuje** na najbliži fening, **pola naviše**, i dalje se računa u `Int`.
- U KM: `km = iznos ÷ kurs × 1,95583`, zaokruženo na fening. Za EUR je kurs 1.
- U EUR: `eur = iznos ÷ kurs`, zaokruženo na cent. KM u EUR: `iznos ÷ 1,95583`.
- Trošak već u valuti prikaza se ne preračunava (60,00 KM je 60,00 KM, a ne 59,99).
- **Ukupno** je zbir već zaokruženih iznosa troškova, a ne preračunati zbir. Isto važi za zbir po kategoriji.
- Ako kursne liste nema (prvo pokretanje bez interneta), troškovi u stranoj valuti pokazuju „–", a umjesto ukupnog iznosa piše „Za preračunavanje treba kursna lista".

#### Kategorije, prikaz i sortiranje

- Kategorije: **Hrana, Prevoz, Smještaj, Ulaznice, Ostalo**. Zbir po kategoriji se prikazuje samo za kategorije koje imaju troškove.
- Iznosi: dvije decimale, decimalni zarez, bez razdvajanja hiljada: „38500,00 HUF", „183,66 KM".
- **Najnoviji prvo:** po datumu troška, noviji prvi; isti datum → kasnije unesen prvi.
- **Najveći iznos prvo:** po preračunatom iznosu u valuti prikaza, veći prvi.

#### Mreža, keš i nalozi

- Pri pokretanju i na „Osvježi" aplikacija dohvata kursnu listu i upisuje je u Room. Preračunavanje uvijek koristi kurs iz Rooma.
- Bez interneta se koristi zadnja kursna lista, uz traku „Nema interneta – kurs od 08.12.2026". Indikator učitavanja nikad ne ostaje zauvijek.
- Novi, izmijenjeni ili obrisani trošak se **odmah** vidi u listi i u zbirovima, bez ručnog osvježavanja.
- Nakon odjave i prijave drugim nalogom vide se samo troškovi tog naloga.

### 7.5 Referentni primjeri (verzija B)

Kursevi u primjerima su **izmišljeni i fiksni**, da bi testovi uvijek davali isti rezultat: 1 EUR = 1,05 USD = 0,94 CHF = 0,835 GBP = 410 HUF = 36,50 TRY = 1,95583 KM.

#### Pojedinačni troškovi

| \#  | Opis               | Datum  | Kategorija | Iznos        | u KM   | u EUR |
|-----|--------------------|--------|------------|--------------|--------|-------|
| B1  | Gorivo, Sarajevo   | 01.07. | Prevoz     | 60,00 KM     | 60,00  | 30,68 |
| B2  | Kafa i kolač, Beč  | 02.07. | Hrana      | 4,20 EUR     | 8,21   | 4,20  |
| B3  | Hostel, Budimpešta | 03.07. | Smještaj   | 38500,00 HUF | 183,66 | 93,90 |
| B4  | Voz Zürich–Luzern  | 06.07. | Prevoz     | 23,40 CHF    | 48,69  | 24,89 |
| B5  | Muzej, London      | 09.07. | Ulaznice   | 15,00 GBP    | 35,13  | 17,96 |
| B6  | Döner, Beč         | 12.07. | Hrana      | 7,00 EUR     | 13,69  | 7,00  |

#### Zbirno, za svih šest troškova

| Valuta prikaza | Hrana | Prevoz | Smještaj | Ulaznice | Ukupno         |
|----------------|-------|--------|----------|----------|----------------|
| KM             | 21,90 | 108,69 | 183,66   | 35,13    | **349,38 KM**  |
| EUR            | 11,20 | 55,57  | 93,90    | 17,96    | **178,63 EUR** |

Pažnja: 349,38 KM ÷ 1,95583 = 178,64 EUR, a ne 178,63. Ukupno u EUR je zbir zaokruženih EUR iznosa, a ne preračunati ukupni iznos u KM.

#### Granični slučajevi

| \#  | Iznos      | u KM | Napomena                                  |
|-----|------------|------|-------------------------------------------|
| B7  | 0,01 EUR   | 0,02 | 1,95583 feninga → 2                       |
| B8  | 1,00 USD   | 1,86 | 186,27 feninga → 186                      |
| B9  | 100,00 TRY | 5,36 | 535,84 feninga → 536                      |
| B10 | 0,99 HUF   | 0,00 | ispravan iznos, ali manji od pola feninga |

#### Sortiranje (B1–B6, prikaz u KM)

| Sortiranje         | Redoslijed                                                                                               |
|--------------------|----------------------------------------------------------------------------------------------------------|
| najnoviji prvo     | B6 Döner, B5 Muzej, B4 Voz, B3 Hostel, B2 Kafa, B1 Gorivo                                                |
| najveći iznos prvo | B3 Hostel (183,66), B1 Gorivo (60,00), B4 Voz (48,69), B5 Muzej (35,13), B6 Döner (13,69), B2 Kafa (8,21) |

#### Unos iznosa

|           |        |         |     |          |     |          |         |         |             |
|-----------|--------|---------|-----|----------|-----|----------|---------|---------|-------------|
| Unos      | `12,5` | `12.50` | `3` | `100000` | `0` | `12,345` | `1.2.3` | `12,5a` | `100000,01` |
| Ispravan? | da     | da      | da  | da       | ne  | ne       | ne      | ne      | ne          |

## 8. Šta se predaje

U repozitoriju (na `main` grani, do roka):

- **Prvi commit:** upisano slovo verzije (A ili B) u `README.md`.
- **Jedan commit po ispravci.** Poruka commita kaže koja je greška ispravljena, npr. `Greška 3: <kratak opis simptoma>`. Commit sadrži samo tu ispravku, bez usputnih promjena drugog koda.
- U `README.md`: vaš plan testiranja (poglavlje 5.1) i za svaku grešku popunjena tabela. Odgovori su **vlastitim riječima**, 2–4 rečenice po polju.

### 8.1 Tabela u README-u

| \#  | Gdje je (fajl, funkcija) | Kako se reproducira | Uzrok | Ispravka |
|-----|--------------------------|---------------------|-------|----------|
| 1   |                          |                     |       |          |

**Primjer dobro popunjenog reda** (greška iz Zadaće 2A, ne iz ove aplikacije):

| \#  | Gdje je                                | Kako se reproducira                                                                                                                          | Uzrok                                                                                                                                                   | Ispravka                                                                                                                             |
|-----|----------------------------------------|----------------------------------------------------------------------------------------------------------------------------------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------|--------------------------------------------------------------------------------------------------------------------------------------|
| 1   | `PizzaLogic.kt`, funkcija `discount()` | Jedna mala pizza bez dodataka (8,00 KM), kupon `MINUS5`. Račun pokazuje popust 5,00 KM i ukupno 3,00 KM, iako kupon vrijedi tek od 25,00 KM. | Prag se poredi s iznosom **nakon** popusta umjesto sa zbirom pizza, a uz to se koristi `>` umjesto `>=`. Zato se uslov provjerava nad pogrešnim brojem. | Uslov sada poredi zbir pizza (`subtotal >= 2500`) prije oduzimanja popusta. Provjereno referentnim primjerima A3 i A4 i unit testom. |

Loš odgovor bi bio „Bila je greška u popustu, popravio sam if". Iz njega se ne vidi ni kako se greška pokazuje, ni zašto je nastala.

## 9. Odbrana i bodovanje

| Šta                                                                                                                         | Bodovi |
|-----------------------------------------------------------------------------------------------------------------------------|--------|
| **Predaja:** 8 ispravljenih grešaka, jedan commit po ispravci, popunjena tabela u README-u (0,5 boda po grešci)             | 4      |
| **Odbrana, dio 1:** biramo **2 greške** iz vaše predaje, a vi ih objašnjavate bez AI-ja i bez gledanja u README (1 bod po grešci) | 2      |
| **Odbrana, dio 2:** ubacujemo **novu grešku** u vašu aplikaciju, a vi je nalazite i ispravljate **uživo, bez AI-ja**        | 4      |
| **Ukupno**                                                                                                                  | **10** |

- Bodovi se dodjeljuju **tek nakon uspješne odbrane**.
- Greška koja je ispravljena, a ne znate je objasniti, nosi 0 bodova.
- Ispravka koja sakrije simptom, a ne ukloni uzrok (npr. `try/catch` koji proguta izuzetak i ne prikaže ništa, ili izmijenjen test), se ne priznaje.
- Na odbrani se pita i općenito: pitanja iz gradiva P6–P9 na primjeru vaše aplikacije.

## 10. Česta pitanja

**Našao sam 9 grešaka. Šta sad?**  
Moguće je da ste našli nešto što se ponaša drugačije nego što očekujete, a zapravo je po pravilima iz uputa. Provjerite pravila i referentne primjere svoje verzije. Ako ste i dalje sigurni da je greška, upišite je kao dodatnu u README. Boduje se 8 namjerno ubačenih.

**Mogu li usput popraviti nešto što mi se ne sviđa (izgled, nazive)?**  
Ne. Svaki commit sadrži samo ispravku jedne greške. Promjene koje nisu ispravke otežavaju pregled i ne donose bodove.

**Mogu li koristiti stvarni nalog za testiranje?**  
Koristite testne naloge s lozinkom koju ne koristite nigdje drugo. Nalozi su u vašem Firebase projektu, pa ih vidite samo vi. Email može biti izmišljen (npr. `test1@test.ba`), jer Firebase ne provjerava da li postoji.

**Kurs / prognoza su danas drugačiji nego u primjerima.**  
Normalno. Referentni primjeri koriste fiksne vrijednosti i provjeravaju se unit testovima, a ne stvarnim podacima s API-ja.
