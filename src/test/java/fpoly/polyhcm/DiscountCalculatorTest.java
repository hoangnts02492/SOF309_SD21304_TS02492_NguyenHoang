package fpoly.polyhcm;

import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * Bài 4 (Lab 4 - Giảng viên cho thêm):
 * Thực hành TestNG nâng cao với @BeforeMethod, @AfterMethod, priority, @DataProvider và assertThrows.
 */
public class DiscountCalculatorTest {

    private DiscountCalculator calculator;

    @BeforeMethod
    public void setUp() {
        calculator = new DiscountCalculator();
    }

    @AfterMethod
    public void tearDown() {
        calculator = null;
    }

    @DataProvider(name = "discountData")
    public Object[][] discountData() {
        return new Object[][]{
                {500000.0, false, 0.0},
                {500000.0, true, 25000.0},
                {1000000.0, false, 50000.0},
                {2000000.0, true, 200000.0},
                {5000000.0, false, 500000.0},
                {5000000.0, true, 750000.0}
        };
    }

    @Test(priority = 1, dataProvider = "discountData")
    public void testCalculateDiscountValid(double amount, boolean isVip, double expectedDiscount) {
        double actual = calculator.calculateDiscount(amount, isVip);
        Assert.assertEquals(actual, expectedDiscount, 0.01);
    }

    @Test(priority = 2, expectedExceptions = IllegalArgumentException.class)
    public void testCalculateDiscountNegativeThrowsException() {
        calculator.calculateDiscount(-100000.0, false);
    }
}

