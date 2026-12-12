package vn.edu.hutech.nhom6.banhang.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Kiểm thử nghiệp vụ "cập nhật trạng thái đơn" */
class OrderStatusTest {

    @Test
    void luongHopLe() {
        assertTrue(OrderStatus.PENDING.canTransitionTo(OrderStatus.CONFIRMED));
        assertTrue(OrderStatus.CONFIRMED.canTransitionTo(OrderStatus.SHIPPING));
        assertTrue(OrderStatus.SHIPPING.canTransitionTo(OrderStatus.COMPLETED));
        assertTrue(OrderStatus.CONFIRMED.canTransitionTo(OrderStatus.COMPLETED)); // bán tại quầy
    }

    @Test
    void khongDuocNhayCoc_hoacQuayLui() {
        assertFalse(OrderStatus.PENDING.canTransitionTo(OrderStatus.COMPLETED));
        assertFalse(OrderStatus.PENDING.canTransitionTo(OrderStatus.SHIPPING));
        assertFalse(OrderStatus.SHIPPING.canTransitionTo(OrderStatus.CONFIRMED));
    }

    @Test
    void chiHuyDuocOHaiTrangThaiDau() {
        assertTrue(OrderStatus.PENDING.canTransitionTo(OrderStatus.CANCELLED));
        assertTrue(OrderStatus.CONFIRMED.canTransitionTo(OrderStatus.CANCELLED));
        assertFalse(OrderStatus.SHIPPING.canTransitionTo(OrderStatus.CANCELLED));
        assertFalse(OrderStatus.COMPLETED.canTransitionTo(OrderStatus.CANCELLED));
    }

    @Test
    void trangThaiCuoi_khongChuyenDuocNua() {
        assertTrue(OrderStatus.COMPLETED.nextStatuses().isEmpty());
        assertTrue(OrderStatus.CANCELLED.nextStatuses().isEmpty());
        assertFalse(OrderStatus.PENDING.canTransitionTo(null));
    }

    @Test
    void chiTruKhoTuKhiXacNhan() {
        assertFalse(OrderStatus.PENDING.isStockDeducted());
        assertTrue(OrderStatus.CONFIRMED.isStockDeducted());
        assertFalse(OrderStatus.CANCELLED.isStockDeducted());
    }
}
