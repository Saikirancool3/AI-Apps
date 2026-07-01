package com.stocklens.company.repository;

import com.stocklens.company.model.CachedResponse;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface CachedResponseRepository extends MongoRepository<CachedResponse, String> {
}
