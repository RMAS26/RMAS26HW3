# Homework 3 – Find and Fix

ViewModel, networking, Room, DataStore and Firebase in an app that "almost works"

|                     |                                                                                       |
|---------------------|---------------------------------------------------------------------------------------|
| **Course:**         | Mobile Application and Services Development (RMAS), 2026/27                           |
| **Published:**      | Saturday, 12 Dec 2026, 23:00                                                          |
| **Deadline:**       | Saturday, 19 Dec 2026, 23:00 (last commit on the `main` branch)                       |
| **Defense:**        | in person, in a separate slot outside the lab (the slot is announced on Google Classroom) |

The app's user interface is in Bosnian. Where these instructions mention a button or a message, the Bosnian text is given in quotes with the English meaning next to it, e.g. „Osvježi" (Refresh).

## 0. What this homework is about

In Homework 1 and 2 you wrote code from scratch. In real work it is more often the other way round: you get someone else's app that **almost** works, users complain that the app "sometimes behaves strangely", and you have to find when, where and why.

You get a **finished app that compiles and runs**. It contains **8 bugs** in total. For each bug you have to find the **symptom** (what the user sees), the **cause** (which line of code and why) and the **fix**, and explain all of this in your own words. You do not build a new app and you do not rewrite the existing one: you read the code, test, and make the **smallest fix** that solves the problem.

Each student works on **one of two versions**, A or B. **We assign the version to you**, and the list is on Google Classroom. Both versions have the same structure, the same kinds of bugs and the same number of points.

VERSION A

### Kud ćemo vikendom? (Where to this weekend?) – trip planner

Save your favourite trip destinations (Jahorina, Neum, Prokoško jezero…), and for each one the app shows a 7-day forecast, rates every day and suggests the best day for a trip.

More network calls (place search + forecast), forecast cache for offline use.

VERSION B

### Putni novčanik (Travel wallet)

While travelling (Erasmus, a school trip, a summer in Europe) you record your expenses in the currency you paid in, and the app converts everything to KM using the ECB exchange rate and shows how much you spent, in total and per category.

More user input (expenses in Firestore), exchange-rate cache.

| Version | Topic                                   | Points            |
|---------|-----------------------------------------|-------------------|
| **A**   | Kud ćemo vikendom? – trip planner       | 4 + 6 at defense  |
| **B**   | Putni novčanik – travel wallet          | 4 + 6 at defense  |

Write your assigned version in `README.md` (field `Verzija zadaće / Version:`) and make this your **first commit**. Homework done in a version that was not assigned to you is not graded.

How the app **should** behave is described in the rules and reference examples of your version (chapter 6 or 7). They are your only reference when you are not sure whether something is a bug. The correct app is not published.

## 1. AI rules

- **You may use AI** to do the homework.
- **The defense is without AI.** For each bug you must explain: how you reproduced it, which line was wrong, **why** it caused the symptom, and why your fix works. If you cannot explain a bug and its fix, the bug is not counted, even if it is fixed.
- At the defense we pick **2 of your 8 bugs** for you to explain, and you do not know in advance which ones. So you have to understand all 8.
- At the defense we also insert a **new bug** into your app, and you find and fix it live, on your own. This part carries the most points (chapter 9).

**Tip:** AI is good at "fixing" code by rewriting it. That is not the goal. If AI suggests changing 40 lines, you have almost certainly lost sight of the real bug, and you will not be able to explain it at the defense. A good fix is usually 1–5 lines. It is most useful to ask AI *"what does this function do and in which situation could it give a wrong result?"*, not *"fix my app"*.

## 2. Course material

The homework uses only what was covered in the lectures. Before you start, review:

| Lecture | Topic                                              |
|---------|----------------------------------------------------|
| P6      | ViewModel, lifecycle, `viewModelScope`             |
| P7      | Networking, coroutines, Loading / Success / Error states |
| P8      | Room (Entity, DAO, Flow, migrations), DataStore    |
| P9      | Repository, Firebase Auth and Firestore            |

## 3. How the app is built

