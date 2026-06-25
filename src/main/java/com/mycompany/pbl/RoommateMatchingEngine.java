package com.mycompany.pbl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Roommate Matching Engine
 * Implements the weighted compatibility scoring algorithm
 * Sleep Schedule: 25%, Study Hours: 20%, Cleanliness: 20%,
 * Noise Tolerance: 15%, Guest Policy: 10%, Other Factors: 10%
 * (smoking, drinking, cultural preference). Department is NOT used.
 */
public class RoommateMatchingEngine {
    
    // Weight constants (must sum to 100)
    private static final double SLEEP_SCHEDULE_WEIGHT = 0.25;
    private static final double STUDY_HOURS_WEIGHT = 0.20;
    private static final double CLEANLINESS_WEIGHT = 0.20;
    private static final double NOISE_TOLERANCE_WEIGHT = 0.15;
    private static final double GUEST_POLICY_WEIGHT = 0.10;
    private static final double OTHER_FACTORS_WEIGHT = 0.10;
    
    /**
     * Calculate compatibility percentage between two students
     * @param student1 First student
     * @param student2 Second student
     * @return Compatibility score as percentage (0-100)
     */
    public double calculateCompatibility(Student student1, Student student2) {
        double sleepScore = calculateSleepCompatibility(student1, student2);
        double studyScore = calculateStudyCompatibility(student1, student2);
        double cleanlinessScore = calculateCleanlinessCompatibility(student1, student2);
        double noiseScore = calculateNoiseCompatibility(student1, student2);
        double guestScore = calculateGuestPolicyCompatibility(student1, student2);
        double otherScore = calculateOtherFactorsCompatibility(student1, student2);
        
        double totalScore = (sleepScore * SLEEP_SCHEDULE_WEIGHT) +
                           (studyScore * STUDY_HOURS_WEIGHT) +
                           (cleanlinessScore * CLEANLINESS_WEIGHT) +
                           (noiseScore * NOISE_TOLERANCE_WEIGHT) +
                           (guestScore * GUEST_POLICY_WEIGHT) +
                           (otherScore * OTHER_FACTORS_WEIGHT);
        
        return Math.round(totalScore * 100.0) / 100.0; // Round to 2 decimal places
    }
    
    /**
     * Calculate sleep schedule compatibility (25% weight)
     */
    private double calculateSleepCompatibility(Student s1, Student s2) {
        if (s1.getSleepSchedule() == null || s2.getSleepSchedule() == null) {
            return 50.0; // Neutral score if data missing
        }
        
        if (s1.getSleepSchedule().equals(s2.getSleepSchedule())) {
            return 100.0; // Perfect match
        } else if (s1.getSleepSchedule().equals("flexible") || s2.getSleepSchedule().equals("flexible")) {
            return 75.0; // Good match if one is flexible
        } else {
            return 30.0; // Poor match (early bird vs night owl)
        }
    }
    
    /**
     * Calculate study hours compatibility (20% weight)
     */
    private double calculateStudyCompatibility(Student s1, Student s2) {
        int diff = Math.abs(s1.getStudyHoursPerDay() - s2.getStudyHoursPerDay());
        
        if (diff == 0) {
            return 100.0;
        } else if (diff <= 2) {
            return 80.0;
        } else if (diff <= 4) {
            return 60.0;
        } else {
            return 40.0;
        }
    }
    
    /**
     * Calculate cleanliness compatibility (20% weight)
     */
    private double calculateCleanlinessCompatibility(Student s1, Student s2) {
        int diff = Math.abs(s1.getCleanlinessLevel() - s2.getCleanlinessLevel());
        
        if (diff == 0) {
            return 100.0;
        } else if (diff <= 2) {
            return 85.0;
        } else if (diff <= 4) {
            return 60.0;
        } else {
            return 30.0; // Very different cleanliness standards
        }
    }
    
