import java.util.Locale;

public class Student {
    private final int id;
    private String name;
    private int age;
    private String course;
    private double marks;

    public Student(int id, String name, int age, String course, double marks) {
        if (id <= 0) {
            throw new IllegalArgumentException("Student ID must be a positive number.");
        }
        this.id = id;
        setName(name);
        setAge(age);
        setCourse(course);
        setMarks(marks);
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public String getCourse() {
        return course;
    }

    public double getMarks() {
        return marks;
    }

    public void setName(String name) {
        this.name = validateText(name, "Name");
    }

    public void setAge(int age) {
        if (age < 1 || age > 120) {
            throw new IllegalArgumentException("Age must be between 1 and 120.");
        }
        this.age = age;
    }

    public void setCourse(String course) {
        this.course = validateText(course, "Course");
    }

    public void setMarks(double marks) {
        if (!Double.isFinite(marks) || marks < 0 || marks > 100) {
            throw new IllegalArgumentException("Marks must be between 0 and 100.");
        }
        this.marks = marks;
    }

    private static String validateText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }
        String cleaned = value.trim();
        if (cleaned.length() > 100 || cleaned.contains("\n") || cleaned.contains("\r")) {
            throw new IllegalArgumentException(fieldName + " must be at most 100 characters on one line.");
        }
        return cleaned;
    }

    @Override
    public String toString() {
        return String.format(Locale.ROOT, "%-6d %-24s %-6d %-22s %7.2f%%  %s",
                id, name, age, course, marks, GradeCalculator.getGrade(marks));
    }
}