Both versions have the same structure, as in the lectures:

```
Compose screen (display + events)
      ↓ ↑
ViewModel      (screen state)
      ↓ ↑
Repository     (network or cache?)
   ↓       ↓            ↓            ↓
API        Room         DataStore    Firestore
(Retrofit) (local cache) (settings)  (user's data)

Firebase Auth: sign-in with email and password
```

Room, DataStore and Firestore are used by the repository. Firebase Auth determines whose data it is.

The data rule, in both versions:

| Where         | What lives there                                            | Why there                                                        |
|---------------|-------------------------------------------------------------|------------------------------------------------------------------|
| **Firestore** | what the user creates (places, expenses)                    | belongs to the user, visible on another phone after signing in   |
| **Room**      | the latest data from the API (forecast, exchange rates)     | so the app works offline, with a label showing how old the data is |
| **DataStore** | settings (units, sorting, display currency)                 | a setting of this phone, kept after the app is restarted         |
| **ViewModel** | screen state (text in a field, Loading / Success / Error)   | survives rotation, disappears when the user leaves the screen    |

Computed results (day rating, amount in KM, totals) are **not stored** anywhere. They are computed from the data every time, as in Homework 2.

## 4. Getting started

1.  **Clone the repository** from Classmoji. It contains two projects: `VerzijaA_KudCemoVikendom` and `VerzijaB_PutniNovcanik`. In Android Studio open **only the folder of your version** (**File → Open**). The project is already created, do not create a new one. `README.md` is in the root of the repository.
2.  **Create your own Firebase project.** The file `app/google-services.json` in the repository is a placeholder: the project compiles with it, but sign-in does not work.
    1.  At <https://console.firebase.google.com> create a new project (Google Analytics is not needed).
    2.  **Build → Authentication → Get started → Sign-in method → Email/Password** → enable → **Save**.
    3.  **Build → Firestore Database → Create database** (Standard, location `eur3`, production mode). In the **Rules** tab paste the rules below and click **Publish**.
    4.  **Project Overview → Add app → Android**. The package name must be exactly `ba.rmas.izlet` (version A) or `ba.rmas.novcanik` (version B). Leave the other fields empty.
    5.  Download `google-services.json` and replace the file in the `app/` folder of your version with it. Skip the steps for adding the SDK, everything is already in the project.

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

    These rules are intentionally simple and **are not part of the homework**. Do not change them.
3.  **Do not upgrade versions** (Gradle, libraries) and **do not add new libraries**. Everything you need is already there. Ignore the yellow "A newer version of … is available" warnings.
4.  Run the app and create a test account. The email can be made up; do not use a password you use anywhere else.
5.  Run all unit tests: right-click `app/src/test` → **Run 'Tests in…'**. A failing test is a clue, not a nuisance.

### 4.1 Useful tools

