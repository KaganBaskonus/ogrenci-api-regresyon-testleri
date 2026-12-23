package tr.edu.project.student;

public record CreateStudentRequest(
        String studentNumber,
        String firstName,
        String lastName,
        String department,
        Integer classYear
) {
}
