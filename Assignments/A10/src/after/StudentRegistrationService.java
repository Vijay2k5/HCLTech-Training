package after;

public class StudentRegistrationService {
    private final StudentValidator validator;
    private final StudentRepository repository;
    private final NotificationService notificationService;
    private final GradingStrategy gradingStrategy;

    public StudentRegistrationService(
            StudentValidator validator,
            StudentRepository repository,
            NotificationService notificationService,
            GradingStrategy gradingStrategy) {
        this.validator = validator;
        this.repository = repository;
        this.notificationService = notificationService;
        this.gradingStrategy = gradingStrategy;
    }

    public String register(Student student) {
        validator.validate(student);
        String grade = gradingStrategy.calculateGrade(student.marks());
        repository.save(student);
        notificationService.sendWelcomeEmail(student, grade);
        return grade;
    }
}