- **Logcat** (filter by the app's package name): if the app crashes, the exception and the **exact line** in your code are here. Always check Logcat first.
- **App Inspection → Database Inspector**: see what is actually in the Room database, live, while you use the app.
- **Breakpoint + Debug**: stop execution in the repository and look at what arrived from the API.

## 5. How to look for bugs

What you know about the bugs:

- There are exactly **8**, spread across **all layers** of the app (screen, ViewModel, repository, network, Room, DataStore, Firebase, logic).
- **None of them is a compile error.** They all show up only when the app is used.
- Some show up right away, others only in certain situations. **Which situations, you have to find out yourself**: think about everything a mobile app has to withstand in real use (lectures P6–P9).
- The bugs are **independent**: fixing one neither reveals nor breaks another. You can find and fix each one separately.
- There are no comments in the code that reveal the bugs. The comments that exist are correct.

### 5.1 Test plan

You make the test plan **yourself**. As the first part of your submission, write in `README.md` a list of the situations in which you tested the app and why you chose them. For each situation write what you expected according to the rules in these instructions, and what actually happened.

Test **every screen**, not only what looks "suspicious" to you. Also run all unit tests in `src/test`.

**Do not change the tests.** If a unit test fails, the bug is in the app code, not in the test. The tests are written according to the rules in these instructions. A fix that "fixes" a test by changing the expected value is not accepted.

### 5.2 From symptom to cause

When you find a symptom, follow the data through the layers, **top to bottom**: what the screen shows → where it gets it from (which state in the ViewModel) → who fills that state (the repository) → where the repository gets the data from (API, Room, Firestore, DataStore). At each step ask yourself: *where does this data live, who changes it, and how long does it last?* These are the same questions as in Homework 2, just across more layers.

## 6. Version A – Kud ćemo vikendom? (trip planner)

The user saves their trip destinations, and for each place the app shows the forecast for the next 7 days, rates each day as „Odličan" (Excellent), „Dobar" (Good) or „Loš" (Bad) for a trip, and suggests the best day. The forecast is cached, so the latest forecast can be seen even on a mountain without signal.

### 6.1 Screens

1.  **Sign-in:** email and password (Firebase Auth), buttons „Prijava" (Sign in) and „Novi nalog" (New account).
2.  **My places** („Moja mjesta"): list of saved places. For each: name, region, today's maximum temperature, weather icon, today's rating and the recommendation („Najbolji dan: subota" – Best day: Saturday). A button to add a place, a delete button for each place, a settings button.
3.  **Add place** („Dodaj mjesto"): TextField for search. Results come from the Open-Meteo Geocoding API and are shown as "Neum, Federacija Bosne i Hercegovine, Bosna i Hercegovina". Tapping a result adds the place to my places and returns to the list.
4.  **Place details:** 7-day forecast. For each day: date and day of the week, icon, min/max temperature, precipitation (mm), strongest wind (km/h) and the day's rating. Below: „Osvježeno: 09.12. u 14:32" (Refreshed: 09.12. at 14:32) and the „Osvježi" (Refresh) button.
5.  **Settings** („Postavke"): temperature unit (°C / °F), list sorting (by name / by today's temperature), sign out.

### 6.2 Where the data is

| Data                                                     | Where it is stored                                                        | Why                                                            |
|----------------------------------------------------------|---------------------------------------------------------------------------|----------------------------------------------------------------|
| My places (id, name, region, country, latitude, longitude) | Firestore, `users/{uid}/places/{id}`, where `id` comes from the Geocoding API | belongs to the user, visible on another phone too           |
| Forecast per place and day + refresh time                | Room                                                                      | visible offline, with a label showing the last refresh time    |
| Temperature unit, sorting                                | DataStore                                                                 | a setting of this phone                                        |

### 6.3 API (no key)

**Place search** (Open-Meteo Geocoding):

    https://geocoding-api.open-meteo.com/v1/search?name=Neum&count=10&language=hr

The fields used from the response are `results[].id`, `name`, `admin1` (region), `country`, `latitude`, `longitude`. If nothing is found, the `results` field is **missing** from the response.

**Forecast** (the coordinates from the search go into the second call):

    https://api.open-meteo.com/v1/forecast?latitude=42.92&longitude=17.61&daily=weather_code,temperature_2m_max,temperature_2m_min,precipitation_sum,wind_speed_10m_max&timezone=auto&forecast_days=7

The response has a `daily` object with **parallel lists**: `time[i]` is the date, and `temperature_2m_max[i]`, `precipitation_sum[i]`… are the values for that same day. Temperatures are in °C, wind in km/h, precipitation in mm. The API always returns °C; °F is computed in the app.

Weather icon by `weather_code`:

|          |       |               |        |       |       |              |               |               |
|----------|-------|---------------|--------|-------|-------|--------------|---------------|---------------|
| Code     | 0     | 1–3           | 45, 48 | 51–67 | 71–77 | 80–82        | 85–86         | 95–99         |
| Meaning  | clear | partly cloudy | fog    | rain  | snow  | rain showers | snow showers  | thunderstorm  |

### 6.4 Rules

#### Day rating for a trip

The rules are checked **in this order**:

1.  Bad if **any** of these holds: precipitation ≥ 5.0 mm; wind ≥ 50 km/h; `weather_code` ≥ 95 (thunderstorm).
2.  Excellent if **all** of these hold: precipitation \< 1.0 mm; wind \< 30 km/h; maximum temperature from 15 to 28 °C (inclusive).
3.  Otherwise Good.

The rating is always computed from the °C values, regardless of the selected display unit.

#### Recommendation

The best of the 7 forecast days is the day with the best rating (Excellent \> Good \> Bad). If several days have the same rating, the **earliest** is chosen. If all days are Bad, the app shows „Ove sedmice nema dobrog dana za izlet" (No good day for a trip this week). Today counts as a forecast day.

#### Temperature

- Shown as a whole number, rounded to the nearest whole number, **half rounds up** (21.5 → 22; −2.5 → −2).
- °F = °C × 9/5 + 32, computed from the **unrounded** °C value, and only then rounded.

#### Sorting the "My places" list

- **By name:** alphabetically, upper and lower case do not matter.
- **By today's temperature:** warmest first, by the unrounded value. Same value → by name. A place that has no forecast yet goes to the end.

#### Network and cache

- When the list or details are opened, and on the „Osvježi" (Refresh) button, the app tries to fetch a fresh forecast. If it succeeds, it writes it into Room and displays it **from Room**.
- If the network fails, the latest forecast from Room is shown with the banner „Nema interneta – prognoza od 09.12. u 14:32" (No internet – forecast from 09.12. at 14:32).
- If there is nothing in Room for that place either: the message „Prognoza nije dostupna bez interneta" (Forecast not available offline) and a „Pokušaj ponovo" (Try again) button. The loading indicator never stays forever.
- Refreshing again does not create duplicate rows in the cache: new data for the same place and day replaces the old.
- Adding a place that is already in the list does not create a duplicate.

### 6.5 Reference examples (version A)

These values are also in the unit tests.

#### Day rating

| \#  | Precipitation (mm) | Wind (km/h) | Max °C | weather_code | Rating    | Why                                         |
|-----|--------------------|-------------|--------|--------------|-----------|---------------------------------------------|
| A1  | 0.0                | 12          | 22.0   | 1            | Excellent | everything within limits                    |
| A2  | 0.8                | 25          | 15.0   | 2            | Excellent | 15 °C is included                           |
| A3  | 1.0                | 10          | 20.0   | 61           | Good      | precipitation is not \< 1.0                 |
| A4  | 0.0                | 30          | 24.0   | 0            | Good      | wind is not \< 30                           |
| A5  | 0.0                | 8           | 29.0   | 0            | Good      | too warm                                    |
| A6  | 4.9                | 49          | 10.0   | 80           | Good      | below all limits for Bad                    |
| A7  | 5.0                | 5           | 20.0   | 63           | Bad       | precipitation ≥ 5.0                         |
| A8  | 0.2                | 50          | 18.0   | 3            | Bad       | wind ≥ 50                                   |
| A9  | 0.0                | 10          | 24.0   | 95           | Bad       | thunderstorm, even though everything else is excellent |

#### Recommendation

| \#  | Ratings from today (7 days)                          | Recommendation                          |
|-----|------------------------------------------------------|-----------------------------------------|
| A10 | Bad, Good, Excellent, Good, Excellent, Bad, Bad      | day 3 (first Excellent)                 |
| A11 | Good, Bad, Good, Bad, Bad, Bad, Bad                  | today (first Good)                      |
| A12 | all Bad                                              | „Ove sedmice nema dobrog dana za izlet" |

#### Temperature

|                |      |      |      |      |     |      |
|----------------|------|------|------|------|-----|------|
| °C from API    | 21.5 | 21.4 | −3.7 | −2.5 | 0.0 | 28.0 |
| Shown in °C    | 22   | 21   | −4   | −2   | 0   | 28   |
| Shown in °F    | 71   | 71   | 25   | 28   | 32  | 82   |

#### Sorting

Today's max temperatures: Jahorina −2.5 · Neum 14.6 · Vlašić 3.0 · Bjelašnica −4.1 · Mostar 12.0 · Prokoško jezero (no forecast).

| Sorting           | Order                                                                                   |
|-------------------|-----------------------------------------------------------------------------------------|
| by name           | Bjelašnica, Jahorina, Mostar, Neum, Prokoško jezero, Vlašić                             |
| by temperature    | Neum (15), Mostar (12), Vlašić (3), Jahorina (−2), Bjelašnica (−4), Prokoško jezero (–) |

## 7. Version B – Putni novčanik (travel wallet)

When travelling you pay in euros, forints, francs, pounds… In the end nobody knows how much was actually spent. The user records each expense **in the currency they paid in**, and the app converts everything to KM (or EUR) using the latest European Central Bank rate and shows the total, overall and per category.

### 7.1 Screens

1.  **Sign-in:** email and password (Firebase Auth), buttons „Prijava" (Sign in) and „Novi nalog" (New account).
2.  **Expenses** („Troškovi"): list of expenses. For each: description, date, category, amount in the original currency ("38500,00 HUF") and the converted amount ("183,66 KM"). Above the list: the **total** in the display currency and the sum **per category**. An „Dodaj trošak" (Add expense) button; tapping an expense opens it for editing.
3.  **Expense (add / edit):** description (TextField), amount (TextField), currency (choice), category (choice), date. Buttons „Spremi" (Save) and „Obriši" (Delete; delete only when editing). It also shows the converted amount live ("≈ 183,66 KM").
4.  **Exchange rates** („Kurs"): rates for the supported currencies against EUR, the rate date („Kurs ECB na dan 08.12.2026" – ECB rate on 08.12.2026), the „Osvježi" (Refresh) button.
5.  **Settings** („Postavke"): display currency (KM / EUR), list sorting (newest first / largest amount first), sign out.

### 7.2 Where the data is

| Data                                                                                   | Where it is stored                     | Why                                                                          |
|----------------------------------------------------------------------------------------|----------------------------------------|------------------------------------------------------------------------------|
| Expenses (description, amount in cents, currency, category, date, time of entry)       | Firestore, `users/{uid}/expenses/{id}` | belong to the user; entered on the phone while travelling, reviewed on another device at home |
| Exchange rates + rate date + refresh time                                              | Room                                   | so conversion works offline (roaming!)                                       |
| Display currency, sorting                                                              | DataStore                              | a setting of this phone                                                      |

An expense is stored in Firestore **in its original currency**, never converted. The amount in KM is computed when it is displayed, from the expense and the exchange rates.

### 7.3 API (no key)

**Exchange rates** (Frankfurter, European Central Bank data):

    https://api.frankfurter.dev/v1/latest?from=EUR

    { "amount": 1.0, "base": "EUR", "date": "2026-12-08",
      "rates": { "CHF": 0.94, "GBP": 0.835, "HUF": 410.0, "USD": 1.05, ... } }

`rates["HUF"] = 410.0` means: **1 EUR = 410 HUF**. The ECB publishes rates on working days, so `date` is often yesterday or the last Friday.

**KM is not on the ECB list.** KM is pegged to the euro at a fixed rate, so the app adds it itself: **1 EUR = 1.95583 KM**. Supported currencies: KM, EUR, USD, CHF, GBP, HUF, CZK, TRY.

### 7.4 Rules

#### Expense amount

The amount in the field is valid if (same as the price in Homework 2):

- it contains only digits and at most one decimal separator (**both comma and dot** are accepted);
- it has at most two decimals;
- it is greater than 0 and at most 100000,00.

An invalid amount shows an error below the field, and „Spremi" (Save) is disabled. It is also disabled while the description is empty (spaces do not count).

#### Conversion

- Amounts are stored as `Int` in the smallest unit (cents, fenings, fillér…): 38500,00 HUF = `3850000`. The rate is a `Double`, but **the result is rounded immediately** to the nearest cent, **half up**, and further computation is done in `Int`.
- To KM: `km = amount ÷ rate × 1.95583`, rounded to the cent. For EUR the rate is 1.
- To EUR: `eur = amount ÷ rate`, rounded to the cent. KM to EUR: `amount ÷ 1.95583`.
- An expense already in the display currency is not converted (60,00 KM is 60,00 KM, not 59,99).
- The **total** is the sum of the already rounded expense amounts, not a converted sum. The same applies to the per-category sum.
- If there are no exchange rates (first launch without internet), expenses in a foreign currency show "–", and instead of the total the app shows „Za preračunavanje treba kursna lista" (Exchange rates are needed for conversion).

#### Categories, display and sorting

- Categories: **Hrana (Food), Prevoz (Transport), Smještaj (Accommodation), Ulaznice (Tickets), Ostalo (Other)**. The per-category sum is shown only for categories that have expenses.
- Amounts: two decimals, decimal comma, no thousands separator: "38500,00 HUF", "183,66 KM".
- **Newest first:** by expense date, newer first; same date → entered later comes first.
- **Largest amount first:** by the converted amount in the display currency, larger first.

#### Network, cache and accounts

- On launch and on „Osvježi" (Refresh) the app fetches the exchange rates and writes them into Room. Conversion always uses the rates from Room.
- Offline, the latest exchange rates are used, with the banner „Nema interneta – kurs od 08.12.2026" (No internet – rates from 08.12.2026). The loading indicator never stays forever.
- A new, edited or deleted expense is visible **immediately** in the list and in the totals, without manual refreshing.
- After signing out and signing in with another account, only that account's expenses are visible.

### 7.5 Reference examples (version B)

The rates in the examples are **made up and fixed**, so the tests always give the same result: 1 EUR = 1.05 USD = 0.94 CHF = 0.835 GBP = 410 HUF = 36.50 TRY = 1.95583 KM.

#### Individual expenses

| \#  | Description        | Date   | Category       | Amount       | in KM  | in EUR |
|-----|--------------------|--------|----------------|--------------|--------|--------|
| B1  | Gorivo, Sarajevo   | 01.07. | Transport      | 60,00 KM     | 60,00  | 30,68  |
| B2  | Kafa i kolač, Beč  | 02.07. | Food           | 4,20 EUR     | 8,21   | 4,20   |
| B3  | Hostel, Budimpešta | 03.07. | Accommodation  | 38500,00 HUF | 183,66 | 93,90  |
| B4  | Voz Zürich–Luzern  | 06.07. | Transport      | 23,40 CHF    | 48,69  | 24,89  |
| B5  | Muzej, London      | 09.07. | Tickets        | 15,00 GBP    | 35,13  | 17,96  |
| B6  | Döner, Beč         | 12.07. | Food           | 7,00 EUR     | 13,69  | 7,00   |

#### Totals, for all six expenses

| Display currency | Food  | Transport | Accommodation | Tickets | Total          |
|------------------|-------|-----------|---------------|---------|----------------|
| KM               | 21,90 | 108,69    | 183,66        | 35,13   | **349,38 KM**  |
| EUR              | 11,20 | 55,57     | 93,90         | 17,96   | **178,63 EUR** |

Note: 349,38 KM ÷ 1.95583 = 178,64 EUR, not 178,63. The total in EUR is the sum of the rounded EUR amounts, not the converted KM total.

#### Edge cases

| \#  | Amount     | in KM | Note                                       |
|-----|------------|-------|--------------------------------------------|
| B7  | 0,01 EUR   | 0,02  | 1.95583 fenings → 2                        |
| B8  | 1,00 USD   | 1,86  | 186.27 fenings → 186                       |
| B9  | 100,00 TRY | 5,36  | 535.84 fenings → 536                       |
| B10 | 0,99 HUF   | 0,00  | a valid amount, but less than half a fening |

#### Sorting (B1–B6, displayed in KM)

| Sorting                | Order                                                                                                     |
|------------------------|-----------------------------------------------------------------------------------------------------------|
| newest first           | B6 Döner, B5 Muzej, B4 Voz, B3 Hostel, B2 Kafa, B1 Gorivo                                                 |
| largest amount first   | B3 Hostel (183,66), B1 Gorivo (60,00), B4 Voz (48,69), B5 Muzej (35,13), B6 Döner (13,69), B2 Kafa (8,21) |

#### Amount input

|          |        |         |     |          |     |          |         |         |             |
|----------|--------|---------|-----|----------|-----|----------|---------|---------|-------------|
| Input    | `12,5` | `12.50` | `3` | `100000` | `0` | `12,345` | `1.2.3` | `12,5a` | `100000,01` |
| Valid?   | yes    | yes     | yes | yes      | no  | no       | no      | no      | no          |

## 8. What to submit

In the repository (on the `main` branch, by the deadline):

- **First commit:** the version letter (A or B) written in `README.md`.
- **One commit per fix.** The commit message says which bug was fixed, e.g. `Bug 3: <short description of the symptom>`. The commit contains only that fix, with no other incidental code changes.
- In `README.md`: your test plan (chapter 5.1) and the table filled in for each bug. Answers are **in your own words**, 2–4 sentences per field. You may write in English.

### 8.1 Table in the README

| \#  | Where (file, function) | How to reproduce | Cause | Fix |
|-----|------------------------|------------------|-------|-----|
| 1   |                        |                  |       |     |

**Example of a well-filled row** (a bug from Homework 2A, not from this app):

| \#  | Where                                  | How to reproduce                                                                                                                              | Cause                                                                                                                                               | Fix                                                                                                                                       |
|-----|----------------------------------------|-----------------------------------------------------------------------------------------------------------------------------------------------|-----------------------------------------------------------------------------------------------------------------------------------------------------|-------------------------------------------------------------------------------------------------------------------------------------------|
| 1   | `PizzaLogic.kt`, function `discount()` | One small pizza with no toppings (8,00 KM), coupon `MINUS5`. The receipt shows a 5,00 KM discount and a total of 3,00 KM, although the coupon is valid only from 25,00 KM. | The threshold is compared with the amount **after** the discount instead of the pizza subtotal, and `>` is used instead of `>=`. So the condition is checked against the wrong number. | The condition now compares the pizza subtotal (`subtotal >= 2500`) before the discount is subtracted. Checked with reference examples A3 and A4 and a unit test. |

A bad answer would be "There was a bug in the discount, I fixed the if". It shows neither how the bug appears nor why it happened.

## 9. Defense and grading

| What                                                                                                                         | Points |
|------------------------------------------------------------------------------------------------------------------------------|--------|
| **Submission:** 8 fixed bugs, one commit per fix, the table filled in in the README (0.5 points per bug)                     | 4      |
| **Defense, part 1:** we pick **2 bugs** from your submission, and you explain them without AI and without looking at the README (1 point per bug) | 2      |
| **Defense, part 2:** we insert a **new bug** into your app, and you find and fix it **live, without AI**                      | 4      |
| **Total**                                                                                                                    | **10** |

- Points are awarded **only after a successful defense**.
- A bug that is fixed but that you cannot explain is worth 0 points.
- A fix that hides the symptom instead of removing the cause (e.g. a `try/catch` that swallows the exception and shows nothing, or a changed test) is not accepted.
- At the defense there are also general questions: course material from P6–P9, applied to your app.

## 10. FAQ

**I found 9 bugs. What now?**  
You may have found something that behaves differently than you expect but is actually according to the rules in these instructions. Check the rules and reference examples of your version. If you are still sure it is a bug, add it as an extra one in the README. The 8 intentionally inserted bugs are the ones that are graded.

**Can I also fix something I don't like (layout, names)?**  
No. Each commit contains only the fix of one bug. Changes that are not fixes make review harder and earn no points.

**Can I use a real account for testing?**  
Use test accounts with a password you don't use anywhere else. The accounts are in your own Firebase project, so only you can see them. The email can be made up (e.g. `test1@test.ba`), because Firebase does not check whether it exists.

**Today's exchange rate / forecast differs from the examples.**  
That is normal. The reference examples use fixed values and are checked by unit tests, not with real data from the API.
