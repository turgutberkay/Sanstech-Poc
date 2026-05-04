# iddaa.com QA Test Automation

Selenium 4 + Java 11 + Cucumber 7 + TestNG 7 ile geliştirilmiş test otomasyon framework'ü.

---

## Teknoloji Stack

| Bileşen | Versiyon |
|---------|----------|
| Java | 11 |
| Selenium WebDriver | 4.34.0 |
| Cucumber | 7.20.1 |
| TestNG | 7.11.0 |
| ExtentReports | 5.1.2 |
| Maven | 3.x |

---

## Kurulum

```bash
git clone <repo-url>
cd iddaa-test-automation
mvn clean install -DskipTests
```

**Gereksinimler:** Java 11+, Maven 3.x, Chrome veya Firefox kurulu olmalı.

---

## Çalıştırma

### Tekli Chrome (varsayılan)
```bash
mvn test
```

### 2 Paralel Chrome
```bash
mvn test -DsuiteFile=src/test/resources/testng/testng-chrome-parallel.xml
```

### Headless / Headful Mod
`src/main/resources/config.properties` dosyasında:
```properties
"headless=true"   # arka planda, tarayıcı ekrana çıkmaz
headless=false  # tarayıcı ekranda görünür (varsayılan)
```

### Belirli Tag ile Çalıştırma
`TestRunner.java` içindeki `tags` alanını değiştir:
```
@TC01, @TC02, @TC03, @TC04, @TC05, @All
```

### Rapor
Test tamamlandığında HTML raporu oluşur:
```
test-output/ExtentReport.html
```

---

## Proje Yapısı

```
src/
├── main/java/
│   ├── pages/               # Page Object Model sınıfları
│   │   ├── BultenPage.java
│   │   ├── HomePage.java
│   │   ├── KuponPage.java
│   │   └── PopulerBahislerPage.java
│   └── util/
│       ├── BrowserContext.java   # Thread-safe tarayıcı yönetimi
│       ├── ConfigManager.java    # config.properties okuyucu
│       ├── DriverFactory.java    # WebDriver yaşam döngüsü
│       ├── ElementHelper.java    # Selenium wrapper (wait, scroll, click)
│       ├── ExtentManager.java    # Rapor yönetimi
│       └── OddParser.java        # Oran parse ve çarpım yardımcısı
├── main/resources/
│   └── config.properties         # browser, headless, base.url, explicit.wait
└── test/java/
    ├── context/
    │   └── ScenarioContext.java  # PicoContainer paylaşımlı senaryo state'i
    ├── hooks/
    │   └── Hooks.java            # @Before setup, @After teardown + screenshot
    ├── runner/
    │   ├── TestRunner.java            # Tekli / cross-browser runner
    │   └── ChromeParallelRunner.java  # DataProvider(parallel=true) runner
    └── stepdefs/
        ├── BultenStepDefs.java
        ├── CommonStepDefs.java
        ├── KuponStepDefs.java
        ├── MenuStepDefs.java
        └── PopulerBahislerStepDefs.java
    resources/
        ├── features/             # Cucumber .feature dosyaları
        └── testng/
            ├── testng-single.xml
            ├── testng-chrome-parallel.xml
            └── testng-cross-browser.xml
```

---

## Tasarım Kararları

### Page Object Model
Her sayfa için ayrı bir page class'ı oluşturuldu. Step definition sınıfları yalnızca page metodlarını çağırır ve ExtentReports'a log basar; hiçbir Selenium veya assertion kodu içermez.

### Test Isolation
Cucumber + PicoContainer kombinasyonu her senaryo için ayrı bir `ScenarioContext` instance'ı oluşturur. Bu sayede senaryolar arasında state sızıntısı olmaz ve her senaryo temiz bir `WebDriver` ile başlar.

### ElementHelper
Tüm Selenium etkileşimleri (scroll, wait, click, find) `ElementHelper` üzerinden geçer. Bu sayede timeout ve retry mantığı tek noktada yönetilir ve page object'ler Selenium API'sine doğrudan bağımlı olmaz.

### Thread-Safe Tarayıcı Seçimi
`BrowserContext` sınıfı `ThreadLocal<String>` kullanır. Cross-browser paralel çalışmada TestNG'nin `@BeforeTest @Parameters` mekanizması her test grubunun thread'ine kendi tarayıcı adını set eder; bu sayede `System.setProperty` gibi global ve thread-unsafe yöntemler kullanılmaz.

### Paralel Mimari
İki ayrı runner tercih edildi:
- `TestRunner`: `DataProvider(parallel=false)` — tekli ve cross-browser çalışma için
- `ChromeParallelRunner`: `DataProvider(parallel=true)` — senaryo düzeyinde paralellik için

TestNG suite XML dosyaları `src/test/resources/testng/` altında tutulur. Maven'dan `mvn test -DsuiteFile=<path>` ile seçilir; varsayılan `testng-single.xml`'dir.

### Hata Durumunda Screenshot
`Hooks.java` içindeki `@After` metodu senaryo başarısız olduğunda hem Cucumber raporuna (`scenario.attach`) hem de ExtentReports HTML raporuna Base64 screenshot ekler.

---

## TC-05 — Virgül/Nokta Parse Stratejisi ve Floating Point Toleransı

### Problem
iddaa.com oran değerlerini iki farklı formatta gösterebilir:
- **Oran:** `1,85` (virgül ondalık ayracı) veya `1.85` (nokta ondalık ayracı)
- **Para birimi:** `4.061,50 TL` (nokta binlik ayracı, virgül ondalık ayracı)

`Double.parseDouble` yalnızca noktalı formatı kabul ettiğinden doğrudan parse işlemi `NumberFormatException` fırlatır.

### Çözüm: OddParser

**Oran parse (`OddParser.parse`):**
Regex ile `\d+[.,]\d+` pattern'i bulunur, virgül noktaya çevrilip parse edilir.
Geçersiz değerler (`--`, `0.00`, `0,00`) için `0.0` döner.

```
"1,85"        → 1.85
"T.Oran: 2.24" → 2.24   (prefix kesilir)
"--"           → 0.0
```

**Para birimi parse (`OddParser.parseCurrency`):**
Türkçe binlik ayracı (3 rakam önündeki nokta) kaldırılır, ardından virgül noktaya çevrilir.

```
"4.061,50 TL" → 4061.50
"1.234"       → 1234.0   (binlik nokta)
"2.24"        → 2.24     (ondalık nokta, dokunulmaz)
```

### Floating Point Toleransı

Kayan nokta çarpımları yuvarlama hataları üretir (örn. `2.24 × 3.42 × 1.52 = 11.6637...`).
DOM'dan okunan değer farklı bir yuvarlama ile gösterilebilir.

Bu nedenle `Assert.assertEquals(actual, expected, delta)` kullanılır:

| Kontrol | Tolerans |
|---------|----------|
| Toplam Oran | ±0.02 |
| Maksimum Kazanç | stake × 0.02 |

Değerler `KuponPage` içinde sabit (`TOLERANCE = 0.02`, `STAKE = 50.0`) olarak tanımlanmıştır; test verisinden bağımsız kalacak şekilde tasarlanmıştır.
