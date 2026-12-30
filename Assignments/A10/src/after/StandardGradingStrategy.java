package after;

public class StandardGradingStrategy implements GradingStrategy {
    @Override
    public String calculateGrade(double marks) {
        return marks >= 50 ? "PASS" : "FAIL";
    }
}
