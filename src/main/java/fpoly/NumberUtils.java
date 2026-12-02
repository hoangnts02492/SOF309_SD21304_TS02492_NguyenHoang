package fpoly;

/**
 * Bài 4 (Lab 3): Lớp tiện ích kiểm tra số chẵn/lẻ và tính bình phương
 * phục vụ kỹ thuật Parameterized Test (@RunWith(Parameterized.class)) trong JUnit 4.
 */
public class NumberUtils {

    public boolean isEven(int number) {
        return number % 2 == 0;
    }

    public int square(int number) {
        return number * number;
    }
}

