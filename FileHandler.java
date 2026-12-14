import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class FileHandler {
    private static final String HEADER = "id,name,age,course,marks";
    private final Path filePath;

    public FileHandler(Path filePath) {
        this.filePath = filePath;
    }

    public List<Student> loadStudents() throws IOException {
        ArrayList<Student> students = new ArrayList<>();
        HashMap<Integer, Boolean> seenIds = new HashMap<>();
        if (!Files.exists(filePath)) {
            return students;
        }

        try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            String line = reader.readLine();
            if (line == null) {
                return students;
            }
            if (!HEADER.equals(line)) {
                throw new IOException("Invalid student data header in " + filePath + ".");
            }

            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }
                try {
                    List<String> fields = parseCsvLine(line);
                    if (fields.size() != 5) {
                        throw new IllegalArgumentException("Expected 5 fields but found " + fields.size() + ".");
                    }
                    int id = Integer.parseInt(fields.get(0));
                    Student student = new Student(id, fields.get(1),
                            Integer.parseInt(fields.get(2)), fields.get(3), Double.parseDouble(fields.get(4)));
                    if (seenIds.put(id, Boolean.TRUE) != null) {
                        throw new IllegalArgumentException("Duplicate student ID " + id + ".");
                    }
                    students.add(student);
                } catch (IllegalArgumentException exception) {
                    throw new IOException("Invalid student data at line " + lineNumber + ": "
                            + exception.getMessage(), exception);
                }
            }
        }
        return students;
    }

    public void saveStudents(List<Student> students) throws IOException {
        Path absolutePath = filePath.toAbsolutePath();
        Path parent = absolutePath.getParent();
        Files.createDirectories(parent);
        Path temporaryFile = Files.createTempFile(parent, "students-", ".tmp");
        try {
            try (BufferedWriter writer = Files.newBufferedWriter(temporaryFile, StandardCharsets.UTF_8)) {
                writer.write(HEADER);
                writer.newLine();
                for (Student student : students) {
                    writer.write(toCsvRow(student));
                    writer.newLine();
                }
            }
            try {
                Files.move(temporaryFile, absolutePath, StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporaryFile, absolutePath, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporaryFile);
        }
    }

    private static String toCsvRow(Student student) {
        return student.getId() + "," + escapeCsv(student.getName()) + "," + student.getAge()
                + "," + escapeCsv(student.getCourse()) + "," + student.getMarks();
    }

    private static String escapeCsv(String value) {
        if (value.contains(",") || value.contains("\"")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    private static List<String> parseCsvLine(String line) {
        ArrayList<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean quoted = false;
        boolean closedQuote = false;

        for (int i = 0; i < line.length(); i++) {
            char current = line.charAt(i);
            if (quoted) {
                if (current == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        field.append('"');
                        i++;
                    } else {
                        quoted = false;
                        closedQuote = true;
                    }
                } else {
                    field.append(current);
                }
            } else if (current == ',' && !quoted) {
                fields.add(field.toString());
                field.setLength(0);
                closedQuote = false;
            } else if (current == '"' && field.length() == 0 && !closedQuote) {
                quoted = true;
            } else if (closedQuote) {
                throw new IllegalArgumentException("Unexpected character after a quoted field.");
            } else {
                field.append(current);
            }
        }
        if (quoted) {
            throw new IllegalArgumentException("Unclosed quoted field.");
        }
        fields.add(field.toString());
        return fields;
    }
}
