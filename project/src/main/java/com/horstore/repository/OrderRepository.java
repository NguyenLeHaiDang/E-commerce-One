package com.horstore.repository;

import com.horstore.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface OrderRepository extends JpaRepository<Order, Long> {

    @Query("SELECT COALESCE(SUM(o.price),0) FROM Order o WHERE o.status='paid'")
    Double getTotalRevenue();
}