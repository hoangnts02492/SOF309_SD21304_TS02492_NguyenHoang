package fpoly.polyhcm;

/**
 * Bài 4 (Lab 4 - Giảng viên cho thêm):
 * Lớp tính chiết khấu khách hàng theo hạng thành viên & tổng giá trị đơn hàng.
 */
public class DiscountCalculator {

    public double calculateDiscount(double totalAmount, boolean isVipMember) {
        if (totalAmount < 0) {
            throw new IllegalArgumentException("Tổng tiền không được âm: " + totalAmount);
        }
        double rate = 0.0;
        if (totalAmount >= 5000000) {
            rate = 0.10;
        } else if (totalAmount >= 1000000) {
            rate = 0.05;
        }
        if (isVipMember) {
            rate += 0.05;
        }
        return totalAmount * rate;
    }
}

