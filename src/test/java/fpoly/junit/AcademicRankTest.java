package fpoly.junit;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * =========================================================================
 * BÀI 4 - JUNIT TEST: Kiểm thử toàn diện Bài 4 (Class 1 & Class 2)
 * Áp dụng:
 * - Phân vùng tương đương (EP): Yếu, TB, Khá, Giỏi
 * - Phân tích giá trị biên (BVA): -1, 0, 4.9, 5, 6.4, 6.5, 7.9, 8, 10, 11
 * =========================================================================
 */
public class AcademicRankTest {

    private AcademicRank rankService;

    @Before
    public void setUp() {
        rankService = new AcademicRank();
    }

    // =====================================================================
    // 1. KIỂM THỬ CLASS 1 (Nhập điểm nguyên 0 <= diem <= 10)
    // =====================================================================

    @Test
    public void testClass1ValidScores() {
        StudentScore s0 = new StudentScore(0);
        assertEquals(0, s0.getScore());

        StudentScore s5 = new StudentScore(5);
        assertEquals(5, s5.getScore());

        StudentScore s10 = new StudentScore(10);
        assertEquals(10, s10.getScore());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testClass1NegativeScoreThrowsException() {
        new StudentScore(-1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testClass1OverTenScoreThrowsException() {
        new StudentScore(11);
    }

    // =====================================================================
    // 2. KIỂM THỬ CLASS 2 (Xét học lực: yeu, TB, Khá, Giỏi)
    // =====================================================================

    @Test
    public void testHocLucYeu() {
        // diem < 5
        assertEquals("yeu", rankService.xetHocLuc(0));
        assertEquals("yeu", rankService.xetHocLuc(3));
        assertEquals("yeu", rankService.xetHocLuc(4.9));
        assertEquals("yeu", rankService.xetHocLuc(new StudentScore(4)));
    }

    @Test
    public void testHocLucTrungBinh() {
        // 5 <= diem < 6.5
        assertEquals("TB", rankService.xetHocLuc(5.0));
        assertEquals("TB", rankService.xetHocLuc(6.0));
        assertEquals("TB", rankService.xetHocLuc(6.4));
        assertEquals("TB", rankService.xetHocLuc(new StudentScore(5)));
        assertEquals("TB", rankService.xetHocLuc(new StudentScore(6)));
    }

    @Test
    public void testHocLucKha() {
        // 6.5 <= diem < 8
        assertEquals("Khá", rankService.xetHocLuc(6.5));
        assertEquals("Khá", rankService.xetHocLuc(7.0));
        assertEquals("Khá", rankService.xetHocLuc(7.9));
        assertEquals("Khá", rankService.xetHocLuc(new StudentScore(7)));
    }

    @Test
    public void testHocLucGioi() {
        // 8 <= diem <= 10
        assertEquals("Giỏi", rankService.xetHocLuc(8.0));
        assertEquals("Giỏi", rankService.xetHocLuc(9.0));
        assertEquals("Giỏi", rankService.xetHocLuc(10.0));
        assertEquals("Giỏi", rankService.xetHocLuc(new StudentScore(8)));
        assertEquals("Giỏi", rankService.xetHocLuc(new StudentScore(10)));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testHocLucNegativeThrowsException() {
        rankService.xetHocLuc(-0.5);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testHocLucOverTenThrowsException() {
        rankService.xetHocLuc(10.1);
    }
}
