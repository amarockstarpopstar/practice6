package com.example.sasavotprime.repository;

import com.example.sasavotprime.model.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
}
