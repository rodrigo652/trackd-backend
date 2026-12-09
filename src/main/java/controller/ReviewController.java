package controller;

import DTO.ReviewDTO;
import DTO.ReviewPayload;
import DTO.ReviewRequestDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import service.ReviewService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping("/albums/{spotifyAlbumId}")
    public ResponseEntity<ReviewDTO> createReview(
            @AuthenticationPrincipal User authenticatedUser,
            @RequestHeader(value = "X-User-Id", required = false) UUID headerUserId,
            @PathVariable String spotifyAlbumId,
            @Valid @RequestBody ReviewRequestDTO request
    ) {
        UUID userId = authenticatedUser != null ? authenticatedUser.getId() : headerUserId;
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        ReviewDTO createdReview = reviewService.createReview(userId, spotifyAlbumId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdReview);
    }

    @GetMapping("/albums/{spotifyAlbumId}")
    public ResponseEntity<List<ReviewDTO>> getAlbumReviews(@PathVariable String spotifyAlbumId) {
        List<ReviewDTO> reviews = reviewService.getAlbumReviews(spotifyAlbumId);
        return ResponseEntity.ok(reviews);
    }

    @GetMapping("/albums/{spotifyAlbumId}/average")
    public ResponseEntity<Double> getAlbumAverageRating(@PathVariable String spotifyAlbumId) {
        Double average = reviewService.getAlbumAverageRating(spotifyAlbumId);
        return ResponseEntity.ok(average);
    }

    @GetMapping("/users/{username}")
    public ResponseEntity<Page<ReviewPayload.UserReviewResponse>> getReviewsByUsername(
            @PathVariable String username,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(reviewService.findByUsername(username, pageable));
    }

    @PutMapping("/{reviewId}")
    public ResponseEntity<ReviewPayload.ReviewResponse> updateReview(
            @AuthenticationPrincipal User authenticatedUser,
            @PathVariable UUID reviewId,
            @Valid @RequestBody ReviewPayload.UpdateReviewRequest request
    ) {
        if (authenticatedUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        return ResponseEntity.ok(reviewService.updateReview(reviewId, authenticatedUser.getId(), request));
    }

    @DeleteMapping("/{reviewId}")
    public ResponseEntity<Void> deleteReview(
            @AuthenticationPrincipal User authenticatedUser,
            @PathVariable UUID reviewId
    ) {
        if (authenticatedUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        reviewService.deleteReview(reviewId, authenticatedUser.getId());
        return ResponseEntity.noContent().build();
    }
}
