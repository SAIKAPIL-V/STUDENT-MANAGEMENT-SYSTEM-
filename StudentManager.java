import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

public class StudentManager {
    private final ArrayList<Student> students = new ArrayList<>();
    private final HashMap<Integer, Student> studentsById = new HashMap<>();

    public StudentManager() {
    }

    public StudentManager(List<Student> initialStudents) {
        for (Student student : initialStudents) {
            addStudent(student);
        }
    }

    public void addStudent(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student cannot be null.");
        }
        if (studentsById.containsKey(student.getId())) {
            throw new IllegalArgumentException("A student with ID " + student.getId() + " already exists.");
        }
        students.add(student);
        studentsById.put(student.getId(), student);
    }

    public List<Student> getAllStudents() {
        return List.copyOf(students);
    }

    public Student findById(int id) {
        return studentsById.get(id);
    }

    public List<Student> searchByName(String query) {
        if (query == null || query.isBlank()) {
            throw new IllegalArgumentException("Search name cannot be empty.");
        }
        String normalizedQuery = query.trim().toLowerCase(Locale.ROOT);
        ArrayList<Student> matches = new ArrayList<>();
        for (Student student : students) {
            if (student.getName().toLowerCase(Locale.ROOT).contains(normalizedQuery)) {
                matches.add(student);
            }
        }
        return List.copyOf(matches);
    }

    public void updateStudent(int id, String name, int age, String course, double marks) {
        Student existing = studentsById.get(id);
        if (existing == null) {
            throw new IllegalArgumentException("No student found with ID " + id + ".");
        }
        Student updated = new Student(id, name, age, course, marks);
        int index = students.indexOf(existing);
        students.set(index, updated);
        studentsById.put(id, updated);
    }

    public boolean deleteStudent(int id) {
        Student removed = studentsById.remove(id);
        if (removed == null) {
            return false;
        }
        students.remove(removed);
        return true;
    }

    public List<Student> getStudentsSortedByMarks() {
        ArrayList<Student> sorted = new ArrayList<>(students);
        sorted.sort(Comparator.comparingDouble(Student::getMarks).reversed()
                .thenComparingInt(Student::getId));
        return List.copyOf(sorted);
    }

    public String generatePerformanceReport() {
        if (students.isEmpty()) {
            return "No student records available for a performance report.";
        }

        double totalMarks = 0;
        double highest = Double.NEGATIVE_INFINITY;
        double lowest = Double.POSITIVE_INFINITY;
        int passed = 0;
        for (Student student : students) {
            double marks = student.getMarks();
            totalMarks += marks;
            highest = Math.max(highest, marks);
            lowest = Math.min(lowest, marks);
            if (GradeCalculator.hasPassed(marks)) {
                passed++;
            }
        }

        return String.format(Locale.ROOT,
                "Academic Performance Report%n"
                        + "--------------------------%n"
                        + "Students: %d%n"
                        + "Class average: %.2f%%%n"
                        + "Highest marks: %.2f%%%n"
                        + "Lowest marks: %.2f%%%n"
                        + "Passed: %d | Failed: %d%n",
                students.size(), totalMarks / students.size(), highest, lowest,
                passed, students.size() - passed);
    }
}
