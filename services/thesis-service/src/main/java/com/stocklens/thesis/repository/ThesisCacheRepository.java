package com.stocklens.thesis.repository;

import com.stocklens.thesis.model.ThesisCache;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ThesisCacheRepository extends MongoRepository<ThesisCache, String> {
}
