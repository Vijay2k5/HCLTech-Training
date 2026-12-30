package after;

public class HonorsGradingStrategy implements GradingStrategy {
    @Override
    public String calculateGrade(double marks) {
        if (marks >= 85)
            return "DISTINCTION";
        if (marks >= 60)
            return "FIRST CLASS";
        if (marks >= 50)
            return "PASS";
        return "FAIL";
    }
}
