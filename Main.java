import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final String LINE = "==============================================================";
    private final Scanner scanner;
    private final StudentManager studentManager;
    private final FileHandler fileHandler;

    private Main(Scanner scanner, StudentManager studentManager, FileHandler fileHandler) {
        this.scanner = scanner;
        this.studentManager = studentManager;
        this.fileHandler = fileHandler;
    }

    public static void main(String[] args) {
        Path dataPath = args.length > 0 ? Path.of(args[0]) : Path.of("student-data.csv");
        FileHandler fileHandler = new FileHandler(dataPath);
        try {
            boolean dataFileExists = java.nio.file.Files.exists(dataPath);
            List<Student> students = fileHandler.loadStudents();
            if (students.isEmpty() && !dataFileExists) {
                students = new FileHandler(Path.of("sample-students.csv")).loadStudents();
                if (students.isEmpty()) {
                    throw new IOException("The sample-students.csv file does not contain any student records.");
                }
                StudentManager sampleManager = new StudentManager(students);
                students = sampleManager.getAllStudents();
                fileHandler.saveStudents(students);
                System.out.println("Created " + dataPath + " from sample-students.csv.");
            }
            StudentManager manager = new StudentManager(students);
            new Main(new Scanner(System.in), manager, fileHandler).run();
        } catch (IOException exception) {
            System.err.println("Unable to load or initialize student records: " + exception.getMessage());
        } catch (IllegalArgumentException exception) {
            System.err.println("Student data contains invalid records: " + exception.getMessage());
        }
    }

    private void run() {
        System.out.println("\n" + LINE);
        System.out.println("                 STUDENT MANAGEMENT SYSTEM");
        System.out.println(LINE);
        boolean running = true;
        while (running) {
            printMenu();
            String choice = readLine("Choose an option: ");
            if (choice == null) {
                break;
            }
            try {
                switch (choice.trim()) {
                    case "1" -> addStudent();
                    case "2" -> displayStudents(studentManager.getAllStudents());
                    case "3" -> searchStudent();
                    case "4" -> updateStudent();
                    case "5" -> deleteStudent();
                    case "6" -> displayStudents(studentManager.getStudentsSortedByMarks());
                    case "7" -> System.out.print(studentManager.generatePerformanceReport());
                    case "0" -> running = false;
                    default -> System.out.println("Please select a valid menu option.");
                }
            } catch (InputEndedException exception) {
                System.out.println("\nInput ended. Exiting.");
                running = false;
            }
        }
        saveChanges();
        scanner.close();
        System.out.println("Student records saved. Goodbye.");
    }

    private void printMenu() {
        System.out.println("\n" + LINE);
        System.out.println("1. Add student          2. Display all students");
        System.out.println("3. Search students      4. Update student");
        System.out.println("5. Delete student       6. Sort by marks");
        System.out.println("7. Performance report   0. Save and exit");
        System.out.println(LINE);
    }

    private void addStudent() {
        try {
            int id = readPositiveInt("Student ID: ");
            String name = readRequiredText("Full name: ");
            int age = readPositiveInt("Age: ");
            String course = readRequiredText("Course: ");
            double marks = readMarks("Marks (0-100): ");
            studentManager.addStudent(new Student(id, name, age, course, marks));
            saveChanges();
            System.out.println("Student added successfully.");
        } catch (IllegalArgumentException exception) {
            System.out.println("Could not add student: " + exception.getMessage());
        }
    }

    private void searchStudent() {
        String choice = readLine("Search by (1) ID or (2) name: ");
        if ("1".equals(choice)) {
            int id = readPositiveInt("Student ID: ");
            Student student = studentManager.findById(id);
            if (student == null) {
                System.out.println("No student found with ID " + id + ".");
            } else {
                printTable(List.of(student));
            }
        } else if ("2".equals(choice)) {
            String query = readRequiredText("Name to search: ");
            List<Student> matches = studentManager.searchByName(query);
            displayStudents(matches);
        } else if (choice != null) {
            System.out.println("Choose 1 for ID or 2 for name.");
        }
    }

    private void updateStudent() {
        int id = readPositiveInt("ID of the student to update: ");
        Student existing = studentManager.findById(id);
        if (existing == null) {
            System.out.println("No student found with ID " + id + ".");
            return;
        }
        System.out.println("Enter the student's complete updated details.");
        try {
            String name = readRequiredText("Full name: ");
            int age = readPositiveInt("Age: ");
            String course = readRequiredText("Course: ");
            double marks = readMarks("Marks (0-100): ");
            studentManager.updateStudent(id, name, age, course, marks);
            saveChanges();
            System.out.println("Student updated successfully.");
        } catch (IllegalArgumentException exception) {
            System.out.println("Could not update student: " + exception.getMessage());
        }
    }

    private void deleteStudent() {
        int id = readPositiveInt("ID of the student to delete: ");
        if (!studentManager.deleteStudent(id)) {
            System.out.println("No student found with ID " + id + ".");
            return;
        }
        saveChanges();
        System.out.println("Student deleted successfully.");
    }

    private static void displayStudents(List<Student> students) {
        if (students.isEmpty()) {
            System.out.println("No student records found.");
            return;
        }
        printTable(students);
    }

    private static void printTable(List<Student> students) {
        System.out.printf("%-6s %-24s %-6s %-22s %9s  %s%n",
                "ID", "NAME", "AGE", "COURSE", "PERCENT", "GRADE");
        System.out.println("--------------------------------------------------------------------------");
        for (Student student : students) {
            System.out.println(student);
        }
    }

    private void saveChanges() {
        try {
            fileHandler.saveStudents(studentManager.getAllStudents());
        } catch (IOException exception) {
            System.out.println("The change is in memory but could not be saved: " + exception.getMessage());
        }
    }

    private int readPositiveInt(String prompt) {
        while (true) {
            String input = readLine(prompt);
            if (input == null) {
                throw new InputEndedException();
            }
            try {
                int value = Integer.parseInt(input.trim());
                if (value > 0) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
                // Show the same validation message for non-numeric and non-positive values.
            }
            System.out.println("Enter a positive whole number.");
        }
    }

    private double readMarks(String prompt) {
        while (true) {
            String input = readLine(prompt);
            if (input == null) {
                throw new InputEndedException();
            }
            try {
                double marks = Double.parseDouble(input.trim());
                if (Double.isFinite(marks) && marks >= 0 && marks <= 100) {
                    return marks;
                }
            } catch (NumberFormatException ignored) {
                // Show the same validation message for malformed and out-of-range values.
            }
            System.out.println("Enter a numeric mark from 0 to 100.");
        }
    }

    private String readRequiredText(String prompt) {
        while (true) {
            String input = readLine(prompt);
            if (input == null) {
                throw new InputEndedException();
            }
            if (!input.isBlank()) {
                return input.trim();
            }
            System.out.println("This field cannot be empty.");
        }
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.hasNextLine() ? scanner.nextLine() : null;
    }

    private static final class InputEndedException extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }
}
