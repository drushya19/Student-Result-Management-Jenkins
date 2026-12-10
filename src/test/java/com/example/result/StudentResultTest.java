package com.example.result;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StudentResultTest {
    private final StudentResult result = new StudentResult();

    @Test
    void calculatesTotalCorrectly() {
        assertEquals(253, result.calculateTotal(85, 90, 78));
    }

    @Test
    void calculatesPercentageCorrectly() {
        assertEquals(84.3333333333, result.calculatePercentage(253), 0.000001);
    }

    @Test
    void passesWhenEverySubjectIsAtLeast35() {
        assertTrue(result.isPass(35, 50, 70));
    }

    @Test
    void failsWhenOneSubjectIsBelow35() {
        assertFalse(result.isPass(90, 34, 90));
    }

    @Test
    void assignsAPlusForHighPercentage() {
        assertEquals("A+", result.calculateGrade(95, true));
    }

    @Test
    void assignsFWhenStudentFails() {
        assertEquals("F", result.calculateGrade(80, false));
    }

    @Test
    void rejectsMarksBelowZero() {
        assertThrows(IllegalArgumentException.class,
                () -> result.calculateTotal(-1, 50, 50));
    }

    @Test
    void rejectsMarksAboveOneHundred() {
        assertThrows(IllegalArgumentException.class,
                () -> result.calculateTotal(50, 101, 50));
    }

    @Test
    void rejectsInvalidTotal() {
        assertThrows(IllegalArgumentException.class,
                () -> result.calculatePercentage(301));
    }

    @Test
    void rejectsInvalidPercentage() {
        assertThrows(IllegalArgumentException.class,
                () -> result.calculateGrade(101, true));
    }
}
