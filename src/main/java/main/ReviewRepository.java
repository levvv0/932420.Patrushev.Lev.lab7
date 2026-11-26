package main;

import java.util.List;
import java.util.Optional;

public interface ReviewRepository {
    List<Review> findAll(Long productId);

    Optional<Review> findById(long id);

    Review create(ReviewRequest request);

    Optional<Review> update(long id, ReviewRequest request);

    boolean delete(long id);

    Double averageRating(long productId);
}
