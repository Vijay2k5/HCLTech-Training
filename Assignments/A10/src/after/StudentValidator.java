package after;

public class StudentValidator {
    public void validate(Student student) {
        if (student == null || student.name() == null || student.name().isBlank()) {
            throw new IllegalArgumentException("Student name cannot be blank");
        }
        if (student.marks() < 0 || student.marks() > 100) {
            throw new IllegalArgumentException("Marks must be between 0 and 100");
        }
    }
}
