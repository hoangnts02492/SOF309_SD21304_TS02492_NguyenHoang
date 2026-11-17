package fpoly.junit;

/**
 * =========================================================================
 * BÀI 4 - CLASS 1: Nhập vào điểm nguyên (0 <= diem <= 10)
 * =========================================================================
 */
public class StudentScore {
    private int score;

    public StudentScore() {
    }

    public StudentScore(int score) {
        setScore(score);
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        if (score < 0 || score > 10) {
            throw new IllegalArgumentException("Điểm nguyên không hợp lệ: Điểm phải từ 0 đến 10 (0 <= diem <= 10). Giá trị nhận được: " + score);
        }
        this.score = score;
    }
}
