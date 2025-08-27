package org.example.model;

import org.example.model.Views;
import com.fasterxml.jackson.annotation.JsonView;
import lombok.*;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Entity
@Table(name = "orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonView({Views.OrderSummary.class, Views.UserDetails.class})
    private Long id;

    @NotBlank(message = "Product name is mandatory")
    @JsonView({Views.OrderSummary.class, Views.UserDetails.class})
    private String productName;

    @NotNull(message = "Amount is mandatory")
    @Positive(message = "Amount must be positive")
    @JsonView({Views.OrderSummary.class, Views.UserDetails.class})
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @JsonView({Views.OrderSummary.class, Views.UserDetails.class})
    private OrderStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    @JsonView(Views.OrderDetails.class)
    private User user;

    public enum OrderStatus {
        PENDING, PROCESSING, COMPLETED, CANCELLED
    }
}