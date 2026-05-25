package com.test.demo.domains.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.test.demo.domains.entity.OrderInfo;

public interface OrderInfoRepository extends JpaRepository<OrderInfo, Long>{

}
