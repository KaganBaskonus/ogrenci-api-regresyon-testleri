package tr.edu.project.student;

import io.restassured.http.ContentType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;

@DisplayName("Öğrenci API otomatik regresyon testleri")
class StudentApiRegressionTest extends BaseApiTest {

    @Test
    @DisplayName("GET - Başlangıçtaki öğrenci listesini döndürür")
    void getStudentsReturnsSeededList() {
        given()
                .spec(requestSpec)
        .when()
                .get(STUDENTS_PATH)
        .then()
                .spec(jsonResponseSpec)
                .statusCode(200)
                .body("size()", is(2))
                .body("id", contains(1, 2))
                .body("studentNumber", contains("90000001", "90000002"));
    }

    @Test
    @DisplayName("GET - Var olan öğrencinin tüm alanlarını döndürür")
    void getStudentById() {
        given()
                .spec(requestSpec)
                .pathParam("id", 1)
        .when()
                .get(STUDENTS_PATH + "/{id}")
        .then()
                .spec(jsonResponseSpec)
                .statusCode(200)
                .body("id", equalTo(1))
                .body("studentNumber", equalTo("90000001"))
                .body("firstName", equalTo("Deniz"))
                .body("lastName", equalTo("Yılmaz"))
                .body("department", equalTo("Yazılım Mühendisliği"))
                .body("classYear", equalTo(2));
    }

    @Test
    @DisplayName("GET - Olmayan öğrenci için 404 döndürür")
    void getUnknownStudentReturns404() {
        given()
                .spec(requestSpec)
                .pathParam("id", 999)
        .when()
                .get(STUDENTS_PATH + "/{id}")
        .then()
                .spec(jsonResponseSpec)
                .statusCode(404)
                .body("errorCode", equalTo("STUDENT_NOT_FOUND"))
                .body("message", equalTo("Öğrenci bulunamadı."));
    }

    @Test
    @DisplayName("GET - Geçersiz kimlik için 400 döndürür")
    void getInvalidStudentIdReturns400() {
        given()
                .spec(requestSpec)
                .pathParam("id", "abc")
        .when()
                .get(STUDENTS_PATH + "/{id}")
        .then()
                .spec(jsonResponseSpec)
                .statusCode(400)
                .body("errorCode", equalTo("INVALID_ID"))
                .body("message", equalTo("Öğrenci kimliği pozitif bir tam sayı olmalıdır."));
    }

    @Test
    @DisplayName("POST - Öğrenciyi oluşturur ve GET ile kaydı doğrular")
    void createStudentAndReadBack() {
        Map<String, Object> payload = validStudent(1);

        int id = given()
                .spec(requestSpec)
                .body(payload)
        .when()
                .post(STUDENTS_PATH)
        .then()
                .spec(jsonResponseSpec)
                .statusCode(201)
                .header("Location", equalTo("/api/students/3"))
                .body("id", equalTo(3))
                .body("studentNumber", equalTo("90000003"))
                .body("firstName", equalTo("Ece"))
                .body("lastName", equalTo("Aksoy"))
                .body("department", equalTo("Bilgisayar Programcılığı"))
                .body("classYear", equalTo(1))
                .extract().path("id");

        given()
                .spec(requestSpec)
                .pathParam("id", id)
        .when()
                .get(STUDENTS_PATH + "/{id}")
        .then()
                .spec(jsonResponseSpec)
                .statusCode(200)
                .body("id", equalTo(id))
                .body("studentNumber", equalTo("90000003"))
                .body("firstName", equalTo("Ece"))
                .body("lastName", equalTo("Aksoy"))
                .body("department", equalTo("Bilgisayar Programcılığı"))
                .body("classYear", equalTo(1));
    }

    @Test
    @DisplayName("POST - Tekrarlanan öğrenci numarasını reddeder")
    void createDuplicateStudentReturns409() {
        Map<String, Object> payload = withField("studentNumber", "90000001");

        given()
                .spec(requestSpec)
                .body(payload)
        .when()
                .post(STUDENTS_PATH)
        .then()
                .spec(jsonResponseSpec)
                .statusCode(409)
                .body("errorCode", equalTo("DUPLICATE_STUDENT_NUMBER"))
                .body("message", equalTo("Bu öğrenci numarası zaten kayıtlı."));

        // Başarısız kayıt mevcut öğrenci listesini değiştirmemelidir.
        given()
                .spec(requestSpec)
        .when()
                .get(STUDENTS_PATH)
        .then()
                .spec(jsonResponseSpec)
                .statusCode(200)
                .body("size()", is(2))
                .body("studentNumber", contains("90000001", "90000002"));
    }

