package vn.edu.hutech.nhom6.banhang.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.hutech.nhom6.banhang.entity.Role;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByName(String name);
}
