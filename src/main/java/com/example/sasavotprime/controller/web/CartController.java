package com.example.sasavotprime.controller.web;

import com.example.sasavotprime.service.CartService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public String viewCart(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        if (userDetails == null) {
            return "redirect:/login";
        }
        model.addAttribute("cart", cartService.getCart(userDetails.getUsername()));
        return "cart";
    }

    @PostMapping("/add")
    public String addToCart(@AuthenticationPrincipal UserDetails userDetails, @RequestParam Long productId, @RequestParam Integer quantity) {
        if (userDetails == null) {
            return "redirect:/login";
        }
        try {
            cartService.addToCart(userDetails.getUsername(), productId, quantity);
        } catch (RuntimeException e) {
            return "redirect:/products?error=" + e.getMessage();
        }
        return "redirect:/cart";
    }

    @GetMapping("/remove/{id}")
    public String removeFromCart(@AuthenticationPrincipal UserDetails userDetails, @PathVariable Long id) {
        if (userDetails == null) {
            return "redirect:/login";
        }
        cartService.removeFromCart(userDetails.getUsername(), id);
        return "redirect:/cart";
    }

    @PostMapping("/checkout")
    public String checkout(@AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) {
            return "redirect:/login";
        }
        try {
            cartService.checkout(userDetails.getUsername());
        } catch (RuntimeException e) {
             return "redirect:/cart?error=" + e.getMessage();
        }
        return "redirect:/orders/my"; // Redirect to user's orders page (need to create this if not exists)
    }
}
