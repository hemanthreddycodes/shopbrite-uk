package com.shopbrite.repository;

import com.shopbrite.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    // Get all products that are NOT soft deleted
    Page<Product> findByDeletedFalse(Pageable pageable);

    // Get all products by category that are NOT soft deleted
    Page<Product> findByDeletedFalseAndCategoryName(String categoryName, Pageable pageable);

    // Get single product by id that is NOT soft deleted
    Optional<Product> findByIdAndDeletedFalse(Long id);
}