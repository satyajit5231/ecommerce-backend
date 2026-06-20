package com.satyajeet.ecommerce.repository;
import com.satyajeet.ecommerce.entity.Order;
import com.satyajeet.ecommerce.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUserOrderByCreatedAtDesc(User user);
}
