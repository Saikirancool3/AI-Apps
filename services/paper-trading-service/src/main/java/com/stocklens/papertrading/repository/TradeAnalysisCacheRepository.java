package com.stocklens.papertrading.repository;

import com.stocklens.papertrading.model.TradeAnalysisCache;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface TradeAnalysisCacheRepository extends MongoRepository<TradeAnalysisCache, String> {
}
