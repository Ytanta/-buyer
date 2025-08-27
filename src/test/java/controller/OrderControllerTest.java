package controller;

import org.example.controller.OrderController;
import org.example.model.Order;
import org.example.model.User;
import org.example.service.OrderService;
import org.example.model.Views;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private OrderService orderService;

    private User createTestUser() {
        return User.builder()
                .id(1L)
                .name("John Doe")
                .email("john@example.com")
                .build();
    }

    private Order createTestOrder() {
        return Order.builder()
                .id(1L)
                .productName("MacBook Pro")
                .amount(new BigDecimal("1999.99"))
                .status(Order.OrderStatus.PENDING)
                .user(createTestUser())
                .build();
    }

    private Order createTestOrderWithoutUser() {
        return Order.builder()
                .id(1L)
                .productName("MacBook Pro")
                .amount(new BigDecimal("1999.99"))
                .status(Order.OrderStatus.PENDING)
                .build();
    }

    @Test
    void createOrder_WithValidData_ShouldReturnCreated() throws Exception {
        Order orderRequest = createTestOrderWithoutUser();
        Order createdOrder = createTestOrder();

        when(orderService.createOrderForUser(eq(1L), any(Order.class))).thenReturn(createdOrder);

        mockMvc.perform(post("/api/orders/user/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(orderRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.productName").value("MacBook Pro"))
                .andExpect(jsonPath("$.amount").value(1999.99))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.user").doesNotExist()); // User не должен возвращаться при создании

        verify(orderService, times(1)).createOrderForUser(eq(1L), any(Order.class));
    }

    @Test
    void createOrder_WithInvalidData_ShouldReturnBadRequest() throws Exception {
        Order invalidOrder = Order.builder()
                .productName("") // Пустое имя продукта
                .amount(new BigDecimal("-100")) // Отрицательная сумма
                .build();

        mockMvc.perform(post("/api/orders/user/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidOrder)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors").isArray());

        verify(orderService, never()).createOrderForUser(anyLong(), any(Order.class));
    }

    @Test
    void getUserOrders_ShouldReturnOrderSummaryView() throws Exception {
        Order order = createTestOrder();
        when(orderService.getUserOrders(1L)).thenReturn(List.of(order));

        mockMvc.perform(get("/api/orders/user/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].productName").value("MacBook Pro"))
                .andExpect(jsonPath("$[0].amount").value(1999.99))
                .andExpect(jsonPath("$[0].status").value("PENDING"))
                .andExpect(jsonPath("$[0].user").doesNotExist()); // User не должен быть в summary view

        verify(orderService, times(1)).getUserOrders(1L);
    }

    @Test
    void getOrderById_ShouldReturnOrderDetailsView() throws Exception {
        Order order = createTestOrder();
        when(orderService.getOrderById(1L)).thenReturn(Optional.of(order));

        mockMvc.perform(get("/api/orders/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.productName").value("MacBook Pro"))
                .andExpect(jsonPath("$.amount").value(1999.99))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.user").exists()) // User должен быть в details view
                .andExpect(jsonPath("$.user.id").value(1))
                .andExpect(jsonPath("$.user.name").value("John Doe"))
                .andExpect(jsonPath("$.user.email").value("john@example.com"));

        verify(orderService, times(1)).getOrderById(1L);
    }

    @Test
    void getOrderById_WithNonExistingId_ShouldReturnNotFound() throws Exception {
        when(orderService.getOrderById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/orders/999"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Order not found with id: 999"));

        verify(orderService, times(1)).getOrderById(999L);
    }

    @Test
    void updateOrder_WithValidData_ShouldReturnUpdatedOrder() throws Exception {
        Order updateRequest = Order.builder()
                .productName("MacBook Air")
                .amount(new BigDecimal("1299.99"))
                .status(Order.OrderStatus.PROCESSING)
                .build();

        Order updatedOrder = createTestOrder();
        updatedOrder.setProductName("MacBook Air");
        updatedOrder.setAmount(new BigDecimal("1299.99"));
        updatedOrder.setStatus(Order.OrderStatus.PROCESSING);

        when(orderService.updateOrder(eq(1L), any(Order.class))).thenReturn(updatedOrder);

        mockMvc.perform(put("/api/orders/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.productName").value("MacBook Air"))
                .andExpect(jsonPath("$.amount").value(1299.99))
                .andExpect(jsonPath("$.status").value("PROCESSING"));

        verify(orderService, times(1)).updateOrder(eq(1L), any(Order.class));
    }

    @Test
    void updateOrder_WithInvalidData_ShouldReturnBadRequest() throws Exception {
        Order invalidOrder = Order.builder()
                .productName("") // Пустое имя продукта
                .amount(new BigDecimal("-100")) // Отрицательная сумма
                .build();

        mockMvc.perform(put("/api/orders/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidOrder)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"));

        verify(orderService, never()).updateOrder(anyLong(), any(Order.class));
    }

    @Test
    void deleteOrder_ShouldReturnNoContent() throws Exception {
        doNothing().when(orderService).deleteOrder(1L);

        mockMvc.perform(delete("/api/orders/1"))
                .andExpect(status().isNoContent());

        verify(orderService, times(1)).deleteOrder(1L);
    }


    @Test
    void createOrder_WithNonExistingUser_ShouldReturnBadRequest() throws Exception {
        Order orderRequest = createTestOrderWithoutUser();

        when(orderService.createOrderForUser(eq(999L), any(Order.class)))
                .thenThrow(new IllegalArgumentException("User not found with id: 999"));

        mockMvc.perform(post("/api/orders/user/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(orderRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("User not found with id: 999"));

        verify(orderService, times(1)).createOrderForUser(eq(999L), any(Order.class));
    }
}