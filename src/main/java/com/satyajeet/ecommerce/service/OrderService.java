package com.satyajeet.ecommerce.service;
import com.satyajeet.ecommerce.dto.OrderResponse;
import com.satyajeet.ecommerce.entity.*;
import com.satyajeet.ecommerce.exception.ResourceNotFoundException;
import com.satyajeet.ecommerce.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;
@Service @RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    @Transactional
    public OrderResponse checkout(String username) {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Cart cart = cartRepository.findByUser(user)
            .orElseThrow(() -> new RuntimeException("Cart is empty"));
        if (cart.getItems().isEmpty()) throw new RuntimeException("Cart is empty");

        Order order = Order.builder().user(user).build();
        List<OrderItem> orderItems = cart.getItems().stream().map(item -> {
            Product product = item.getProduct();
            if (product.getStock() < item.getQuantity())
                throw new RuntimeException("Insufficient stock for: " + product.getName());
            product.setStock(product.getStock() - item.getQuantity());
            productRepository.save(product);
            return OrderItem.builder()
                .order(order).product(product)
                .quantity(item.getQuantity()).price(product.getPrice()).build();
        }).collect(Collectors.toList());

        order.setItems(orderItems);
        order.setTotalAmount(orderItems.stream()
            .map(i -> i.getPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
            .reduce(BigDecimal.ZERO, BigDecimal::add));
        Order saved = orderRepository.save(order);
        cartRepository.delete(cart);
        return toResponse(saved);
    }

    public List<OrderResponse> getUserOrders(String username) {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return orderRepository.findByUserOrderByCreatedAtDesc(user)
            .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public OrderResponse getOrderById(Long id, String username) {
        Order order = orderRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + id));
        if (!order.getUser().getUsername().equals(username))
            throw new RuntimeException("Access denied");
        return toResponse(order);
    }

    private OrderResponse toResponse(Order o) {
        var items = o.getItems().stream().map(i ->
            OrderResponse.OrderItemResponse.builder()
                .productId(i.getProduct().getId())
                .productName(i.getProduct().getName())
                .quantity(i.getQuantity()).price(i.getPrice()).build()
        ).collect(Collectors.toList());
        return OrderResponse.builder()
            .id(o.getId()).status(o.getStatus().name())
            .totalAmount(o.getTotalAmount()).createdAt(o.getCreatedAt())
            .items(items).build();
    }
}
