package service;

import DTO.AlbumDetailsResponseDTO;
import DTO.AlbumSummaryDTO;
import DTO.ReviewDTO;
import DTO.SpotifyAlbumResponse;
import DTO.SpotifySearchResponse;
import integration.spotify.response.client.SpotifyApiClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AlbumService {

    private final SpotifyApiClient spotifyApiClient;
    private final ReviewService reviewService;

    /**
     * Pesquisa álbuns no Spotify e retorna uma lista simplificada para o catálogo/cards.
     *
     * @param query Termo de pesquisa (nome do álbum ou artista)
     * @param limit Quantidade máxima de resultados
     * @return Lista de resumos de álbuns encontrados
     */
    public List<AlbumSummaryDTO> searchAlbums(String query, int limit) {
        if (query == null || query.trim().isEmpty()) {
            return Collections.emptyList();
        }

        SpotifySearchResponse response = spotifyApiClient.searchAlbums(query.trim(), limit);
        if (response == null || response.getAlbums() == null || response.getAlbums().getItems() == null) {
            return Collections.emptyList();
        }

        return response.getAlbums().getItems().stream()
                .map(AlbumSummaryDTO::fromSpotifyAlbum)
                .collect(Collectors.toList());
    }

    /**
     * Busca os dados completos do álbum no Spotify e combina com as avaliações
     * e a média de notas registradas pelos usuários na base local do Trackd.
     *
     * @param spotifyAlbumId ID do álbum no Spotify
     * @return AlbumDetailsResponseDTO com detalhes do Spotify + reviews da comunidade
     */
    public AlbumDetailsResponseDTO getAlbumDetails(String spotifyAlbumId) {
        SpotifyAlbumResponse spotifyAlbum = spotifyApiClient.getAlbumById(spotifyAlbumId);

        List<ReviewDTO> reviews = reviewService.getAlbumReviews(spotifyAlbumId);
        Double averageRating = reviewService.getAlbumAverageRating(spotifyAlbumId);

        return AlbumDetailsResponseDTO.builder()
                .spotifyAlbumId(spotifyAlbum.getId())
                .albumName(spotifyAlbum.getName())
                .coverImageUrl(spotifyAlbum.getCoverImageUrl())
                .artistName(spotifyAlbum.getPrimaryArtistName())
                .releaseDate(spotifyAlbum.getReleaseDate())
                .totalTracks(spotifyAlbum.getTotalTracks())
                .tracks(spotifyAlbum.getTrackList())
                .averageRating(averageRating != null ? averageRating : 0.0)
                .userReviews(reviews)
                .build();
    }
}

