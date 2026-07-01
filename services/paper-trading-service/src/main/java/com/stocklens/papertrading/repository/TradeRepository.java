package com.stocklens.papertrading.repository;

import com.stocklens.papertrading.model.Trade;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface TradeRepository extends MongoRepository<Trade, String> {
    List<Trade> findAllByOrderByExecutedAtDesc();
}
