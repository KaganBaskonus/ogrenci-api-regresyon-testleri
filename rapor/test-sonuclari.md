# Regresyon testi çalıştırma raporu

**Çalıştırma zamanı:** 23 Aralık 2026, 16.27.48 (UTC+03.00)

**Ortam:** Windows 11, amd64

**Java:** Microsoft OpenJDK 17.0.21.1

**Maven:** Apache Maven 3.9.11

**Test sınıfı:** `tr.edu.project.student.StudentApiRegressionTest`

## Uygulanan komut

```shell
mvn --batch-mode clean test
```

Yerel çalıştırmada proje POM dosyası ayrıca `-f` ile seçildi ve bağımlılık önbelleği `-Dmaven.repo.local` ile proje çalışma alanına yönlendirildi. Testler, JUnit tarafından başlatılan yerel öğrenci API'sine gerçek HTTP istekleri gönderdi.

## Gerçek sonuç

| Ölçüt | Sonuç |
|---|---:|
| Test yürütümü | 16 |
| Başarılı test | 16 |
| Başarısız doğrulama | 0 |
| Test hatası | 0 |
| Atlanan test | 0 |
| HTTP çağrısı | 18 |
| Test sınıfının toplam süresi | 11,71 saniye |
| Maven toplam çalışma süresi | 22,648 saniye |

18 HTTP çağrısının tümünde HTTP durum kodu, beklenen JSON gövde değerleri, JSON içerik türü ve 2.000 ms'den kısa yanıt süresi doğrulandı. TC-05 ve TC-06 iki HTTP çağrısı içerir. Test sınıfı toplam çalışma süresi, sunucu ve test hazırlığı ile JUnit yürütümünü de içerir. Her çağrının kesin yanıt süresi bu raporda ayrıca ölçüm değeri olarak saklanmadı.

## Maven çıktısından alıntı

```text
[INFO] Running tr.edu.project.student.StudentApiRegressionTest
[INFO] Tests run: 16, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 11.71 s -- in tr.edu.project.student.StudentApiRegressionTest
[INFO]
[INFO] Results:
[INFO]
[INFO] Tests run: 16, Failures: 0, Errors: 0, Skipped: 0
[INFO]
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
[INFO] Total time:  22.648 s
[INFO] Finished at: 2026-12-23T16:27:48+03:00
```

## Doğrulama kapsamı

| Test metodu | Yürütüm | Sonuç |
|---|---:|---|
| `getStudentsReturnsSeededList` | 1 | Başarılı |
| `getStudentById` | 1 | Başarılı |
| `getUnknownStudentReturns404` | 1 | Başarılı |
| `getInvalidStudentIdReturns400` | 1 | Başarılı |
| `createStudentAndReadBack` | 1 | Başarılı |
| `createDuplicateStudentReturns409` | 1 | Başarılı |
| `createStudentWithMalformedJsonReturns400` | 1 | Başarılı |
| `createStudentWithInvalidFieldsReturns400` | 4 | Başarılı |
| `createStudentWithBoundaryClassYear` | 2 | Başarılı |
| `createStudentWithOutOfRangeClassYearReturns400` | 2 | Başarılı |
| `createStudentWithUnsupportedContentTypeReturns415` | 1 | Başarılı |

### Ortam uyumluluğu

İlk koşuda Türkçe JVM yerel ayarına bağlı REST Assured 5.x sorunu nedeniyle iki GET hata senaryosu, yanıt doğrulamasından önce araç hatası üretti. Maven Surefire test JVM'i `en/US` ve UTF-8 olarak ayarlandı. Bu değişiklikten sonra 400 ve 404 denetimleri korunarak test sınıfının tamamı başarıyla yeniden çalıştırıldı. İlgili sorun kaydı: [REST Assured #1534](https://github.com/rest-assured/rest-assured/issues/1534).

Bu rapor, yukarıdaki gerçek çalıştırmanın sonuç özetidir. Kullanıcının kendi ortamında `mvn clean test` çalıştırmasıyla Maven Surefire kaynak raporları yeniden üretilir.

- `target/surefire-reports/tr.edu.project.student.StudentApiRegressionTest.txt`
- `target/surefire-reports/TEST-tr.edu.project.student.StudentApiRegressionTest.xml`

## İkinci koşu (çevrimdışı doğrulama)

23 Aralık 2026 saat 16.30.02 (UTC+03.00) itibarıyla aynı çalışma alanında `mvn -o clean test` (yerel bağımlılık önbelleği yönlendirmesiyle) yeniden çalıştırıldı. Sonuç yine 16 başarılı test, 0 başarısız doğrulama, 0 hata ve 0 atlama oldu. Test sınıfının süresi 10,08 saniye, Maven toplam süresi 19,598 saniye olarak raporlandı. Derleme `BUILD SUCCESS` ile tamamlandı. Bu koşu, önceden indirilen bağımlılıklarla yerel demo sırasında dış ağa gerek kalmadığını doğruladı.
