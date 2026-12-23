package tr.edu.project.student;

public record Student(
        int id,
        String studentNumber,
        String firstName,
        String lastName,
        String department,
        int classYear
) {
}
