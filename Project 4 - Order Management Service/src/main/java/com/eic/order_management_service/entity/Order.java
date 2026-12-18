package com.eic.order_management_service.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
public class Order
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String customerEmail;
    @Enumerated(EnumType.STRING)
    private OrderStatus orderStatus = OrderStatus.CREATED;
    private BigDecimal totalAmount =  BigDecimal.ZERO;
    @CreationTimestamp
    private LocalDateTime createdAt;
    @UpdateTimestamp
    private LocalDateTime updatedAt;
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true) // Inverse side - mapped by "order" field in OrderItem
    private List <OrderItem> orderItems =  new ArrayList<>();
    //
    private String referenceId;
    private LocalDateTime paymentAt;
    @Version
    private Long version;
    //
    public void addItem(OrderItem item)
    {
        item.setOrder(this);
        orderItems.add(item);
    }
}
