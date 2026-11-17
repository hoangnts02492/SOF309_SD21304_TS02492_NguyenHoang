package fpoly.junit;

/**
 * =========================================================================
 * BÀI 4 - CLASS 2: Xét học lực học sinh theo thang điểm
 * Quy tắc nghiệp vụ:
 * - yeu:  diem < 5
 * - TB:   5 <= diem < 6.5
 * - Khá:  6.5 <= diem < 8
 * - Giỏi: 8 <= diem <= 10
 * =========================================================================
 */
public class AcademicRank {

    public String xetHocLuc(double diem) {
        if (diem < 0 || diem > 10) {
            throw new IllegalArgumentException("Điểm không hợp lệ: 0 <= diem <= 10. Điểm nhận: " + diem);
        }
        if (diem < 5.0) {
            return "yeu";
        } else if (diem < 6.5) {
            return "TB";
        } else if (diem < 8.0) {
            return "Khá";
        } else {
            return "Giỏi";
        }
    }

    public String xetHocLuc(StudentScore studentScore) {
        if (studentScore == null) {
            throw new IllegalArgumentException("Đối tượng StudentScore không được để trống");
        }
        return xetHocLuc(studentScore.getScore());
    }
}
