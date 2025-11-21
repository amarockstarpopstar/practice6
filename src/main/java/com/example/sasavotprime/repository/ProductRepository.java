package com.example.sasavotprime.repository;

import com.example.sasavotprime.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
}
