package after;

public class SolidDemoApp {
    public static void main(String[] args) {
        StudentValidator validator = new StudentValidator();
        StudentRepository repository = new InMemoryStudentRepository();
        NotificationService notifier = new ConsoleEmailNotifier();

        System.out.println("=== Strategy 1: Standard Grading ===");
        StudentRegistrationService standardService = new StudentRegistrationService(
                validator, repository, notifier, new StandardGradingStrategy());
        standardService.register(new Student("Aarav Sharma", 78.0));

        System.out.println("\n=== Strategy 2: Honors Grading ===");
        StudentRegistrationService honorsService = new StudentRegistrationService(
                validator, repository, notifier, new HonorsGradingStrategy());
        honorsService.register(new Student("Diya Nair", 88.5));
    }
}
