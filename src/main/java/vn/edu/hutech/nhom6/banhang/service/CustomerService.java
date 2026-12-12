package vn.edu.hutech.nhom6.banhang.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.hutech.nhom6.banhang.dto.CustomerForm;
import vn.edu.hutech.nhom6.banhang.entity.Customer;
import vn.edu.hutech.nhom6.banhang.entity.Order;
import vn.edu.hutech.nhom6.banhang.entity.OrderStatus;
import vn.edu.hutech.nhom6.banhang.exception.BusinessException;
import vn.edu.hutech.nhom6.banhang.exception.NotFoundException;
import vn.edu.hutech.nhom6.banhang.repository.CustomerRepository;
import vn.edu.hutech.nhom6.banhang.repository.OrderRepository;

import java.math.BigDecimal;
import java.util.List;

@Service
public class CustomerService {

    public static final int PAGE_SIZE = 10;

    private final CustomerRepository customerRepository;
    private final OrderRepository orderRepository;

    public CustomerService(CustomerRepository customerRepository, OrderRepository orderRepository) {
        this.customerRepository = customerRepository;
        this.orderRepository = orderRepository;
    }

    public Page<Customer> search(String keyword, Boolean active, int page, int size) {
        return customerRepository.search(ProductService.normalize(keyword), active,
                PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50), Sort.by("fullName")));
    }

    public Customer getById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy khách hàng #" + id));
    }

    @Transactional
    public Customer save(CustomerForm form) {
        String phone = form.getPhone().trim();
        boolean duplicated = form.getId() == null
                ? customerRepository.existsByPhone(phone)
                : customerRepository.existsByPhoneAndIdNot(phone, form.getId());
        if (duplicated) {
            throw new BusinessException("Số điện thoại " + phone + " đã thuộc về khách hàng khác");
        }
        Customer customer = form.getId() == null ? new Customer() : getById(form.getId());
        customer.setFullName(form.getFullName().trim());
        customer.setPhone(phone);
        customer.setEmail(UserService.blankToNull(form.getEmail()));
        customer.setAddress(UserService.blankToNull(form.getAddress()));
        customer.setNote(UserService.blankToNull(form.getNote()));
        return customerRepository.save(customer);
    }

    /** Ẩn / hiện khách hàng (xóa mềm) - không xóa vì còn lịch sử đơn hàng */
    @Transactional
    public Customer toggleActive(Long id) {
        Customer customer = getById(id);
        customer.setActive(!customer.isActive());
        return customer;
    }

    public List<Order> findOrders(Long customerId) {
        return orderRepository.findByCustomerIdOrderByCreatedAtDesc(customerId);
    }

    /** Số đơn (không tính đơn hủy) */
    public long countOrders(Long customerId) {
        return orderRepository.countByCustomerIdAndStatusNot(customerId, OrderStatus.CANCELLED);
    }

    /** Tổng giá trị đơn (không tính đơn hủy) */
    public BigDecimal totalSpent(Long customerId) {
        return orderRepository.sumTotalByCustomer(customerId, OrderStatus.CANCELLED);
    }
}
