# 📘 Zadanie laboratoryjne: Wykresy z MongoDB + XChart w architekturze heksagonalnej

> 🎯 **Cel:** Rozszerz istniejący projekt o generowanie **3 wykresów** na podstawie danych z kolekcji `customers` (MongoDB), z użyciem **XChart**. Rozwiązanie ma być zgodne z **architekturą heksagonalną (ports & adapters)**, a wykresy mają być **dostępne jako pliki PNG** z endpointów HTTP.

---

## 🗂️ Zakres zadania

1. Podłącz projekt do bazy **MongoDB** z kolekcją `customers` (przykładowe dane masz w opisie zadania).
2. Zaimplementuj **3 raporty** (agregacje) i wygeneruj z nich **3 różne wykresy**:

   * **A. Bar Chart:** suma sprzedaży per klient (sumowanie `invoices.total`).
   * **B. Line Chart:** suma sprzedaży w czasie (miesiąc), globalnie lub dla wybranego klienta.
   * **C. Pie Chart:** udział sprzedaży wg kraju (`address.country`).
3. Każdy wykres udostępnij przez **kontroler HTTP** jako **`image/png`**.
4. Zaprojektuj rozwiązanie zgodnie z **architekturą heksagonalną**: domain → ports → adapters.
5. Dbaj o czytelne nazwy serii i osi na wykresach. Każdy wykres powinien posiadać:

   * czytelny tytuł opisujący jego zawartość,

   * podpisane nazwy osi (np. 'Miesiąc', 'Wartość sprzedaży'),

   * nazwę serii danych (np. 'Sprzedaż', 'Udział')..

---

## 🧱 Architektura (hexagonal)

```
                ┌──────────────────────────┐
                │      Web Adapter         │  (Controller REST -> PNG)
                └────────────┬─────────────┘
                               │
                        ┌──────▼──────┐
                        │  Application│  (Use cases)
                        └───┬─────┬───┘
          (port in) ┌───────┘     └────────┐ (port out)
                    ▼                        ▼
           SalesReportQueryPort      ChartGeneratorPort
                    ▲                        ▲
      ┌─────────────┴─────────────┐  ┌───────┴─────────┐
      │   MongoDB Adapter (out)   │  │  XChart Adapter │
      │  (odczyt + agregacje)     │  │ (render -> PNG) │
      └────────────────────────────┘  └─────────────────┘
```

### Proponowane porty (interfejsy)

* `SalesReportQueryPort` – udostępnia metody do pobierania danych dla wykresów:

  * `Map<CustomerId, BigDecimal> sumSalesPerCustomer()`
  * `Map<YearMonth, BigDecimal> sumSalesByMonth(Optional<CustomerId> filter)`
  * `Map<Country, BigDecimal> sumSalesByCountry()`
* `ChartGeneratorPort` – tworzy obraz PNG na podstawie danych kategorycznych/czasowych:

  * `byte[] generateBarChart(String title, List<String> categories, List<Number> values)`
  * `byte[] generateLineChart(String title, List<String> xLabels, List<Number> values)`
  * `byte[] generatePieChart(String title, Map<String, Number> slices)`

### Adapters

* **MongoDB Adapter (out):** implementuje `SalesReportQueryPort` (pipeline agregacji).
* **XChart Adapter (out):** implementuje `ChartGeneratorPort` (konfiguracja XChart + bitmapa PNG).
* **Web Adapter (in):** kontrolery HTTP mapujące wyniki use-case → `image/png`.

---

## 🌐 Kontrakt API (przykładowe endpointy)

> Możesz zmienić ścieżki – ważne, by zwracały `Content-Type: image/png`.

* `GET /charts/sales-per-customer.png`

  * **Opis:** bar chart – suma sprzedaży per klient (np. po nazwisku lub e-mailu).
* `GET /charts/sales-by-month.png`

  * **Query params (opcjonalnie):** `customerId`, `from=YYYY-MM`, `to=YYYY-MM`
  * **Opis:** line chart – trend sprzedaży po miesiącach.
* `GET /charts/sales-by-country.png`

  * **Opis:** pie chart – udział sprzedaży wg kraju.

**Nagłówki odpowiedzi:**

```
HTTP/1.1 200 OK
Content-Type: image/png
Cache-Control: no-store
```

---

## 🗄️ Dane wejściowe (MongoDB)

Zakładamy kolekcję `customers` o schemacie jak w przykładzie (m.in. `address`, `invoices[]`, `invoices.total`, `invoices.invoice_date`).

👉 Uwaga: `invoice_date` jest w formacie `YYYY/M/D`. Znormalizuj na `YYYY-MM` po stronie agregacji lub aplikacji.

### Sugestie agregacji (MongoDB pipeline)

* **A. Bar / per klient:**

```js
[
  { $unwind: "$invoices" },
  { $group: { _id: "$email", total: { $sum: "$invoices.total" } } },
  { $sort: { total: -1 } }
]
```

* **B. Line / po miesiącach:**

```js
[
  { $unwind: "$invoices" },
  { $addFields: { ym: { $substr: ["$invoices.invoice_date", 0, 7] } } },
  { $group: { _id: "$ym", total: { $sum: "$invoices.total" } } },
  { $sort: { _id: 1 } }
]
```

* **C. Pie / wg kraju:**

```js
[
  { $unwind: "$invoices" },
  { $group: { _id: "$address.country", total: { $sum: "$invoices.total" } } }
]
```

> Możesz dodać filtry, np. `customerId`, zakres dat (`$match`).

---

## 🧩 Szkice interfejsów (bez implementacji)

> **Nie** wklejaj gotowych rozwiązań — poniżej tylko kontrakt.

```java
public interface SalesReportQueryPort {
  Map<String, Number> sumSalesPerCustomer();
  Map<String, Number> sumSalesByMonth(@Nullable String customerId,
                                      @Nullable YearMonth from,
                                      @Nullable YearMonth to);
  Map<String, Number> sumSalesByCountry();
}

public interface ChartGeneratorPort {
  byte[] generateBarChart(String title, List<String> categories, List<Number> values);
  byte[] generateLineChart(String title, List<String> xLabels, List<Number> values);
  byte[] generatePieChart(String title, Map<String, Number> slices);
}
```

---

## 🧑‍💻 Kontrolery – kontrakt

```java
@GetMapping(value = "/charts/sales-per-customer.png", produces = MediaType.IMAGE_PNG_VALUE)
public byte[] salesPerCustomer();

@GetMapping(value = "/charts/sales-by-month.png", produces = MediaType.IMAGE_PNG_VALUE)
public byte[] salesByMonth(@RequestParam(required=false) String customerId,
                           @RequestParam(required=false) String from,
                           @RequestParam(required=false) String to);

@GetMapping(value = "/charts/sales-by-country.png", produces = MediaType.IMAGE_PNG_VALUE)
public byte[] salesByCountry();
```

---

## ▶️ Jak uruchomić

1. Upewnij się, że MongoDB działa lokalnie i masz wstawione dane w `customers`.
2. Skonfiguruj `application.yml` (URI + port).
3. Uruchom aplikację (`mvn spring-boot:run` lub z IDE).
4. Wejdź w przeglądarce na:

   * `http://localhost:8080/charts/sales-per-customer.png`
   * `http://localhost:8080/charts/sales-by-month.png`
   * `http://localhost:8080/charts/sales-by-country.png`

> Jeśli widzisz obraz PNG – jest dobrze ✅

---
