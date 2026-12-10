import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class StudentAnalyticsApp {

    // Immutable Student representation using Java Record
    public record Student(
            int studentId,
            String studentName,
            String department,
            int semester,
            List<Double> subjectMarks // Expected 3 subjects
    ) {
        public Student {
            if (subjectMarks == null || subjectMarks.size() != 3) {
                throw new IllegalArgumentException("Exactly 3 subject marks are required.");
            }
            // Enforce deep immutability
            subjectMarks = List.copyOf(subjectMarks);
        }

        public double getTotalMarks() {
            return subjectMarks.stream()
                    .mapToDouble(Double::doubleValue)
                    .sum();
        }

        public double getPercentage() {
            return getTotalMarks() / subjectMarks.size();
        }

        @Override
        public String toString() {
            return String.format("ID: %-4d | Name: %-16s | Dept: %-6s | Sem: %d | Marks: %-18s | Total: %6.2f | Avg: %5.2f%%",
                    studentId, studentName, department, semester, subjectMarks, getTotalMarks(), getPercentage());
        }
    }

    public static void main(String[] args) {
        // 1. Immutable collection of 12 student records
        List<Student> students = List.of(
                new Student(101, "Arjun Kumar", "CSE", 6, List.of(88.0, 92.0, 85.0)),
                new Student(102, "Priya Sharma", "IT", 6, List.of(79.0, 81.0, 76.0)),
                new Student(103, "Rahul Verma", "ECE", 4, List.of(65.0, 70.0, 68.0)),
                new Student(104, "Sneha Reddy", "CSE", 6, List.of(95.0, 91.0, 94.0)),
                new Student(105, "Vikram Singh", "IT", 4, List.of(72.0, 69.0, 74.0)),
                new Student(106, "Ananya Nair", "ECE", 6, List.of(84.0, 88.0, 82.0)),
                new Student(107, "Karthik Raja", "MECH", 4, List.of(60.0, 64.0, 58.0)),
                new Student(108, "Divya Menon", "CSE", 4, List.of(81.0, 77.0, 80.0)),
                new Student(109, "Rohan Das", "IT", 6, List.of(90.0, 87.0, 89.0)),
                new Student(110, "Meera Iyer", "MECH", 6, List.of(76.0, 79.0, 75.0)),
                new Student(111, "Siddharth Nair", "ECE", 4, List.of(55.0, 62.0, 60.0)),
                new Student(112, "Nandini Rao", "CSE", 6, List.of(85.0, 83.0, 88.0))
        );

        // 2. Display all student details
        System.out.println("=== ALL STUDENT RECORDS ===");
        students.forEach(System.out::println);

        // 3. Filter students who scored more than 75% using Predicate and Streams
        Predicate<Student> distinctionPredicate = student -> student.getPercentage() > 75.0;
        List<Student> topPerformers = students.stream()
                .filter(distinctionPredicate)
                .toList();

        System.out.println("\n=== STUDENTS SCORING > 75% ===");
        topPerformers.forEach(System.out::println);

        // 4. Calculate overall average marks using mapToDouble() and average()
        double overallAverage = students.stream()
                .mapToDouble(Student::getPercentage)
                .average()
                .orElse(0.0);
        System.out.printf("\nOverall Batch Average Percentage: %.2f%%\n", overallAverage);

        // 5. Identify the student with the highest total marks
        Optional<Student> overallTopper = students.stream()
                .max(Comparator.comparingDouble(Student::getTotalMarks));

        System.out.println("\n=== OVERALL TOPPER ===");
        overallTopper.ifPresentOrElse(
                System.out::println,
                () -> System.out.println("No student records found.")
        );

        // 6. Group students based on their departments using Collectors.groupingBy()
        Map<String, List<Student>> studentsByDept = students.stream()
                .collect(Collectors.groupingBy(Student::department));

        System.out.println("\n=== STUDENTS GROUPED BY DEPARTMENT ===");
        studentsByDept.forEach((dept, deptStudents) -> {
            System.out.println("Department: " + dept + " (" + deptStudents.size() + " students)");
            deptStudents.forEach(s -> System.out.println("   -> " + s.studentName() + " (" + String.format("%.2f%%", s.getPercentage()) + ")"));
        });

        // 7. Sort students based on total marks (Descending) using Comparator
        List<Student> sortedLeaderboard = students.stream()
                .sorted(Comparator.comparingDouble(Student::getTotalMarks).reversed())
                .toList();

        System.out.println("\n=== RANKED LEADERBOARD (BY TOTAL MARKS) ===");
        sortedLeaderboard.forEach(System.out::println);

        // 8. Use Optional to handle cases where a student record is unavailable
        System.out.println("\n=== OPTIONAL STUDENT LOOKUP ===");
        findStudentById(students, 104).ifPresentOrElse(
                s -> System.out.println("Found: " + s.studentName() + " - " + s.department()),
                () -> System.out.println("Student ID 104 not found.")
        );
        findStudentById(students, 999).ifPresentOrElse(
                s -> System.out.println("Found: " + s.studentName()),
                () -> System.out.println("Student ID 999 not found (Handled safely via Optional).")
        );

        // 9. Asynchronous Department-Wise Performance Report using CompletableFuture
        System.out.println("\n=== INITIATING ASYNC REPORT GENERATION ===");
        CompletableFuture<String> reportFuture = CompletableFuture.supplyAsync(() -> generateDepartmentReport(students));

        try {
            // Retrieve and print the asynchronously generated report
            String report = reportFuture.get();
            System.out.println(report);
        } catch (InterruptedException | ExecutionException e) {
            Thread.currentThread().interrupt();
            System.err.println("Error generating asynchronous report: " + e.getMessage());
        }
    }

    private static Optional<Student> findStudentById(List<Student> students, int id) {
        return students.stream()
                .filter(s -> s.studentId() == id)
                .findFirst();
    }

    private static String generateDepartmentReport(List<Student> students) {
        StringBuilder sb = new StringBuilder();
        sb.append("\n====================================================================\n");
        sb.append("              DEPARTMENT-WISE PERFORMANCE ANALYTICS REPORT          \n");
        sb.append("====================================================================\n");

        Map<String, DoubleSummaryStatistics> deptStats = students.stream()
                .collect(Collectors.groupingBy(
                        Student::department,
                        Collectors.summarizingDouble(Student::getPercentage)
                ));

        Map<String, Optional<Student>> deptToppers = students.stream()
                .collect(Collectors.groupingBy(
                        Student::department,
                        Collectors.maxBy(Comparator.comparingDouble(Student::getTotalMarks))
                ));

        deptStats.forEach((dept, stats) -> {
            String topperName = deptToppers.get(dept)
                    .map(s -> s.studentName() + " (" + String.format("%.2f%%", s.getPercentage()) + ")")
                    .orElse("N/A");

            sb.append(String.format("Department : %-6s | Count: %-2d | Avg: %5.2f%% | Min: %5.2f%% | Max: %5.2f%% | Topper: %s\n",
                    dept, stats.getCount(), stats.getAverage(), stats.getMin(), stats.getMax(), topperName));
        });

        sb.append("====================================================================\n");
        return sb.toString();
    }
}