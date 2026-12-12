package vn.edu.hutech.nhom6.banhang.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.hutech.nhom6.banhang.entity.User;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    boolean existsByUsernameIgnoreCase(String username);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    List<User> findAllByOrderByEnabledDescFullNameAsc();
}
