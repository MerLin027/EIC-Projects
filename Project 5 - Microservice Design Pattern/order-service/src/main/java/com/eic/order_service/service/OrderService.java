package com.eic.order_service.service;

import com.eic.order_service.dto.OrderItemRequest;
import com.eic.order_service.dto.OrderRequest;
import com.eic.order_service.dto.OrderResponse;
import com.eic.order_service.dto.UpdateOrderStatusRequest;
import com.eic.order_service.entity.Order;
import com.eic.order_service.entity.OrderItem;
import com.eic.order_service.entity.OrderStatus;
import com.eic.order_service.exception.InvalidStateTransitionException;
import com.eic.order_service.exception.OrderNotFoundException;
import com.eic.order_service.mapper.OrderMapper;
import com.eic.order_service.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static com.eic.order_service.constants.AppConstants.ADMIN;
import static com.eic.order_service.constants.AppConstants.ROLE_PREFIX;

/**
 * Business logic for orders: creation, pricing, lookups and status changes.
 * <p>
 * Every status change is checked against {@link OrderStatus#canTransitionTo(OrderStatus)}.
 * Payment and cancellation have their own methods, so {@link #updateStatus} only handles shipping and delivery.
 */
@Service
@RequiredArgsConstructor
public class OrderService
{
    private final OrderRepository repository;
    private final OrderMapper mapper;
    //
    /**
     * Creates a new order in CREATED status for the logged-in user.
     * The customer email comes from the authenticated user, not from the request body.
     * Each item's line total is {@code unitPrice * quantity}, and the order total is the sum of the line totals.
     *
     * @param request        at least one order item
     * @param customerEmail  email of the logged-in user, taken from the token
     * @return the saved order, with generated ids and timestamps
     */
    @Transactional
    public OrderResponse create(OrderRequest request, String customerEmail)
    {
        Order order = mapper.toEntity(request);
        order.setCustomerEmail(customerEmail);
        BigDecimal total = BigDecimal.ZERO;
        // For each OrderItem, calculate lineTotal, assign order_id to the OrderItem and add the OrderItem to the list in Order
        // Also calculate total for Order
        for(OrderItemRequest orderItemRequest : request.orderItems())
        {
            OrderItem orderItem = mapper.toEntity(orderItemRequest);
            BigDecimal lineTotal = orderItem.getUnitPrice().multiply(BigDecimal.valueOf(orderItem.getQuantity()));
            orderItem.setLineTotal(lineTotal);
            order.addItem(orderItem);
            total = total.add(lineTotal);
        }
        order.setTotalAmount(total);
        order = repository.save(order);
        // For each OrderItem, add the OrderItem's id to the OrderItemIds list in Order
        for(OrderItem orderItem : order.getOrderItems())
        {
            order.assignOrderItemId(orderItem);
        }
        // No need to save, Hibernate saves it automatically before commit
        return mapper.toResponse(order);
        // 1 - OrderRequest -> Order
        // 2 - For each loop over List <OrderItemRequest>
        // 3 - OrderItemRequest -> OrderItem
        // 4 - Calculate and set lineTotal
        // 5 - addItem does 2 things -> sets the respective Order for orderItem, adds orderItem to the order's list
        // 6 - Calculate lineTotals from all orderItems and then set totalAmount
        // 7 - Save the Order -> cascade saves all its OrderItems too, so the DB generates their ids
        // 8 - For each saved OrderItem, add its id to orderItemIds in Order (ids exist only after the save)
        // 9 - No second save needed -> Order is managed, so Hibernate's dirty checking updates the orderitems_id column before commit
        // 10 - Order -> OrderResponse (orderItemIds is not exposed, it is only visible in the DB)
    }
    //
    /**
     * Returns one page of orders. Admins see every order; other users see only their own.
     */
    @Transactional(readOnly = true)
    public Page <OrderResponse> getAll(Pageable pageable, Authentication authentication)
    {
        Page<Order> orders = isAdmin(authentication)
                ? repository.findAll(pageable)
                : repository.findByCustomerEmail(authentication.getName(), pageable);
        return orders.map(mapper::toResponse);
    }
    //
    @Transactional(readOnly = true)
    public OrderResponse getById(Long id, Authentication authentication) throws OrderNotFoundException
    {
        return mapper.toResponse(findOwnOrder(id, authentication));
    }
    //
    /**
     * Moves an order to the requested status, which in practice is SHIPPED or DELIVERED.
     *
     * @throws OrderNotFoundException if no order has this id
     * @throws InvalidStateTransitionException if the target is PAID or CANCELLED (they have their own endpoints),
     *         or if the move skips a step, goes backwards, or starts from a terminal status
     */
    @Transactional
    public OrderResponse updateStatus(Long id, UpdateOrderStatusRequest request)
            throws OrderNotFoundException, InvalidStateTransitionException
    {
        Order order = findOrder(id);
        OrderStatus current = order.getOrderStatus();
        OrderStatus target = request.orderStatus();
        if(target == OrderStatus.CANCELLED)
            throw new InvalidStateTransitionException("To cancel your order, visit /cancel");
        if(target == OrderStatus.PAID)
            throw new InvalidStateTransitionException("To make payment, visit /pay");
        if(!current.canTransitionTo(target))
        {
            throw new InvalidStateTransitionException("Invalid state transition: " + current + " -> " + target);
        }
        order.setOrderStatus(target);
        return mapper.toResponse(repository.save(order));
    }
    //
    /**
     * Simulates a successful payment: moves the order from CREATED to PAID and records
     * a random UUID as the payment reference along with the payment time.
     *
     * @throws OrderNotFoundException if no order has this id, or it belongs to another user
     * @throws InvalidStateTransitionException if the order is not in CREATED status
     */
    @Transactional
    public OrderResponse updatePaymentStatus(Long id, Authentication authentication) throws OrderNotFoundException, InvalidStateTransitionException
    {
        Order order = findOwnOrder(id, authentication);
        OrderStatus current = order.getOrderStatus();
        OrderStatus target = OrderStatus.PAID;
        if(!current.canTransitionTo(target))
        {
            if(current == target)
                throw new InvalidStateTransitionException("Payment not allowed: order is already PAID");
            throw new InvalidStateTransitionException("Invalid state transition: " + current + " -> " + target);
        }
        order.setOrderStatus(target);
        order.setReferenceId(UUID.randomUUID().toString());
        order.setPaymentAt(LocalDateTime.now());
        return mapper.toResponse(repository.save(order));
    }
    //
    /**
     * Cancels an order. Only orders still in CREATED status can be cancelled.
     *
     * @throws OrderNotFoundException if no order has this id, or it belongs to another user
     * @throws InvalidStateTransitionException if the order is not in CREATED status
     */
    @Transactional
    public OrderResponse cancel(Long id, Authentication authentication) throws OrderNotFoundException, InvalidStateTransitionException
    {
        Order order = findOwnOrder(id, authentication);
        OrderStatus current = order.getOrderStatus();
        OrderStatus target = OrderStatus.CANCELLED;
        if(!current.canTransitionTo(target))
            throw new InvalidStateTransitionException("Invalid state transition: " + current + " -> " + target);
        order.setOrderStatus(target);
        return mapper.toResponse(repository.save(order));
    }
    //
    private Order findOrder (Long id) throws OrderNotFoundException
    {
        return repository.findById(id).orElseThrow(() ->
                new OrderNotFoundException("Order with id " + id + " not found"));
    }
    //
    private boolean isAdmin(Authentication authentication)
    {
        return authentication.getAuthorities()
                .stream()
                .anyMatch(authority -> (ROLE_PREFIX + ADMIN).equals(authority.getAuthority())); // "ROLE_ADMIN"
    }
    //
    /**
     * Loads an order the caller is allowed to access: admins can access any order, other users only their own.
     * Someone else's order is reported as not found, so users can't discover which ids exist.
     */
    private Order findOwnOrder(Long id, Authentication authentication)
    {
        Order order = findOrder(id);
        if(!isAdmin(authentication) && !order.getCustomerEmail().equals(authentication.getName()))
            throw new OrderNotFoundException("Order with id " + id + " not found");
        return order;
    }
}
