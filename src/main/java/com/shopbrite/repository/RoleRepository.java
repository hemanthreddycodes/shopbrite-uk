package com.shopbrite.repository;

import com.shopbrite.enums.RoleType;
import com.shopbrite.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {

    // Find a role by its name e.g. ROLE_CUSTOMER
    Optional<Role> findByName(RoleType name);
}