package service;

import DTO.ReviewDTO;
import DTO.ReviewRequestDTO;
import exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import model.Review;
import model.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import repository.ReviewRepository;
import repository.UserRepository;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;

    @Transactional
    public ReviewDTO createReview(UUID userId, String spotifyAlbumId, ReviewRequestDTO request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado com id: " + userId));

        boolean alreadyReviewed = reviewRepository.existsByUserIdAndSpotifyAlbumId(userId, spotifyAlbumId);
        if (alreadyReviewed) {
            throw new IllegalArgumentException("Você já avaliou este álbum");
        }

        if (request.getRating() < 1 || request.getRating() > 5) {
            throw new IllegalArgumentException("A nota deve ser entre 1 e 5");
        }

        Review review = new Review();
        review.setUser(user);
        review.setSpotifyAlbumId(spotifyAlbumId);
        review.setRating(request.getRating());
        review.setComment(request.getComment());

        Review savedReview = reviewRepository.save(review);

        return ReviewDTO.fromEntity(savedReview);
    }

    @Transactional(readOnly = true)
    public List<ReviewDTO> getAlbumReviews(String spotifyAlbumId) {
        List<Review> reviews = reviewRepository.findBySpotifyAlbumId(spotifyAlbumId);

        return reviews.stream()
                .map(ReviewDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Double getAlbumAverageRating(String spotifyAlbumId) {
        Double average = reviewRepository.getAverageRatingBySpotifyAlbumId(spotifyAlbumId);

        return average != null ? average : 0.0;
    }

}
