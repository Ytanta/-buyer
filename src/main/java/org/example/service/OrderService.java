package org.example.service;

import org.example.model.Order;
import org.example.model.User;
import org.example.repository.OrderRepository;
import org.example.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    public Order createOrderForUser(Long userId, Order order) {
        log.info("Creating order for user id: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + userId));

        order.setUser(user);
        Order savedOrder = orderRepository.save(order);

        user.getOrders().add(savedOrder);
        userRepository.save(user);

        return savedOrder;
    }

    public List<Order> getUserOrders(Long userId) {
        log.info("Getting orders for user id: {}", userId);
        return orderRepository.findByUserId(userId);
    }

    public Optional<Order> getOrderById(Long id) {
        log.info("Getting order by id: {}", id);
        return orderRepository.findById(id);
    }

    public Order updateOrder(Long id, Order orderDetails) {
        log.info("Updating order with id: {}", id);

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));

        order.setProductName(orderDetails.getProductName());
        order.setAmount(orderDetails.getAmount());
        order.setStatus(orderDetails.getStatus());

        return orderRepository.save(order);
    }

    public void deleteOrder(Long id) {
        log.info("Deleting order with id: {}", id);

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));

        if (order.getUser() != null) {
            order.getUser().getOrders().remove(order);
        }

        orderRepository.delete(order);
    }
}