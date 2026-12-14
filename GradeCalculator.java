public final class GradeCalculator {
    private GradeCalculator() {
    }

    public static double calculatePercentage(double marks) {
        validateMarks(marks);
        return marks;
    }

    public static String getGrade(double marks) {
        validateMarks(marks);
        if (marks >= 90) {
            return "A+";
        }
        if (marks >= 80) {
            return "A";
        }
        if (marks >= 70) {
            return "B";
        }
        if (marks >= 60) {
            return "C";
        }
        if (marks >= 50) {
            return "D";
        }
        return "F";
    }

    public static boolean hasPassed(double marks) {
        validateMarks(marks);
        return marks >= 50;
    }

    private static void validateMarks(double marks) {
        if (!Double.isFinite(marks) || marks < 0 || marks > 100) {
            throw new IllegalArgumentException("Marks must be between 0 and 100.");
        }
    }
}
