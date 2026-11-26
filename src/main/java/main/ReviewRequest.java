package main;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ReviewRequest(
        @JsonProperty("product_id") Long productId,
        Integer rating,
        String comment
) {
}
