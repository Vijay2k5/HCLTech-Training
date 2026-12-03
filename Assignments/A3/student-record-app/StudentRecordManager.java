import java.util.*;
import java.util.function.*;
import java.util.stream.Collectors;

public class StudentRecordManager {

    public record Student(int id, String name, double marks) {
        public Student {
            if (marks < 0 || marks > 100) {
                throw new IllegalArgumentException("Invalid marks for " + name + ": " + marks);
            }
        }
    }

    public static void main(String[] args) {
        // students records
        List<Student> students = List.of(
            new Student(101, "Aarav Sharma", 92.5),
            new Student(102, "Diya Nair", 78.0),
            new Student(103, "Karthik Raja", 50.0),   // Boundary pass case
            new Student(104, "Meera Iyer", 49.5),     // Boundary fail case
            new Student(105, "Rohan Verma", 85.0),
            new Student(106, "Sneha Pillai", 64.0),
            new Student(107, "Vikram Das", 33.0),
            new Student(108, "Ananya Menon", 100.0),  // Boundary max marks
            new Student(109, "Pranav Kulkarni", 0.0), // Boundary min marks
            new Student(110, "Kavya Krishnan", 71.5)
        );

        Predicate<Student> isPassed = s -> s.marks() >= 50.0;
        Function<Student, String> formatStudent = s ->
            String.format("ID: %d | %-16s | Marks: %5.1f | Grade: %s",
                s.id(), s.name(), s.marks(), calculateGrade(s.marks()));
        Consumer<String> printLine = System.out::println;

        System.out.println("=== PASSED STUDENTS (Marks >= 50) ===");
        students.stream()
                .filter(isPassed)
                .map(formatStudent)
                .forEach(printLine);

        long passedCount = students.stream()
                .filter(isPassed)
                .count();

        DoubleSummaryStatistics stats = students.stream()
                .mapToDouble(Student::marks)
                .summaryStatistics();

        // report text
        String summaryReport = """
                
                =========================================
                       CLASS PERFORMANCE REPORT
                =========================================
                Total Students   : %d
                Passed Students  : %d
                Highest Mark     : %.2f
                Average Mark     : %.2f
                =========================================
                """.formatted(students.size(), passedCount, stats.getMax(), stats.getAverage());

        System.out.println(summaryReport);

        // safety handle
        System.out.println("=== STUDENT SEARCH TESTS ===");
        displaySearchResult(findStudentById(students, 105), 105);
        displaySearchResult(findStudentById(students, 999), 999); // Missing record test

        // input boundary test
        System.out.println("\n=== INVALID INPUT TEST ===");
        try {
            new Student(111, "Test Invalid", 105.0);
        } catch (IllegalArgumentException e) {
            System.out.println("Caught expected validation error: " + e.getMessage());
        }
    }

    public static Optional<Student> findStudentById(List<Student> students, int searchId) {
        return students.stream()
                .filter(s -> s.id() == searchId)
                .findFirst();
    }

    private static void displaySearchResult(Optional<Student> studentOpt, int id) {
        String message = studentOpt
                .map(s -> "Found -> " + s.name() + " (Marks: " + s.marks() + ", Grade: " + calculateGrade(s.marks()) + ")")
                .orElse("Student with ID " + id + " not found.");
        System.out.println(message);
    }

    // marks to grade
    public static String calculateGrade(double marks) {
        int bucket = (int) marks / 10;
        return switch (bucket) {
            case 10, 9 -> "A+";
            case 8     -> "A";
            case 7     -> "B";
            case 6     -> "C";
            case 5     -> "D";
            default    -> "F";
        };
    }
}