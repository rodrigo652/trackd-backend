package service;

import DTO.ReviewPayload;
import DTO.SpotifyAlbumResponse;
import DTO.SpotifyArtistResponse;
import DTO.SpotifyImageResponse;
import exception.ResourceNotFoundException;
import integration.spotify.response.client.SpotifyApiClient;
import model.Review;
import model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.AccessDeniedException;
import repository.ReviewRepository;
import repository.UserRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    @Mock
    private ReviewRepository reviewRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private SpotifyApiClient spotifyApiClient;

    @InjectMocks
    private ReviewService reviewService;

    private User author;
    private User otherUser;
    private Review review;
    private UUID reviewId;

    @BeforeEach
    void setUp() {
        author = User.builder()
                .id(UUID.randomUUID())
                .username("rodrigo")
                .email("rodrigo@example.com")
                .password("encoded")
                .build();

        otherUser = User.builder()
                .id(UUID.randomUUID())
                .username("outro")
                .email("outro@example.com")
                .password("encoded")
                .build();

        reviewId = UUID.randomUUID();
        review = new Review(
                reviewId,
                author,
                "2noRn2Aes5aoNVsU6iWThc",
                4,
                "Excelente álbum",
                LocalDateTime.now().minusDays(1),
                LocalDateTime.now().minusDays(1)
        );
    }

    @Test
    void findByUsernameShouldReturnPagedReviewsWithAlbumMetadata() {
        PageRequest pageable = PageRequest.of(0, 10);
        when(userRepository.existsByUsername("rodrigo")).thenReturn(true);
        when(reviewRepository.findByUserUsername("rodrigo", pageable))
                .thenReturn(new PageImpl<>(List.of(review), pageable, 1));

        SpotifyAlbumResponse spotifyAlbum = SpotifyAlbumResponse.builder()
                .id("2noRn2Aes5aoNVsU6iWThc")
                .name("Discovery")
                .artists(List.of(SpotifyArtistResponse.builder().name("Daft Punk").build()))
                .images(List.of(SpotifyImageResponse.builder().url("https://img.example/cover.jpg").build()))
                .build();
        when(spotifyApiClient.getAlbumById("2noRn2Aes5aoNVsU6iWThc")).thenReturn(spotifyAlbum);

        Page<ReviewPayload.UserReviewResponse> result = reviewService.findByUsername("rodrigo", pageable);

        assertEquals(1, result.getTotalElements());
        ReviewPayload.UserReviewResponse item = result.getContent().get(0);
        assertEquals(reviewId, item.id());
        assertEquals("Discovery", item.albumName());
        assertEquals("Daft Punk", item.artistName());
        assertEquals("https://img.example/cover.jpg", item.coverUrl());
        assertEquals(4, item.rating());
    }

    @Test
    void findByUsernameShouldThrowWhenUserDoesNotExist() {
        when(userRepository.existsByUsername("naoexiste")).thenReturn(false);

        assertThrows(ResourceNotFoundException.class,
                () -> reviewService.findByUsername("naoexiste", PageRequest.of(0, 10)));
    }

    @Test
    void updateReviewShouldUpdateWhenCallerIsAuthor() {
        when(reviewRepository.findById(reviewId)).thenReturn(Optional.of(review));
        when(reviewRepository.saveAndFlush(any(Review.class))).thenAnswer(inv -> inv.getArgument(0));

        ReviewPayload.UpdateReviewRequest request = new ReviewPayload.UpdateReviewRequest(5, "Obra-prima!");
        ReviewPayload.ReviewResponse updated = reviewService.updateReview(reviewId, author.getId(), request);

        assertEquals(5, updated.rating());
        assertEquals("Obra-prima!", updated.comment());
        assertEquals("rodrigo", updated.username());
    }

    @Test
    void updateReviewShouldThrowAccessDeniedWhenCallerIsNotAuthor() {
        when(reviewRepository.findById(reviewId)).thenReturn(Optional.of(review));

        ReviewPayload.UpdateReviewRequest request = new ReviewPayload.UpdateReviewRequest(1, "Tentativa indevida");

        assertThrows(AccessDeniedException.class,
                () -> reviewService.updateReview(reviewId, otherUser.getId(), request));
        verify(reviewRepository, never()).saveAndFlush(any());
    }

    @Test
    void deleteReviewShouldDeleteWhenCallerIsAuthor() {
        when(reviewRepository.findById(reviewId)).thenReturn(Optional.of(review));

        reviewService.deleteReview(reviewId, author.getId());

        verify(reviewRepository).delete(review);
        verify(reviewRepository).flush();
    }

    @Test
    void deleteReviewShouldThrowAccessDeniedWhenCallerIsNotAuthor() {
        when(reviewRepository.findById(reviewId)).thenReturn(Optional.of(review));

        assertThrows(AccessDeniedException.class,
                () -> reviewService.deleteReview(reviewId, otherUser.getId()));
        verify(reviewRepository, never()).delete(any());
    }

    @Test
    void getAlbumAverageRatingShouldReturnZeroWhenNoReviewsRemain() {
        when(reviewRepository.getAverageRatingBySpotifyAlbumId("2noRn2Aes5aoNVsU6iWThc")).thenReturn(null);

        Double avg = reviewService.getAlbumAverageRating("2noRn2Aes5aoNVsU6iWThc");

        assertEquals(0.0, avg);
    }
}
