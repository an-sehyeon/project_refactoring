package com.test.demo.domains.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.test.demo.domains.entity.OrderDetail;

public interface OrderDetailRepository extends JpaRepository<OrderDetail, Long>{

}
