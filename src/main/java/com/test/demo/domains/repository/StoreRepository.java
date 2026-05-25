package com.test.demo.domains.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.test.demo.domains.entity.Store;

public interface StoreRepository extends JpaRepository<Store, Long>{

}