    @Test
    @DisplayName("POST - Bozuk JSON için 400 döndürür")
    void createStudentWithMalformedJsonReturns400() {
        given()
                .spec(requestSpec)
                .body("{\"firstName\":")
        .when()
                .post(STUDENTS_PATH)
        .then()
                .spec(jsonResponseSpec)
                .statusCode(400)
                .body("errorCode", equalTo("INVALID_JSON"))
                .body("message", equalTo("İstek gövdesi geçerli bir öğrenci JSON nesnesi olmalıdır."));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidStudentBodies")
    @DisplayName("POST - Zorunlu alanları doğrular")
    void createStudentWithInvalidFieldsReturns400(
            String scenario, Map<String, Object> payload, String expectedMessage
    ) {
        given()
                .spec(requestSpec)
                .body(payload)
        .when()
                .post(STUDENTS_PATH)
        .then()
                .spec(jsonResponseSpec)
                .statusCode(400)
                .body("errorCode", equalTo("INVALID_STUDENT"))
                .body("message", equalTo(expectedMessage));
    }

    @ParameterizedTest(name = "Sınıf düzeyi = {0}")
    @ValueSource(ints = {1, 4})
    @DisplayName("POST - Sınıf düzeyinin geçerli sınır değerlerini kabul eder")
    void createStudentWithBoundaryClassYear(int classYear) {
        given()
                .spec(requestSpec)
                .body(validStudent(classYear))
        .when()
                .post(STUDENTS_PATH)
        .then()
                .spec(jsonResponseSpec)
                .statusCode(201)
                .body("id", equalTo(3))
                .body("studentNumber", equalTo("90000003"))
                .body("classYear", equalTo(classYear));
    }

    @ParameterizedTest(name = "Sınıf düzeyi = {0}")
    @ValueSource(ints = {0, 5})
    @DisplayName("POST - Sınıf düzeyinin sınırı dışındaki değerleri reddeder")
    void createStudentWithOutOfRangeClassYearReturns400(int classYear) {
        given()
                .spec(requestSpec)
                .body(validStudent(classYear))
        .when()
                .post(STUDENTS_PATH)
        .then()
                .spec(jsonResponseSpec)
                .statusCode(400)
                .body("errorCode", equalTo("INVALID_STUDENT"))
                .body("message", equalTo("Sınıf düzeyi 1 ile 4 arasında olmalıdır."));
    }

    @Test
    @DisplayName("POST - JSON dışındaki içerik türünü reddeder")
    void createStudentWithUnsupportedContentTypeReturns415() {
        given()
                .spec(requestSpec)
                .contentType(ContentType.TEXT)
                .body("plain text")
        .when()
                .post(STUDENTS_PATH)
        .then()
                .spec(jsonResponseSpec)
                .statusCode(415)
                .body("errorCode", equalTo("UNSUPPORTED_MEDIA_TYPE"))
                .body("message", equalTo("İstek application/json biçiminde olmalıdır."));
    }

    private static Stream<Arguments> invalidStudentBodies() {
        Map<String, Object> missingDepartment = new HashMap<>(validStudent(1));
        missingDepartment.remove("department");

        return Stream.of(
                Arguments.of("Öğrenci numarası 8 rakam değil",
                        withField("studentNumber", "ABC123"), "Öğrenci numarası 8 rakamdan oluşmalıdır."),
                Arguments.of("Ad boş",
                        withField("firstName", ""), "Ad zorunludur."),
                Arguments.of("Soyad yalnızca boşluk",
                        withField("lastName", " "), "Soyad zorunludur."),
                Arguments.of("Bölüm alanı eksik", missingDepartment, "Bölüm zorunludur.")
        );
    }

    private static Map<String, Object> withField(String field, Object value) {
        Map<String, Object> payload = new HashMap<>(validStudent(1));
        payload.put(field, value);
        return payload;
    }

    private static Map<String, Object> validStudent(int classYear) {
        return Map.of(
                "studentNumber", "90000003",
                "firstName", "Ece",
                "lastName", "Aksoy",
                "department", "Bilgisayar Programcılığı",
                "classYear", classYear
        );
    }
}
