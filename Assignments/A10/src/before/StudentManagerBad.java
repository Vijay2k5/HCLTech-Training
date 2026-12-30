package before;

// VIOLATION: This single class handles validation, persistence, and email notifications.
// Any change to email format, DB schema, or validation rules forces edits to this same class.
public class StudentManagerBad {
    public void registerStudent(String name, double marks) {
        // Responsibility 1: Validation
        if (name == null || name.isBlank() || marks < 0 || marks > 100) {
            throw new IllegalArgumentException("Invalid student data");
        }
        // Responsibility 2: Database persistence
        System.out.println("[DB] Inserting student into table: " + name);
        // Responsibility 3: Email notification
        System.out.println("[EMAIL] Sending welcome email to: " + name);
    }
}
