# Sunum ve canlı demo rehberi

**Kağan Başkonuş | Kapadokya Üniversitesi | Bilgi Güvenliği Teknolojisi**

## 8 dakikalık akış

| Süre | İçerik |
| --- | --- |
| 0:00–1:15 | Yazılım testi ve regresyon testinin amacı |
| 1:15–2:30 | Yapay zekânın senaryo üretimi ve test taslağına katkısı |
| 2:30–4:00 | Projenin mimarisi, GET ve POST sözleşmesi, test kapsamı |
| 4:00–5:00 | Kod üzerinden Given–When–Then doğrulama zinciri |
| 5:00–7:30 | Canlı test çalıştırma ve Surefire sonucunu gösterme |
| 7:30–8:00 | Sonuç, sınırlamalar ve GitHub deposu |

## Canlı gösterim

1. GitHub deposundaki `README.md` ile proje kapsamını kısaca göster.
2. `pom.xml` dosyasını aç. JUnit 5 ve REST Assured bağımlılıklarını, Java 17 ayarını ve Surefire eklentisini göster.
3. `src/main/java/tr/edu/project/student/StudentApiServer.java` dosyasında `/api/students` uç noktasını ve örnek öğrenci kayıtlarını göster.
4. `src/test/java/tr/edu/project/student/StudentApiRegressionTest.java` içindeki `getStudentById()` GET örneğini aç. URL, beklenen HTTP 200, JSON alanları ve süre kontrolünü açıkla.
5. Aynı sınıftaki `createStudentAndReadBack()` POST örneğini aç. JSON request body, beklenen HTTP 201, dönen öğrenci alanları ve süre kontrolünü göster. Yeni kaydın GET ile yeniden doğrulanmasına dikkat çek.
6. Negatif bir senaryo göster. Örneğin mevcut olmayan öğrenci kimliğine 404 dönmesi veya mevcut numarayla tekrar kayıt isteğine 409 dönmesi.
7. Projenin kök dizininde aşağıdaki komutu çalıştır:

    ```sh
    mvn clean test
    ```

8. Terminal sonucunda test sayısını, hata/başarısızlık sayılarını ve `BUILD SUCCESS` satırını göster. Ayrıntılar için `target/surefire-reports/` klasörünü aç. Doğrulanmış yerel koşuda 16 test geçti, başarısızlık/hata/atlama sayıları sıfırdı. İki senaryoda ek GET doğrulaması olduğu için toplam 18 HTTP çağrısında ortak süre eşiği de geçti.

## Öğretmenin sorabileceği sorular

**Regresyon testi nedir?**

Bir değişikliğin, daha önce doğru çalışan işlevleri bozup bozmadığını tekrar test etmektir. Aynı otomatik senaryoları her değişiklikten sonra çalıştırabiliriz.

**REST Assured ve JUnit arasındaki fark nedir?**

REST Assured, HTTP isteğini gönderir ve yanıtı doğrular. JUnit testleri düzenler, test öncesi ve sonrası işlemleri yönetir, başarılı veya başarısız sonucu belirler.

**Given–When–Then yapısı neyi ifade eder?**

Given bölümünde istek, parametre ve veri hazırlanır. When bölümünde çağrı yapılır. Then bölümünde durum kodu, gövde ve süre kontrol edilir.

**Neden GET için 200, başarılı POST için 201 bekleniyor?**

200 isteğin başarıyla sonuçlandığını, 201 yeni kaynağın oluşturulduğunu gösterir. 400 geçersiz girdiyi, 404 bulunamayan kaynağı, 409 ise mevcut verilerle çakışmayı ifade eder.

**200 dönmesi tek başına yeterli mi?**

Hayır. Yanıt başarı koduna sahip olsa bile yanlış öğrenci veya eksik JSON alanları dönebilir. Bu nedenle beklenen alan değerleri de kontrol edilir.

**Yanıt süresi kodda nerede?**

`BaseApiTest.java` içindeki ortak yanıt özelliği `expectResponseTime(lessThan(MAX_RESPONSE_TIME_MS), TimeUnit.MILLISECONDS)` ile 2.000 ms eşiğini doğrular. Testlerde `.spec(jsonResponseSpec)` bu kontrolü uygular. Bu tek çağrı ölçümüdür. Yük ve performans testi daha kapsamlı bir çalışma gerektirir.

**Testler neden ayrı veri kullanıyor?**

Her test taze bir yerel servis örneğiyle çalışır. POST ile kayıt eklenmesi başka testlerin beklediği başlangıç durumunu değiştirmez. Böylece testleri sıra bağımlılığı olmadan yeniden çalıştırabiliriz.

**Yapay zekâ nasıl kullanıldı?**

Yapay zekâ destekli tasarımla örnek senaryolar, sınır durumları ve test kodu geliştirildi. Beklentiler servis sözleşmesine göre incelendi ve proje gerçek Maven test çalıştırmasıyla doğrulandı. Yapay zekâ önerileri kontrol edilmeden doğru kabul edilmemelidir.

**Bu projenin sınırı nedir?**

Servis yerel ve bellek içi bir örnektir. Kalıcı veritabanı, gerçek kullanıcı verileri, kimlik doğrulama ve yük testi kapsam dışında kalır. Amaç otomatik API regresyon yöntemini açık ve tekrarlanabilir biçimde göstermektir.

## Teslim bağlantısı

https://github.com/KaganBaskonus/ogrenci-api-regresyon-testleri
