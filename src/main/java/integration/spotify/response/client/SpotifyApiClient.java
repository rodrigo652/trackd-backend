package integration.spotify.response.client;

import DTO.SpotifyAlbumResponse;
import DTO.SpotifySearchResponse;
import DTO.SpotifyTrackResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Collections;

@Service
public class SpotifyApiClient {

    @Value("${spotify.api-url:https://api.spotify.com/v1}")
    private String apiUrl;

    private final SpotifyAuthClient spotifyAuthClient;
    private final RestTemplate restTemplate;

    public SpotifyApiClient(SpotifyAuthClient spotifyAuthClient) {
        this.spotifyAuthClient = spotifyAuthClient;
        this.restTemplate = new RestTemplate();
    }

    /**
     * Busca os detalhes de um álbum na API do Spotify pelo seu Spotify Album ID.
     *
     * @param spotifyAlbumId O ID do álbum no Spotify (ex: "4aawyAB9vmqN3uQ7FjRGTy")
     * @return SpotifyAlbumResponse contendo dados do álbum, faixas, artistas e imagens
     */
    public SpotifyAlbumResponse getAlbumById(String spotifyAlbumId) {
        String url = apiUrl + "/albums/" + spotifyAlbumId;

        HttpHeaders headers = createAuthHeaders();
        HttpEntity<Void> requestEntity = new HttpEntity<>(headers);

        ResponseEntity<SpotifyAlbumResponse> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                requestEntity,
                SpotifyAlbumResponse.class
        );

        return response.getBody();
    }

    /**
     * Busca os detalhes de uma faixa na API do Spotify pelo seu Spotify Track ID.
     *
     * @param spotifyTrackId O ID da faixa no Spotify
     * @return SpotifyTrackResponse contendo informações da música, duração, artistas, etc.
     */
    public SpotifyTrackResponse getTrackById(String spotifyTrackId) {
        String url = apiUrl + "/tracks/" + spotifyTrackId;

        HttpHeaders headers = createAuthHeaders();
        HttpEntity<Void> requestEntity = new HttpEntity<>(headers);

        ResponseEntity<SpotifyTrackResponse> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                requestEntity,
                SpotifyTrackResponse.class
        );

        return response.getBody();
    }

    /**
     * Pesquisa álbuns na API do Spotify por termo de busca (nome do álbum ou artista).
     *
     * @param query Termo de pesquisa (ex: "Daft Punk", "Abbey Road")
     * @param limit Quantidade máxima de resultados (1 a 10 conforme limite atual da API do Spotify)
     * @return SpotifySearchResponse contendo a paginação de álbuns encontrados
     */
    public SpotifySearchResponse searchAlbums(String query, int limit) {
        String url = UriComponentsBuilder.fromUriString(apiUrl + "/search")
                .queryParam("q", query)
                .queryParam("type", "album")
                .queryParam("limit", Math.min(Math.max(limit, 1), 10))
                .toUriString();

        HttpHeaders headers = createAuthHeaders();
        HttpEntity<Void> requestEntity = new HttpEntity<>(headers);

        ResponseEntity<SpotifySearchResponse> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                requestEntity,
                SpotifySearchResponse.class
        );

        return response.getBody();
    }

    /**
     * Cria os cabeçalhos HTTP necessários para autenticação na API do Spotify,
     * incluindo o Bearer Token obtido através do SpotifyAuthClient.
     */
    private HttpHeaders createAuthHeaders() {
        HttpHeaders headers = new HttpHeaders();
        String token = spotifyAuthClient.getAccessToken();
        headers.setBearerAuth(token);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        return headers;
    }
}

