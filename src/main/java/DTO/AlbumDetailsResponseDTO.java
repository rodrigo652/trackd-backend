package DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlbumDetailsResponseDTO {

    private String spotifyAlbumId;
    private String albumName;
    private String coverImageUrl;
    private String artistName;
    private String releaseDate;
    private Integer totalTracks;
    private List<SpotifyTrackResponse> tracks;

    private Double averageRating;
    private List<ReviewDTO> userReviews;
}
