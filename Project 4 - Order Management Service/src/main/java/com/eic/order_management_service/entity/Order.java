package com.eic.order_management_service.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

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
    @Column(name = "orderitems_id")
    @JdbcTypeCode(SqlTypes.JSON) 
    // MySQL has no array type, so JSON is how you store an array
    // It tells Hibernate "Treat this field as JSON in the DB"
    // When saving, it converts the list into JSON text - the column type MySQL creates is JSON
    // When loading, it reads the JSON text from the column and converts it back into a List <Long>
    private List <Long> orderItemIds = new ArrayList<>();
    //
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true) // Inverse side - mapped by "order" field in OrderItem
    private List <OrderItem> orderItems =  new ArrayList<>(); // This field is just there for ORM purpose, the DB doesn't actually store it physically
    //
    private String referenceId;
    private LocalDateTime paymentAt;
    //
    @Version
    private Long version;
    //
    public void addItem(OrderItem item)
    {
        item.setOrder(this);
        orderItems.add(item);
    }
    //
    public void assignOrderItemId(OrderItem orderItem)
    {
        orderItemIds.add(orderItem.getId());
    }
}
