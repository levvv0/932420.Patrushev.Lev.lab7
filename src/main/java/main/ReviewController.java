package main;

import java.net.URI;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class ReviewController {
    private final ReviewService service;

    public ReviewController(ReviewService service) {
        this.service = service;
    }

    @GetMapping("/api/reviews")
    public List<Review> all(@RequestParam(name = "product_id", required = false) Long productId) {
        return service.findAll(productId);
    }

    @GetMapping("/api/reviews/{id}")
    public Review one(@PathVariable("id") long id) {
        return service.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Отзыв не найден"));
    }

    @PostMapping("/api/reviews")
    public ResponseEntity<Review> add(@RequestBody ReviewRequest request) {
        Review review = service.create(request);
        return ResponseEntity.created(URI.create("/api/reviews/" + review.id())).body(review);
    }

    @PutMapping("/api/reviews/{id}")
    public Review change(@PathVariable("id") long id, @RequestBody ReviewRequest request) {
        return service.update(id, request)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Отзыв не найден"));
    }

    @DeleteMapping("/api/reviews/{id}")
    public ResponseEntity<Void> remove(@PathVariable("id") long id) {
        if (!service.delete(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Отзыв не найден");
        }
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/api/products/{id}/avgRating")
    public AverageRating average(@PathVariable("id") long id) {
        return new AverageRating(id, service.averageRating(id));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> invalidReview(IllegalArgumentException error) {
        return ResponseEntity.badRequest().body(Map.of("error", error.getMessage()));
    }

    public record AverageRating(@JsonProperty("product_id") long productId, Double avgRating) {
    }
}
