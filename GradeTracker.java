package com.gradetracker;

import java.util.*;
import java.util.stream.Collectors;

public class GradeTracker {
    private Map<String, Student> students = new LinkedHashMap<>();
    private int idCounter = 1;

    public Student addStudent(String name) {
        String id = "S" + String.format("%03d", idCounter++);
        Student student = new Student(id, name);
        students.put(id, student);
        return student;
    }

    public boolean removeStudent(String id) {
        return students.remove(id) != null;
    }

    public Student getStudent(String id) {
        return students.get(id);
    }

    public List<Student> getAllStudents() {
        return new ArrayList<>(students.values());
    }

    public boolean addGrade(String studentId, double grade) {
        Student s = students.get(studentId);
        if (s == null) return false;
        s.addGrade(grade);
        return true;
    }

    public Map<String, Object> getSummary() {
        List<Student> all = getAllStudents();
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("totalStudents", all.size());

        if (all.isEmpty()) {
            summary.put("classAverage", 0.0);
            summary.put("classHighest", 0.0);
            summary.put("classLowest", 0.0);
            summary.put("topStudent", null);
            summary.put("gradeDistribution", new LinkedHashMap<>());
            return summary;
        }

        double classAvg = all.stream()
            .filter(s -> !s.getGrades().isEmpty())
            .mapToDouble(Student::getAverage)
            .average().orElse(0.0);

        double classHigh = all.stream()
            .filter(s -> !s.getGrades().isEmpty())
            .mapToDouble(Student::getHighest)
            .max().orElse(0.0);

        double classLow = all.stream()
            .filter(s -> !s.getGrades().isEmpty())
            .mapToDouble(Student::getLowest)
            .min().orElse(0.0);

        Student topStudent = all.stream()
            .filter(s -> !s.getGrades().isEmpty())
            .max(Comparator.comparingDouble(Student::getAverage))
            .orElse(null);

        Map<String, Long> gradeDist = all.stream()
            .filter(s -> !s.getGrades().isEmpty())
            .collect(Collectors.groupingBy(Student::getLetterGrade, Collectors.counting()));

        summary.put("classAverage", Math.round(classAvg * 100.0) / 100.0);
        summary.put("classHighest", classHigh);
        summary.put("classLowest", classLow);
        summary.put("topStudent", topStudent != null ? topStudent.getName() : null);
        summary.put("gradeDistribution", gradeDist);

        return summary;
    }
}
