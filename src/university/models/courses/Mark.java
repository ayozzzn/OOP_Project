package university.models.courses;

import java.io.Serializable;
import java.util.Objects;

public class Mark implements Serializable, Comparable<Mark> {
    private static final long serialVersionUID = 1L;
    private static final double ATTEST1_WEIGHT = 0.30;
    private static final double ATTEST2_WEIGHT = 0.30;
    private static final double FINAL_WEIGHT = 0.40;
    
    private double attest1;
    private double attest2;
    private double finalExam;

    public Mark(double attest1, double attest2, double finalExam) {
        this.attest1 = attest1;
        this.attest2 = attest2;
        this.finalExam = finalExam;
    }

    public double calculateGPA() {
        double total = attest1 * ATTEST1_WEIGHT + attest2 * ATTEST2_WEIGHT + finalExam * FINAL_WEIGHT;
        if (total >= 95) return 4.0;
        if (total >= 90) return 3.67;
        if (total >= 85) return 3.33;
        if (total >= 80) return 3.0;
        if (total >= 75) return 2.67;
        if (total >= 70) return 2.33;
        if (total >= 65) return 2.0;
        if (total >= 60) return 1.67;
        if (total >= 55) return 1.33;
        if (total >= 50) return 1.0;
        return 0.0;
    }

    public double getTotalScore() {
        return attest1 * ATTEST1_WEIGHT + attest2 * ATTEST2_WEIGHT + finalExam * FINAL_WEIGHT;
    }

    public String getLetterGrade() {
        double score = getTotalScore();
        if (score >= 95) return "A";
        if (score >= 90) return "A-";
        if (score >= 85) return "B+";
        if (score >= 80) return "B";
        if (score >= 75) return "B-";
        if (score >= 70) return "C+";
        if (score >= 65) return "C";
        if (score >= 60) return "C-";
        if (score >= 55) return "D+";
        if (score >= 50) return "D";
        return "F";
    }

    public boolean isFail() { return getTotalScore() < 50.0; }
    public boolean isPassed() { return getTotalScore() >= 50.0; }
    public double getAttest1() { return attest1; }
    public double getAttest2() { return attest2; }
    public double getFinalExam() { return finalExam; }
    
    @Override
    public int compareTo(Mark other) { return Double.compare(other.getTotalScore(), this.getTotalScore()); }
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Mark)) return false;
        Mark mark = (Mark) o;
        return Double.compare(mark.attest1, attest1) == 0 && Double.compare(mark.attest2, attest2) == 0 && Double.compare(mark.finalExam, finalExam) == 0;
    }
    @Override
    public int hashCode() { return Objects.hash(attest1, attest2, finalExam); }
    @Override
    public String toString() {
        return String.format("A1:%.1f A2:%.1f Final:%.1f Total:%.1f Grade:%s GPA:%.2f", attest1, attest2, finalExam, getTotalScore(), getLetterGrade(), calculateGPA());
    }
}