package main;

import com.fasterxml.jackson.annotation.JsonProperty;

public record Review(
        long id,
        @JsonProperty("product_id") long productId,
        int rating,
        String comment,
        @JsonProperty("created_at") String createdAt
) {
}
