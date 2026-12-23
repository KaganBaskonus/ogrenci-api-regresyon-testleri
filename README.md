# Öğrenci API Regresyon Testleri

**Kağan Başkonuş**

Kapadokya Üniversitesi · Bilgi Güvenliği Teknolojisi

Yazılım Test Mühendisliği Proje Ödevi

Öğrenci kayıt servisinin HTTP davranışını Java 17, Maven, JUnit 5 ve REST Assured ile otomatik olarak doğrulayan eğitim amaçlı bir regresyon projesidir. Testlerde yerel bir API başlatılır ve gerçek HTTP istekleri gönderilir. Tüm öğrenci kayıtları kurgusal test verileridir.

- [GitHub deposu](https://github.com/KaganBaskonus/ogrenci-api-regresyon-testleri)
- [Proje sunumu (PowerPoint)](sunum/ogrenci-api-regresyon-sunumu.pptx)
- [Canlı demo rehberi](sunum/demo-rehberi.md)
- [Gerçek test çalıştırma raporu](rapor/test-sonuclari.md)

## Hızlı başlangıç

**Gereksinimler**

- JDK 17 veya üzeri
- Apache Maven 3.9.x
- İlk çalıştırmada Maven bağımlılıklarını indirmek için internet bağlantısı

Terminalde proje dizinine geçip şu komutları çalıştırın.

```shell
java -version
mvn -version
mvn clean test
```

Test çalıştırıldığında JUnit her senaryodan önce API'yi `127.0.0.1` üzerinde boş bir portta başlatır. Sunucunun elle çalıştırılması gerekmez. Her test sonrasında sunucu durdurulur. Bağımlılıklar önbelleğe alındıktan sonra dış API bağlantısına da gerek duyulmaz.

Türkçe Windows yerel ayarında REST Assured 5.x, bazı 400 ve 404 GET yanıtlarının işlenmesi sırasında hata verebilir. Bu bilinen araç davranışı için test JVM'inin dil ve ülke ayarı Maven Surefire'da `en/US`, dosya kodlaması UTF-8 olarak belirlenmiştir. Bu ayar API'nin Türkçe JSON alan değerlerini değiştirmez. [REST Assured sorun kaydı #1534](https://github.com/rest-assured/rest-assured/issues/1534).

Maven Surefire koşunun özetini terminale yazdırır. Ayrıntılı JUnit raporları `target/surefire-reports/` klasöründeki XML ve TXT dosyalarındadır. 23 Aralık 2026 tarihindeki [doğrulanmış yerel test koşusunda](rapor/test-sonuclari.md) 16 testin tamamı başarıyla sonuçlandı. Her çalıştırmanın güncel sonucunu kendi Surefire raporu gösterir.

## Teknolojiler

| Araç | Sürüm | Kullanım |
|---|---|---|
| Java | 17 | Öğrenci servisi ve test kodu |
| Maven | 3.9.x | Bağımlılık ve derleme yönetimi |
| REST Assured | 5.5.7 | HTTP isteği gönderme ve yanıt doğrulama |
| JUnit Jupiter | 5.11.4 | Test yaşam döngüsü ve parametrik testler |
| Jackson | 2.18.3 | JSON okuma ve yazma |
| Maven Surefire | 3.5.2 | JUnit testlerini çalıştırma ve raporlama |

## API sözleşmesi

Tüm yanıtların içerik türü `application/json` olmalıdır.

| HTTP metodu ve yol | Başarılı durum | Diğer durumlar | Açıklama |
|---|---:|---|---|
| `GET /api/students` | 200 | — | Bellekteki öğrenci listesini döndürür |
| `GET /api/students/{id}` | 200 | 400, 404 | Kimliği bilinen öğrenciyi getirir |
| `POST /api/students` | 201 | 400, 409, 415 | JSON gövdesiyle bir öğrenci oluşturur |

Bir öğrenci kaydında sunucunun verdiği pozitif tam sayı `id`, benzersiz sekiz rakamdan oluşan metin `studentNumber`, zorunlu `firstName`, `lastName`, `department` ve 1–4 arasında tam sayı `classYear` alanları bulunur.

### GET isteği örneği

`GET /api/students/1` çağrısının beklenen durumu `200 OK` ve yanıt gövdesi:

```json
{
  "id": 1,
  "studentNumber": "90000001",
  "firstName": "Deniz",
  "lastName": "Yılmaz",
  "department": "Yazılım Mühendisliği",
  "classYear": 2
}
```

### POST isteği örneği

`POST /api/students` çağrısı aşağıdaki JSON istek gövdesini kullanır.

```json
{
  "studentNumber": "90000003",
  "firstName": "Ece",
  "lastName": "Aksoy",
  "department": "Bilgisayar Programcılığı",
  "classYear": 1
}
```

Beklenen durum `201 Created`. Başlangıçtaki iki sentetik kayda eklenen yeni öğrencinin `id` alanı `3`, `Location` başlığı `/api/students/3` olmalıdır. Yanıt gövdesindeki öğrenci alanları istekle eşleşmelidir. Oluşturulan öğrenci aynı test içinde GET ile tekrar okunur.

Hata yanıtları, örneğin bulunamayan bir öğrenci için:

```json
{
  "errorCode": "STUDENT_NOT_FOUND",
  "message": "Öğrenci bulunamadı."
}
```

## Regresyon test matrisi

Her HTTP çağrısında durum kodu, JSON gövdesinde beklenen değerler, JSON içerik türü ve **2.000 ms'den kısa** yanıt süresi kontrol edilir.

| ID | Senaryo | Beklenen HTTP | Gövde ve diğer doğrulamalar | Yürütüm |
|---|---|---:|---|---:|
| TC-01 | Başlangıçtaki listeyi getir | 200 | 2 kayıt, doğru kimlikler ve öğrenci numaraları | 1 |
| TC-02 | Var olan öğrenciyi getir | 200 | Kaydın bütün alanları | 1 |
| TC-03 | Bulunmayan öğrenciyi getir | 404 | `STUDENT_NOT_FOUND` ve mesaj | 1 |
| TC-04 | Geçersiz öğrenci kimliğiyle GET | 400 | `INVALID_ID` ve mesaj | 1 |
| TC-05 | Öğrenci oluştur, ardından GET ile oku | 201 / 200 | Yeni kimlik, tüm alanlar, Location ve kayıt doğrulaması | 1 |
| TC-06 | Mevcut öğrenci numarasıyla POST | 409 / 200 | `DUPLICATE_STUDENT_NUMBER`, liste değişmez | 1 |
| TC-07 | Bozuk JSON ile POST | 400 | `INVALID_JSON` ve mesaj | 1 |
| TC-08 | Geçersiz numara, boş ad, yalnızca boşluktan oluşan soyad, eksik bölüm | 400 | `INVALID_STUDENT` ve senaryoya özel mesaj | 4 |
| TC-09 | Geçerli sınıf sınırları (1, 4) | 201 | Yeni kimlik, numara ve sınıf düzeyi | 2 |
| TC-10 | Geçersiz sınıf sınırları (0, 5) | 400 | `INVALID_STUDENT` ve mesaj | 2 |
| TC-11 | JSON dışındaki içerik türüyle POST | 415 | `UNSUPPORTED_MEDIA_TYPE` ve mesaj | 1 |
| | **Toplam** | | | **16** |

Üç parametrik test metodu farklı girdilerle ayrı JUnit yürütümleri üretir. Başarı senaryoları, olumsuz senaryolar, sınır değer analizi ve POST sonrası GET ile kalıcılık kontrolü vardır.

2.000 ms eşiği, eğitim amaçlı yerel API için işlevsel regresyon kontrolüdür. Bu eşik müşterinin ağ koşulları, Java çalışma zamanının başlangıç yükü ve REST Assured ölçüm maliyetinden etkilenebilir. Üretim kapasitesi ile yük altındaki performansı değerlendirmek için ayrı yük testleri gerekir.

## Kod yapısı ve tasarım kararları

```text
ogrenci-api-regresyon-testleri/
├── pom.xml
├── README.md
├── src/
│   ├── main/java/tr/edu/project/student/
│   │   ├── Student.java
│   │   ├── CreateStudentRequest.java
│   │   └── StudentApiServer.java
│   └── test/java/tr/edu/project/student/
│       ├── BaseApiTest.java
│       └── StudentApiRegressionTest.java
├── .github/workflows/regression-tests.yml
├── rapor/test-sonuclari.md
└── sunum/
    ├── ogrenci-api-regresyon-sunumu.pptx
    └── demo-rehberi.md
```

- `StudentApiServer`, iş kurallarını uygulayan ve veriyi bellekte tutan yerel HTTP servisidir.
- `Student` ve `CreateStudentRequest`, yanıt ve istek veri modellerini tanımlar.
- `BaseApiTest`, sunucuyu JUnit yaşam döngüsüyle yönetir. Ortak istek ve yanıt özelliklerini tek noktada toplar.
- `StudentApiRegressionTest`, bağımsız testleri içerir. REST Assured'ın `given() / when() / then()` yapısı hazırla, işlemi yap, doğrula adımlarını görünür kılar.
- Test çalıştırmaları birbirinden bağımsızdır. Her senaryo aynı başlangıç verisini alır ve geçici bir port kullanır.
- Doğrulama hatasında REST Assured istek ve yanıt ayrıntılarını gösterir. Bu kayıtlar hata nedenini incelemeyi kolaylaştırır.
- GitHub Actions iş akışı her push ve pull request üzerinde testleri Java 17 ile çalıştırır ve JUnit raporunu saklar.

## Yazılım Test Mühendisliği ödev ölçütleri

| İstenen madde | Projedeki karşılığı |
|---|---|
| Java, Maven ve JUnit | Java 17, `pom.xml`, JUnit Jupiter |
| REST Assured | Tüm HTTP testlerinin `given/when/then` yapısı |
| GET | TC-01–TC-04, TC-05 ve TC-06 doğrulama çağrıları |
| POST ve istek gövdesi | TC-05–TC-11, JSON istek verileri |
| HTTP durum kodu kontrolü | Her çağrıdaki `statusCode(...)` |
| Yanıt gövdesi kontrolü | Her çağrıdaki `body(...)` |
| Belirli yanıt süresi sınırı | `BaseApiTest` ortak yanıt özelliğinde `expectResponseTime(lessThan(2000L), MILLISECONDS)` |
| Proje ve test yazma pratikleri | Bağımsız testler, ortak özellikler, sınır değerler, hata senaryoları ve CI |
| Sunum ve GitHub paylaşımı | Bu depo, [PowerPoint sunumu](sunum/ogrenci-api-regresyon-sunumu.pptx) ve çalıştırma komutları |

## Yapay zekâ destekli test mühendisliği

Projenin test senaryoları, kod taslağı ve dokümantasyonunda yapay zekâ desteğinden yararlanıldı. Örneğin sınıf düzeyi 1–4 kısıtı için geçerli sınır değerleri (1 ve 4), sınırın dışındaki değerler (0 ve 5) ve diğer olumsuz istekler senaryo olarak düzenlendi.

Testlerin güvenilirliği API sözleşmesinden türetilen somut beklentilere, çalıştırılabilir doğrulamalara ve JUnit raporlarına dayanır. REST Assured ve JUnit her koşuda bu beklentileri otomatik kontrol eder. Yapay zekânın önerdiği test verilerini ve doğrulamaları geliştirici incelemeli, gereksinim değiştiğinde testleri güncellemelidir.

## Canlı sunum akışı

1. `pom.xml` dosyasındaki Java, JUnit ve REST Assured sürümlerini gösterin.
2. `BaseApiTest.java` dosyasındaki `@BeforeEach`, `@AfterEach` ve 2.000 ms yanıt süresi kontrolünü açıklayın.
3. `StudentApiRegressionTest.java` içindeki `getStudentById()` metodunu açın. GET yolunu, 200 durumunu ve `firstName` gibi alanları gösterin.
4. `createStudentAndReadBack()` metodunda istek gövdesini, 201 durumunu, `Location` başlığını, yeni kimliği ve sonraki GET çağrısını gösterin.
5. Terminalde `mvn clean test` çalıştırın. Raporu açıp toplam yürütüm ve hata sayılarını gerçek sonuç üzerinden anlatın. Örneğin tek bir testi çalıştırmak için şu komutu kullanabilirsiniz.

```shell
mvn "-Dtest=StudentApiRegressionTest#getStudentById" test
```

GitHub'daki **Actions** sekmesinde sürekli entegrasyon koşusu ve **Artifacts** bölümünde test raporları görülebilir.

## Kapsam

Servis gösterim amaçlıdır ve veriyi bellekte saklar. Her sunucu yeniden başlatıldığında iki sentetik başlangıç kaydı yüklenir. Gerçek öğrenci verisi, kimlik doğrulama, veritabanı, güncelleme ve silme işlemleri proje kapsamı dışındadır. Sınıf düzeyi 1–4 kuralı bu örnek API'nin sözleşmesidir.

## Kaynaklar

- [REST Assured resmî sitesi](https://rest-assured.io/)
- [REST Assured kullanım rehberi](https://github.com/rest-assured/rest-assured/wiki/Usage)
- [JUnit 5.11.4 kullanıcı rehberi](https://docs.junit.org/5.11.4/user-guide/)
- [Apache Maven başlangıç rehberi](https://maven.apache.org/guides/getting-started/maven-in-five-minutes.html)
- [Maven Surefire Plugin](https://maven.apache.org/surefire/maven-surefire-plugin/)
- [GitHub Actions - Maven ile Java oluşturma ve test etme](https://docs.github.com/actions/automating-builds-and-tests/building-and-testing-java-with-maven)
