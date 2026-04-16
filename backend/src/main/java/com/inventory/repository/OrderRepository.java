package com.inventory.repository;

import com.inventory.entity.AppOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository extends JpaRepository<AppOrder, Long> {
}
