package com.stocklens.watchlist.controller;

import com.stocklens.watchlist.dto.WatchlistItemDto;
import com.stocklens.watchlist.model.WatchlistItem;
import com.stocklens.watchlist.repository.WatchlistItemRepository;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;

@RestController
@CrossOrigin(origins = "*")
public class WatchlistController {

    private final WatchlistItemRepository repository;

    public WatchlistController(WatchlistItemRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/api/watchlist")
    public List<WatchlistItem> list() {
        return repository.findAll();
    }

    @PostMapping("/api/watchlist")
    public WatchlistItem add(@RequestBody WatchlistItemDto dto) {
        WatchlistItem item = new WatchlistItem(dto.ticker().toUpperCase(), dto.companyName(), Instant.now());
        return repository.save(item);
    }

    @DeleteMapping("/api/watchlist/{ticker}")
    public void remove(@PathVariable String ticker) {
        repository.deleteById(ticker.toUpperCase());
    }
}
