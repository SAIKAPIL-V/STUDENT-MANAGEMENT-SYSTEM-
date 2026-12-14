import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class StudentManagerTest {
    public static void main(String[] args) throws IOException {
        testStudentManagementOperations();
        testValidationAndGrades();
        testFilePersistence();
        System.out.println("All Student Management System tests passed.");
    }

    private static void testStudentManagementOperations() {
        StudentManager manager = new StudentManager();
        manager.addStudent(new Student(1, "Alex Morgan", 20, "Computer Science", 88.5));
        manager.addStudent(new Student(2, "Alex Kim", 19, "Mathematics", 96));

        check(manager.getAllStudents().size() == 2, "Adding students");
        check(manager.findById(1).getName().equals("Alex Morgan"), "Search by ID");
        check(manager.searchByName("alex").size() == 2, "Case-insensitive name search");
        check(manager.getStudentsSortedByMarks().get(0).getId() == 2, "Sort by marks descending");

        manager.updateStudent(1, "Alex Morgan", 21, "Physics", 75);
        check(manager.findById(1).getCourse().equals("Physics"), "Update student");
        check(manager.findById(1).getMarks() == 75, "Updated marks");
        check(manager.deleteStudent(2), "Delete existing student");
        check(!manager.deleteStudent(99), "Delete missing student");
        check(manager.generatePerformanceReport().contains("Class average: 75.00%"),
                "Academic performance report");
    }

    private static void testValidationAndGrades() {
        check("A+".equals(GradeCalculator.getGrade(90)), "A+ grade boundary");
        check("F".equals(GradeCalculator.getGrade(49.99)), "Fail grade boundary");
        check(GradeCalculator.calculatePercentage(83.25) == 83.25, "Percentage calculation");
        expectIllegalArgument(() -> new Student(0, "Invalid", 20, "Course", 50),
                "Reject non-positive ID");
        expectIllegalArgument(() -> new Student(3, "Invalid", 20, "Course", 101),
                "Reject out-of-range marks");
        expectIllegalArgument(() -> new StudentManager(List.of(
                new Student(4, "One", 20, "Course", 50),
                new Student(4, "Two", 20, "Course", 60))),
                "Reject duplicate IDs");
    }

    private static void testFilePersistence() throws IOException {
        Path directory = Files.createTempDirectory("student-manager-test-");
        Path dataFile = directory.resolve("students.csv");
        try {
            FileHandler fileHandler = new FileHandler(dataFile);
            List<Student> expected = List.of(
                    new Student(10, "Sam \"Ace\" Lee", 22, "Computer Science, Honors", 92.5));
            fileHandler.saveStudents(expected);
            List<Student> loaded = fileHandler.loadStudents();
            check(loaded.size() == 1, "Load saved student");
            check(loaded.get(0).getName().equals(expected.get(0).getName()), "CSV quote escaping");
            check(loaded.get(0).getCourse().equals(expected.get(0).getCourse()), "CSV comma escaping");
            check(loaded.get(0).getMarks() == expected.get(0).getMarks(), "Persisted marks");
        } finally {
            Files.deleteIfExists(dataFile);
            Files.deleteIfExists(directory);
        }
    }

    private static void expectIllegalArgument(Runnable action, String description) {
        try {
            action.run();
        } catch (IllegalArgumentException expected) {
            return;
        }
        throw new AssertionError(description + " should fail.");
    }

    private static void check(boolean condition, String description) {
        if (!condition) {
            throw new AssertionError(description + " failed.");
        }
    }
}
