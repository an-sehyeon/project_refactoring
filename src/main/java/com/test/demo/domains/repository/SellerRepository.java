package com.test.demo.domains.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.test.demo.domains.entity.Seller;

public interface SellerRepository extends JpaRepository<Seller, Long> {

}
