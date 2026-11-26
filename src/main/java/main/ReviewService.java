package main;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

@Service
public class ReviewService {
    private final ReviewRepository repository;

    public ReviewService(ReviewRepository repository) {
        this.repository = repository;
    }

    public List<Review> findAll(Long productId) {
        return repository.findAll(productId);
    }

    public Optional<Review> findById(long id) {
        return repository.findById(id);
    }

    public Review create(ReviewRequest request) {
        validate(request);
        return repository.create(request);
    }

    public Optional<Review> update(long id, ReviewRequest request) {
        validate(request);
        return repository.update(id, request);
    }

    public boolean delete(long id) {
        return repository.delete(id);
    }

    public Double averageRating(long productId) {
        return repository.averageRating(productId);
    }

    private void validate(ReviewRequest request) {
        if (request == null || request.productId() == null || request.productId() <= 0 ||
                request.rating() == null || request.rating() < 1 || request.rating() > 5 ||
                request.comment() == null || request.comment().isBlank()) {
            throw new IllegalArgumentException("Укажите product_id, оценку от 1 до 5 и текст отзыва");
        }
    }
}
