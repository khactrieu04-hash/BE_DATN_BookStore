package com.devsoga.BookStore_V2.repositories;

import com.devsoga.BookStore_V2.enties.ReturnExchange;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;

public interface ReturnExchangeRepository extends JpaRepository<ReturnExchange, Long> {
    Optional<ReturnExchange> findByReturnExchangeCode(String code);
    List<ReturnExchange> findByOrderCode(String orderCode);
}