    /**
     * Calculate noise tolerance compatibility (15% weight)
     */
    private double calculateNoiseCompatibility(Student s1, Student s2) {
        int diff = Math.abs(s1.getNoiseTolerance() - s2.getNoiseTolerance());
        
        if (diff == 0) {
            return 100.0;
        } else if (diff <= 2) {
            return 80.0;
        } else if (diff <= 4) {
            return 55.0;
        } else {
            return 35.0;
        }
    }
    
    /**
     * Calculate guest policy compatibility (10% weight)
     */
    private double calculateGuestPolicyCompatibility(Student s1, Student s2) {
        Map<String, Integer> guestLevels = new HashMap<>();
        guestLevels.put("never", 0);
        guestLevels.put("rarely", 1);
        guestLevels.put("sometimes", 2);
        guestLevels.put("often", 3);
        
        int level1 = guestLevels.getOrDefault(s1.getGuestPolicy(), 2);
        int level2 = guestLevels.getOrDefault(s2.getGuestPolicy(), 2);
        int diff = Math.abs(level1 - level2);
        
        if (diff == 0) {
            return 100.0;
        } else if (diff == 1) {
            return 70.0;
        } else {
            return 40.0;
        }
    }
    
    /**
     * Calculate other factors compatibility (10% weight)
     * Includes smoking, drinking, and cultural preferences
     */
    private double calculateOtherFactorsCompatibility(Student s1, Student s2) {
        double score = 100.0;
        
        // Smoking compatibility (critical mismatch)
        if (s1.isSmoker() != s2.isSmoker()) {
            score -= 50.0; // Major penalty for smoking mismatch
        }
        
        // Drinking compatibility (moderate mismatch)
        if (s1.isDrinker() != s2.isDrinker()) {
            score -= 25.0;
        }
        
        // Cultural preference
        if (s1.getCulturalPreference() != null && s2.getCulturalPreference() != null) {
            if (!s1.getCulturalPreference().equals("no_preference") && 
                !s2.getCulturalPreference().equals("no_preference") &&
                !s1.getCulturalPreference().equals(s2.getCulturalPreference())) {
                score -= 25.0;
            }
        }
        
        return Math.max(score, 0.0); // Ensure non-negative
    }
    
    /**
     * Find best matches for a student
     * @param targetStudent The student looking for matches
     * @param candidates List of potential roommates
     * @param topN Number of top matches to return
     * @return List of StudentMatch objects sorted by compatibility
     */
    public List<StudentMatch> findBestMatches(Student targetStudent, List<Student> candidates, int topN) {
        List<StudentMatch> matches = new ArrayList<>();
        String targetGender = targetStudent.getGender();
        
        for (Student candidate : candidates) {
            // Skip if same student, already assigned, or different gender
            if (candidate.getStudentId().equals(targetStudent.getStudentId()) ||
                candidate.getAssignedRoomId() != null ||
                targetGender == null ||
                candidate.getGender() == null ||
                !candidate.getGender().equals(targetGender)) {
                continue;
            }
            
            double compatibility = calculateCompatibility(targetStudent, candidate);
            matches.add(new StudentMatch(candidate, compatibility));
        }
        
        // Sort by compatibility (descending)
        matches.sort((m1, m2) -> Double.compare(m2.getCompatibilityScore(), m1.getCompatibilityScore()));
        
        // Return top N matches
        return matches.subList(0, Math.min(topN, matches.size()));
    }
    
    /**
     * Inner class to represent a student match with compatibility score
     */
    public static class StudentMatch {
        private Student student;
        private double compatibilityScore;
        
        public StudentMatch(Student student, double compatibilityScore) {
            this.student = student;
            this.compatibilityScore = compatibilityScore;
        }
        
        public Student getStudent() {
            return student;
        }
        
        public double getCompatibilityScore() {
            return compatibilityScore;
        }
        
        @Override
        public String toString() {
            return String.format("%s - %.2f%% compatible", 
                student.getName(), compatibilityScore);
        }
    }
}