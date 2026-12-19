package service;

import DTO.ReviewDTO;
import DTO.ReviewPayload;
import DTO.ReviewRequestDTO;
import DTO.SpotifyAlbumResponse;
import exception.ResourceNotFoundException;
import integration.spotify.response.client.SpotifyApiClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import model.Review;
import model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import repository.ReviewRepository;
import repository.UserRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final SpotifyApiClient spotifyApiClient;

    @Transactional(readOnly = true)
    public Page<ReviewPayload.UserReviewResponse> findByUsername(String username, Pageable pageable) {
        if (!userRepository.existsByUsername(username)) {
            throw new ResourceNotFoundException("Usuário não encontrado: " + username);
        }

        Map<String, SpotifyAlbumResponse> albumCache = new HashMap<>();
        return reviewRepository.findByUserUsername(username, pageable)
                .map(review -> toUserReviewResponse(review, albumCache));
    }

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

    @Transactional
    public ReviewPayload.ReviewResponse updateReview(
            UUID reviewId,
            UUID userId,
            ReviewPayload.UpdateReviewRequest request
    ) {
        Review review = findReviewAndValidateOwner(reviewId, userId);

        review.setRating(request.rating());
        review.setComment(request.comment());

        Review updatedReview = reviewRepository.saveAndFlush(review);

        return new ReviewPayload.ReviewResponse(
                updatedReview.getId(),
                updatedReview.getSpotifyAlbumId(),
                updatedReview.getUser().getUsername(),
                updatedReview.getRating(),
                updatedReview.getComment(),
                updatedReview.getCreatedAt(),
                updatedReview.getUpdatedAt()
        );
    }

    @Transactional
    public void deleteReview(UUID reviewId, UUID userId) {
        Review review = findReviewAndValidateOwner(reviewId, userId);
        reviewRepository.delete(review);
        reviewRepository.flush();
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

    private Review findReviewAndValidateOwner(UUID reviewId, UUID userId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Avaliação não encontrada com id: " + reviewId));

        if (!review.getUser().getId().equals(userId)) {
            throw new AccessDeniedException("Você não tem permissão para alterar ou excluir esta avaliação");
        }

        return review;
    }

    private ReviewPayload.UserReviewResponse toUserReviewResponse(
            Review review,
            Map<String, SpotifyAlbumResponse> albumCache
    ) {
        SpotifyAlbumResponse album = albumCache.computeIfAbsent(review.getSpotifyAlbumId(), albumId -> {
            try {
                return spotifyApiClient.getAlbumById(albumId);
            } catch (Exception ex) {
                log.warn("Falha ao buscar metadados do álbum {} no Spotify: {}", albumId, ex.getMessage());
                return null;
            }
        });

        String albumName = album != null ? album.getName() : null;
        String artistName = album != null ? album.getPrimaryArtistName() : null;
        String coverUrl = album != null ? album.getCoverImageUrl() : null;

        return new ReviewPayload.UserReviewResponse(
                review.getId(),
                review.getSpotifyAlbumId(),
                albumName,
                artistName,
                coverUrl,
                review.getRating(),
                review.getComment(),
                review.getCreatedAt()
        );
    }
}
