package com.satyajeet.ecommerce.entity;
import jakarta.persistence.*;
import lombok.*;
@Entity @Table(name = "cart_items")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CartItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne @JoinColumn(name = "cart_id")
    private Cart cart;
    @ManyToOne @JoinColumn(name = "product_id")
    private Product product;
    @Column(nullable = false) private Integer quantity;
}
