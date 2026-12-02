package DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlbumSummaryDTO {

    private String spotifyAlbumId;
    private String albumName;
    private String artistName;
    private String coverImageUrl;
    private String releaseDate;
    private Integer totalTracks;

    public static AlbumSummaryDTO fromSpotifyAlbum(SpotifyAlbumResponse album) {
        if (album == null) {
            return null;
        }

        return AlbumSummaryDTO.builder()
                .spotifyAlbumId(album.getId())
                .albumName(album.getName())
                .artistName(album.getPrimaryArtistName())
                .coverImageUrl(album.getCoverImageUrl())
                .releaseDate(album.getReleaseDate())
                .totalTracks(album.getTotalTracks())
                .build();
    }
}

