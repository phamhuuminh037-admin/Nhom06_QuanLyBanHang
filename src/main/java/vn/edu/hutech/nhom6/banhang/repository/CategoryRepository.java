package vn.edu.hutech.nhom6.banhang.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.hutech.nhom6.banhang.entity.Category;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    List<Category> findAllByOrderByActiveDescNameAsc();

    List<Category> findByActiveTrueOrderByNameAsc();

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
}
