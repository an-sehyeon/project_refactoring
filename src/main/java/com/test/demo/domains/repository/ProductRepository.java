
package com.test.demo.domains.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.test.demo.domains.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long>{

}
