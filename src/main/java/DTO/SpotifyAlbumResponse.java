package DTO;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class SpotifyAlbumResponse {

    private String id;
    private String name;

    @JsonProperty("album_type")
    private String albumType;

    @JsonProperty("total_tracks")
    private Integer totalTracks;

    @JsonProperty("release_date")
    private String releaseDate;

    @JsonProperty("release_date_precision")
    private String releaseDatePrecision;

    private List<SpotifyArtistResponse> artists;
    private List<SpotifyImageResponse> images;
    private SpotifyTracksPagingResponse tracks;

    private List<String> genres;
    private String label;
    private Integer popularity;
    private String uri;
    private String href;

    @JsonProperty("external_urls")
    private Map<String, String> externalUrls;

    /**
     * Retorna o nome do artista principal (primeiro da lista de artistas).
     */
    public String getPrimaryArtistName() {
        if (artists != null && !artists.isEmpty()) {
            return artists.get(0).getName();
        }
        return null;
    }

    /**
     * Retorna a URL da capa do álbum (primeira imagem da lista, normalmente a de maior resolução).
     */
    public String getCoverImageUrl() {
        if (images != null && !images.isEmpty()) {
            return images.get(0).getUrl();
        }
        return null;
    }

    /**
     * Retorna a lista de faixas do álbum a partir da paginação de faixas.
     */
    public List<SpotifyTrackResponse> getTrackList() {
        if (tracks != null && tracks.getItems() != null) {
            return tracks.getItems();
        }
        return Collections.emptyList();
    }
}

