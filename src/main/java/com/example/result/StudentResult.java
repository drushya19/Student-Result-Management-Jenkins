package com.example.result;

import java.util.Scanner;

/**
 * Calculates a student's total, percentage, grade and pass/fail result.
 */
public class StudentResult {
    private static final int SUBJECT_COUNT = 3;
    private static final int MAX_MARKS = 100;
    private static final int PASS_MARKS = 35;

    public int calculateTotal(int first, int second, int third) {
        validateMark(first);
        validateMark(second);
        validateMark(third);
        return first + second + third;
    }

    public double calculatePercentage(int total) {
        if (total < 0 || total > SUBJECT_COUNT * MAX_MARKS) {
            throw new IllegalArgumentException("Total must be between 0 and 300.");
        }
        return total / (double) SUBJECT_COUNT;
    }

    public boolean isPass(int first, int second, int third) {
        validateMark(first);
        validateMark(second);
        validateMark(third);
        return first >= PASS_MARKS && second >= PASS_MARKS && third >= PASS_MARKS;
    }

    public String calculateGrade(double percentage, boolean passed) {
        if (percentage < 0 || percentage > 100) {
            throw new IllegalArgumentException("Percentage must be between 0 and 100.");
        }
        if (!passed) return "F";
        if (percentage >= 90) return "A+";
        if (percentage >= 80) return "A";
        if (percentage >= 70) return "B";
        if (percentage >= 60) return "C";
        if (percentage >= 50) return "D";
        return "E";
    }

    private void validateMark(int mark) {
        if (mark < 0 || mark > MAX_MARKS) {
            throw new IllegalArgumentException("Each mark must be between 0 and 100.");
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        StudentResult result = new StudentResult();

        System.out.println("=== STUDENT RESULT MANAGEMENT SYSTEM ===");
        System.out.print("Enter student name: ");
        String name = scanner.nextLine().trim();

        if (name.isEmpty()) {
            System.out.println("Student name cannot be empty.");
            return;
        }

        try {
            System.out.print("Enter marks in Subject 1: ");
            int first = Integer.parseInt(scanner.nextLine());
            System.out.print("Enter marks in Subject 2: ");
            int second = Integer.parseInt(scanner.nextLine());
            System.out.print("Enter marks in Subject 3: ");
            int third = Integer.parseInt(scanner.nextLine());

            int total = result.calculateTotal(first, second, third);
            double percentage = result.calculatePercentage(total);
            boolean passed = result.isPass(first, second, third);
            String grade = result.calculateGrade(percentage, passed);

            System.out.println("\n----- RESULT -----");
            System.out.println("Student Name: " + name);
            System.out.println("Total Marks: " + total + " / 300");
            System.out.printf("Percentage: %.2f%%%n", percentage);
            System.out.println("Result: " + (passed ? "PASS" : "FAIL"));
            System.out.println("Grade: " + grade);
        } catch (NumberFormatException exception) {
            System.out.println("Please enter marks as whole numbers.");
        } catch (IllegalArgumentException exception) {
            System.out.println("Invalid input: " + exception.getMessage());
        }
    }
}
