package com.stocklens.company.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.stocklens.company.config.FinnhubProperties;
import com.stocklens.company.model.CachedResponse;
import com.stocklens.company.repository.CachedResponseRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;
import java.util.function.Supplier;

@Service
public class ResponseCacheService {

    private final CachedResponseRepository repository;
    private final ObjectMapper objectMapper;
    private final FinnhubProperties finnhubProperties;

    public ResponseCacheService(CachedResponseRepository repository, ObjectMapper objectMapper,
                                 FinnhubProperties finnhubProperties) {
        this.repository = repository;
        this.objectMapper = objectMapper;
        this.finnhubProperties = finnhubProperties;
    }

    public <T> T getOrFetch(String key, Class<T> type, Supplier<T> fetcher) {
        Optional<CachedResponse> cached = repository.findById(key);
        if (cached.isPresent() && isFresh(cached.get())) {
            try {
                return objectMapper.readValue(cached.get().getJson(), type);
            } catch (Exception e) {
                // fall through and refetch on any deserialization issue
            }
        }
        T value = fetcher.get();
        try {
            String json = objectMapper.writeValueAsString(value);
            repository.save(new CachedResponse(key, json, Instant.now()));
        } catch (Exception e) {
            // caching is best-effort; still return the freshly fetched value
        }
        return value;
    }

    private boolean isFresh(CachedResponse response) {
        return response.getFetchedAt()
                .plusSeconds(finnhubProperties.getCacheTtlSeconds())
                .isAfter(Instant.now());
    }
}
