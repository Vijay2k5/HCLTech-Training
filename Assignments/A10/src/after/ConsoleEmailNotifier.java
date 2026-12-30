package after;

public class ConsoleEmailNotifier implements NotificationService {
    @Override
    public void sendWelcomeEmail(Student student, String grade) {
        System.out.println("[EMAIL] Welcome " + student.name() + "! Your calculated grade is: " + grade);
    }
}
