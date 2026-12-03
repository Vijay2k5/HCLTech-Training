import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Optional;

public class ModernJavaStudentReport {

    public record Student(int id, String name, double marks) {}

    public static void main(String[] args) {
        List<Student> students = List.of(
            new Student(101, "Aarav Sharma", 92.5),
            new Student(102, "Diya Nair", 78.0),
            new Student(103, "Karthik Raja", 50.0),
            new Student(104, "Meera Iyer", 49.9),
            new Student(105, "Rohan Verma", 85.0),
            new Student(106, "Sneha Pillai", 64.0),
            new Student(107, "Vikram Das", 33.0),
            new Student(108, "Ananya Menon", 100.0),
            new Student(109, "Pranav Kulkarni", 0.0),
            new Student(110, "Kavya Krishnan", 71.5)
        );

        // 1. Stream pipeline: passed count, highest mark, and average mark
        long passedCount = students.stream()
                .filter(s -> s.marks() >= 50.0)
                .count();

        DoubleSummaryStatistics stats = students.stream()
                .mapToDouble(Student::marks)
                .summaryStatistics();

        // 3. Text-block based report (Java 15+)
        String report = """
                =============================================
                         STUDENT PERFORMANCE SUMMARY
                =============================================
                Total Students Evaluated : %d
                Passed Students (>= 50)  : %d
                Highest Mark             : %.2f
                Average Mark             : %.2f
                =============================================
                """.formatted(
                    students.size(),
                    passedCount,
                    stats.getMax(),
                    stats.getAverage()
                );

        System.out.println(report);

        // Individual Grade Breakdown using switch expression
        System.out.println("=== GRADE BREAKDOWN ===");
        students.forEach(s -> System.out.printf(
            "ID: %d | %-16s | Marks: %5.1f | Grade: %s%n",
            s.id(), s.name(), s.marks(), mapMarksToGrade(s.marks())
        ));

        // 2. Optional to safely handle student search (valid & missing IDs)
        System.out.println("\n=== OPTIONAL STUDENT SEARCH ===");
        printSearchOutcome(findStudentById(students, 101), 101);
        printSearchOutcome(findStudentById(students, 999), 999);
    }

    // 2. Safe lookup returning Optional<Student>
    public static Optional<Student> findStudentById(List<Student> students, int id) {
        return students.stream()
                .filter(s -> s.id() == id)
                .findFirst();
    }

    private static void printSearchOutcome(Optional<Student> result, int searchedId) {
        String output = result
                .map(s -> String.format("Match Found -> %s (Marks: %.1f, Grade: %s)",
                        s.name(), s.marks(), mapMarksToGrade(s.marks())))
                .orElse("No student found with ID: " + searchedId);
        System.out.println(output);
    }

    // 3. Switch expression mapping marks to letter grades (Java 14+)
    public static String mapMarksToGrade(double marks) {
        int gradeBucket = (int) marks / 10;
        return switch (gradeBucket) {
            case 10, 9 -> "A+";
            case 8     -> "A";
            case 7     -> "B";
            case 6     -> "C";
            case 5     -> "D";
            default    -> "F";
        };
    }
}
