package com.shopbrite.repository;

import com.shopbrite.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Find a user by email — used during login and registration
    Optional<User> findByEmail(String email);

    // Check if email already exists — used during registration
    boolean existsByEmail(String email);
}