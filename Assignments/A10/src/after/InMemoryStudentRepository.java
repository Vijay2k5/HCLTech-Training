package after;

public class InMemoryStudentRepository implements StudentRepository {
    @Override
    public void save(Student student) {
        System.out.println("[REPOSITORY] Saved student: " + student.name() + " (marks=" + student.marks() + ")");
    }
}
