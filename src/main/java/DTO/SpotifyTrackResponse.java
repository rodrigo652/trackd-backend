package DTO;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class SpotifyTrackResponse {

    private String id;
    private String name;

    @JsonProperty("track_number")
    private Integer trackNumber;

    @JsonProperty("disc_number")
    private Integer discNumber;

    @JsonProperty("duration_ms")
    private Long durationMs;

    private Boolean explicit;

    @JsonProperty("preview_url")
    private String previewUrl;

    private String uri;
    private String href;
    private Integer popularity;

    @JsonProperty("is_playable")
    private Boolean isPlayable;

    private List<SpotifyArtistResponse> artists;

    @JsonProperty("external_urls")
    private Map<String, String> externalUrls;

    /**
     * Retorna o nome do primeiro artista da faixa, se disponível.
     */
    public String getPrimaryArtistName() {
        if (artists != null && !artists.isEmpty()) {
            return artists.get(0).getName();
        }
        return null;
    }
}

