package fpoly;

import static org.junit.Assert.assertEquals;

import java.util.Arrays;
import java.util.Collection;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameters;

/**
 * Bài 4 (Lab 3 - Mục tiêu: Kỹ thuật dùng Parameters):
 * Sử dụng @RunWith(Parameterized.class) và @Parameters trong JUnit 4
 * để kiểm thử nhiều bộ dữ liệu đầu vào khác nhau.
 */
@RunWith(Parameterized.class)
public class NumberUtilsTest {

    private final int inputNumber;
    private final boolean expectedEven;
    private final int expectedSquare;
    private final NumberUtils numberUtils = new NumberUtils();

    public NumberUtilsTest(int inputNumber, boolean expectedEven, int expectedSquare) {
        this.inputNumber = inputNumber;
        this.expectedEven = expectedEven;
        this.expectedSquare = expectedSquare;
    }

    @Parameters(name = "{index}: number={0} -> isEven={1}, square={2}")
    public static Collection<Object[]> data() {
        return Arrays.asList(new Object[][]{
                {0, true, 0},
                {1, false, 1},
                {2, true, 4},
                {5, false, 25},
                {-4, true, 16},
                {-7, false, 49}
        });
    }

    @Test
    public void testIsEven() {
        assertEquals(expectedEven, numberUtils.isEven(inputNumber));
    }

    @Test
    public void testSquare() {
        assertEquals(expectedSquare, numberUtils.square(inputNumber));
    }
}

