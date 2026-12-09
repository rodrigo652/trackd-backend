package DTO;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.UUID;

public class ReviewPayload {

    public record UpdateReviewRequest(
            @NotNull(message = "A nota é obrigatória")
            @Min(value = 1, message = "A nota mínima é 1")
            @Max(value = 5, message = "A nota máxima é 5")
            Integer rating,

            @Size(max = 2000, message = "O comentário deve ter no máximo 2000 caracteres")
            String comment
    ) {}

    public record ReviewResponse(
            UUID id,
            String spotifyAlbumId,
            String username,
            Integer rating,
            String comment,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {}

    public record UserReviewResponse(
            UUID id,
            String spotifyAlbumId,
            String albumName,
            String artistName,
            String coverUrl,
            Integer rating,
            String comment,
            LocalDateTime createdAt
    ) {}
}
