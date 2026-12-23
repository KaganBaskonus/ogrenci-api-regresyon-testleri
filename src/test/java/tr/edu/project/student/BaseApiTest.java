package tr.edu.project.student;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.config.LogConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import static org.hamcrest.Matchers.lessThan;

abstract class BaseApiTest {
    protected static final String STUDENTS_PATH = "/api/students";
    protected static final long MAX_RESPONSE_TIME_MS = 2_000L;
    protected RequestSpecification requestSpec;
    protected ResponseSpecification jsonResponseSpec;
    private StudentApiServer server;

    @BeforeEach
    void startApi() throws IOException {
        server = StudentApiServer.start();

        requestSpec = new RequestSpecBuilder()
                .setBaseUri("http://127.0.0.1")
                .setPort(server.port())
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .setConfig(RestAssuredConfig.config().logConfig(
                        LogConfig.logConfig().enableLoggingOfRequestAndResponseIfValidationFails()
                ))
                .build();

        // Bütün çağrılar aynı içerik türü ve süre beklentisine göre denetlenir.
        jsonResponseSpec = new ResponseSpecBuilder()
                .expectContentType(ContentType.JSON)
                .expectResponseTime(lessThan(MAX_RESPONSE_TIME_MS), TimeUnit.MILLISECONDS)
                .build();
    }

    @AfterEach
    void stopApi() {
        if (server != null) {
            server.close();
        }
    }
}
