package com.stocklens.papertrading.repository;

import com.stocklens.papertrading.model.Portfolio;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface PortfolioRepository extends MongoRepository<Portfolio, String> {
}
