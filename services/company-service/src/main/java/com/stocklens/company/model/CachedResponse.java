package com.stocklens.company.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "response_cache")
public class CachedResponse {

    @Id
    private String key;
    private String json;
    private Instant fetchedAt;

    public CachedResponse() {
    }

    public CachedResponse(String key, String json, Instant fetchedAt) {
        this.key = key;
        this.json = json;
        this.fetchedAt = fetchedAt;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getJson() {
        return json;
    }

    public void setJson(String json) {
        this.json = json;
    }

    public Instant getFetchedAt() {
        return fetchedAt;
    }

    public void setFetchedAt(Instant fetchedAt) {
        this.fetchedAt = fetchedAt;
    }
}
