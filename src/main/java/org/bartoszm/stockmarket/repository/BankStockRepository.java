package org.bartoszm.stockmarket.repository;

import org.bartoszm.stockmarket.entity.BankStock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BankStockRepository extends JpaRepository<BankStock, String> {
}