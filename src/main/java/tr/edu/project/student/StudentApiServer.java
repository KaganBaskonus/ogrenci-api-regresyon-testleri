package tr.edu.project.student;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Regression testlerinde kullanılan küçük, bellekte çalışan öğrenci servisi.
 * Yalnızca yerel ağ arayüzünde açılır. Her sunucu örneği kendi verisini tutar.
 */
public final class StudentApiServer implements AutoCloseable {
    private static final String STUDENTS_PATH = "/api/students";
    private final HttpServer httpServer;
    private final Map<Integer, Student> students = new LinkedHashMap<>();
    private final ObjectMapper mapper = JsonMapper.builder()
            .disable(MapperFeature.ALLOW_COERCION_OF_SCALARS)
            .disable(DeserializationFeature.ACCEPT_FLOAT_AS_INT)
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
            .build();
    private int nextId = 3;

    private StudentApiServer() throws IOException {
        students.put(1, new Student(1, "90000001", "Deniz", "Yılmaz", "Yazılım Mühendisliği", 2));
        students.put(2, new Student(2, "90000002", "Mert", "Kaya", "Bilgisayar Mühendisliği", 3));
        // 0, işletim sisteminin boş bir port seçmesini sağlar.
        httpServer = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        httpServer.createContext(STUDENTS_PATH, this::handle);
    }

    public static StudentApiServer start() throws IOException {
        StudentApiServer server = new StudentApiServer();
        server.httpServer.start();
        return server;
    }

    public int port() {
        return httpServer.getAddress().getPort();
    }

    private void handle(HttpExchange exchange) throws IOException {
        try {
            String path = exchange.getRequestURI().getPath();
            String method = exchange.getRequestMethod();

            if (path.equals(STUDENTS_PATH)) {
                switch (method) {
                    case "GET" -> sendJson(exchange, 200, new ArrayList<>(students.values()));
                    case "POST" -> createStudent(exchange);
                    default -> methodNotAllowed(exchange, "GET, POST");
                }
                return;
            }

            if (path.startsWith(STUDENTS_PATH + "/")) {
                if (method.equals("GET")) {
                    getStudent(exchange, path.substring(STUDENTS_PATH.length() + 1));
                } else {
                    methodNotAllowed(exchange, "GET");
                }
                return;
            }

            sendError(exchange, 404, "NOT_FOUND", "İstenen adres bulunamadı.");
        } finally {
            exchange.close();
        }
    }

    private void getStudent(HttpExchange exchange, String idText) throws IOException {
        int id;
        try {
            id = Integer.parseInt(idText);
            if (id < 1) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException exception) {
            sendError(exchange, 400, "INVALID_ID", "Öğrenci kimliği pozitif bir tam sayı olmalıdır.");
            return;
        }

        Student student = students.get(id);
        if (student == null) {
            sendError(exchange, 404, "STUDENT_NOT_FOUND", "Öğrenci bulunamadı.");
            return;
        }
        sendJson(exchange, 200, student);
    }

    private void createStudent(HttpExchange exchange) throws IOException {
        String contentType = exchange.getRequestHeaders().getFirst("Content-Type");
        if (contentType == null
                || !contentType.split(";", 2)[0].trim().toLowerCase(Locale.ROOT).equals("application/json")) {
            sendError(exchange, 415, "UNSUPPORTED_MEDIA_TYPE", "İstek application/json biçiminde olmalıdır.");
            return;
        }

        CreateStudentRequest request;
        try {
            request = mapper.readValue(exchange.getRequestBody(), CreateStudentRequest.class);
        } catch (JsonProcessingException exception) {
            sendError(exchange, 400, "INVALID_JSON", "İstek gövdesi geçerli bir öğrenci JSON nesnesi olmalıdır.");
            return;
        }

        String validationError = validate(request);
        if (validationError != null) {
            sendError(exchange, 400, "INVALID_STUDENT", validationError);
            return;
        }

        boolean duplicate = students.values().stream()
                .anyMatch(student -> student.studentNumber().equals(request.studentNumber()));
        if (duplicate) {
            sendError(exchange, 409, "DUPLICATE_STUDENT_NUMBER", "Bu öğrenci numarası zaten kayıtlı.");
            return;
        }

        Student student = new Student(
                nextId++,
                request.studentNumber(),
                request.firstName().trim(),
                request.lastName().trim(),
                request.department().trim(),
                request.classYear()
        );
        students.put(student.id(), student);
        exchange.getResponseHeaders().set("Location", STUDENTS_PATH + "/" + student.id());
        sendJson(exchange, 201, student);
    }

    private static String validate(CreateStudentRequest request) {
        if (request == null) {
            return "Öğrenci bilgileri zorunludur.";
        }
        if (request.studentNumber() == null || !request.studentNumber().matches("[0-9]{8}")) {
            return "Öğrenci numarası 8 rakamdan oluşmalıdır.";
        }
        if (request.firstName() == null || request.firstName().isBlank()) {
            return "Ad zorunludur.";
        }
        if (request.lastName() == null || request.lastName().isBlank()) {
            return "Soyad zorunludur.";
        }
        if (request.department() == null || request.department().isBlank()) {
            return "Bölüm zorunludur.";
        }
        if (request.classYear() == null || request.classYear() < 1 || request.classYear() > 4) {
            return "Sınıf düzeyi 1 ile 4 arasında olmalıdır.";
        }
        return null;
    }

    private void methodNotAllowed(HttpExchange exchange, String allowedMethods) throws IOException {
        exchange.getResponseHeaders().set("Allow", allowedMethods);
        sendError(exchange, 405, "METHOD_NOT_ALLOWED", "Bu HTTP metodu desteklenmiyor.");
    }

    private void sendError(HttpExchange exchange, int statusCode, String errorCode, String message)
            throws IOException {
        sendJson(exchange, statusCode, Map.of("errorCode", errorCode, "message", message));
    }

    private void sendJson(HttpExchange exchange, int statusCode, Object value) throws IOException {
        byte[] body = mapper.writeValueAsBytes(value);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(statusCode, body.length);
        exchange.getResponseBody().write(body);
    }

    @Override
    public void close() {
        httpServer.stop(0);
    }
}
