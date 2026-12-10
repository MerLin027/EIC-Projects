package com.eic.order_management_service.repository;

import com.eic.order_management_service.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository <Order, Long>
{
}
