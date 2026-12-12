package vn.edu.hutech.nhom6.banhang.service;

import org.junit.jupiter.api.Test;
import vn.edu.hutech.nhom6.banhang.exception.BusinessException;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/** Kiểm thử nghiệp vụ "tính tổng tiền" của hóa đơn */
class InvoiceCalculationTest {

    private static BigDecimal vnd(long v) {
        return BigDecimal.valueOf(v);
    }

    @Test
    void khongGiamGia_khongVat_tongBangTienHang() {
        InvoiceService.Amounts a = InvoiceService.calculate(vnd(1_250_000), BigDecimal.ZERO, BigDecimal.ZERO);
        assertEquals(0, a.total().compareTo(vnd(1_250_000)));
        assertEquals(0, a.vatAmount().compareTo(BigDecimal.ZERO));
    }

    @Test
    void coGiamGia_vaVat8PhanTram_tinhVatSauGiamGia() {
        // (1.000.000 - 100.000) * 8% = 72.000 -> tổng 972.000
        InvoiceService.Amounts a = InvoiceService.calculate(vnd(1_000_000), vnd(100_000), vnd(8));
        assertEquals(0, a.vatAmount().compareTo(vnd(72_000)));
        assertEquals(0, a.total().compareTo(vnd(972_000)));
    }

    @Test
    void vatLe_lamTronDenDong() {
        // 12.345 * 10% = 1.234,5 -> làm tròn 1.235
        InvoiceService.Amounts a = InvoiceService.calculate(vnd(12_345), BigDecimal.ZERO, vnd(10));
        assertEquals(0, a.vatAmount().compareTo(vnd(1_235)));
    }

    @Test
    void giamGiaLonHonTienHang_biTuChoi() {
        assertThrows(BusinessException.class,
                () -> InvoiceService.calculate(vnd(500_000), vnd(600_000), BigDecimal.ZERO));
    }

    @Test
    void giamGiaAm_biTuChoi() {
        assertThrows(BusinessException.class,
                () -> InvoiceService.calculate(vnd(500_000), vnd(-1), BigDecimal.ZERO));
    }
}
