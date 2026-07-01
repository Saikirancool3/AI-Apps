package com.stocklens.watchlist.repository;

import com.stocklens.watchlist.model.WatchlistItem;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface WatchlistItemRepository extends MongoRepository<WatchlistItem, String> {
}
