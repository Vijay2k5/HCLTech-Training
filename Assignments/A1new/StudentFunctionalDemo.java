import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

public class StudentFunctionalDemo {

    // 1. Student record with validation for boundary/invalid input testing
    public record Student(int id, String name, double marks) {
        public Student {
            if (marks < 0.0 || marks > 100.0) {
                throw new IllegalArgumentException(
                    "Invalid marks (" + marks + ") for student: " + name
                );
            }
        }
    }

    public static void main(String[] args) {
        // 1. Store at least 10 students in an immutable List collection
        List<Student> students = List.of(
            new Student(101, "Aarav Sharma", 92.5),
            new Student(102, "Diya Nair", 78.0),
            new Student(103, "Karthik Raja", 50.0),    // Boundary: exact pass mark
            new Student(104, "Meera Iyer", 49.9),      // Boundary: just below pass mark
            new Student(105, "Rohan Verma", 85.0),
            new Student(106, "Sneha Pillai", 64.0),
            new Student(107, "Vikram Das", 33.0),
            new Student(108, "Ananya Menon", 100.0),   // Boundary: maximum mark
            new Student(109, "Pranav Kulkarni", 0.0),  // Boundary: minimum mark
            new Student(110, "Kavya Krishnan", 71.5)
        );

        // 2. Functional Interfaces: Predicate, Function, and Consumer
        Predicate<Student> scored50OrAbove = student -> student.marks() >= 50.0;

        Function<Student, String> toDisplayString = student ->
            String.format("ID: %-4d | Name: %-16s | Marks: %5.1f | Status: PASS",
                student.id(), student.name(), student.marks());

        Consumer<String> printResult = System.out::println;

        System.out.println("=== STUDENTS SCORING 50 OR ABOVE ===");
        students.stream()
                .filter(scored50OrAbove)
                .map(toDisplayString)
                .forEach(printResult);

        // Invalid-input test case
        System.out.println("\n=== INVALID INPUT BOUNDARY TEST ===");
        try {
            new Student(111, "Invalid Record", -5.0);
        } catch (IllegalArgumentException ex) {
            System.out.println("Validation caught: " + ex.getMessage());
        }
    }
}
