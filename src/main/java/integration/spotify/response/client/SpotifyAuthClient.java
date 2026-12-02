package integration.spotify.response.client;

import integration.spotify.response.SpotifyTokenResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.Base64;

@Service
public class SpotifyAuthClient {

    @Value("${spotify.client-id}")
    private String clientId;

    @Value("${spotify.client-secret}")
    private String clientSecret;

    @Value("${spotify.auth-url}")
    private String authUrl;

    private final RestTemplate restTemplate;

    private String currentAccessToken;
    private LocalDateTime tokenExpirationTime;

    public SpotifyAuthClient() {
        this.restTemplate = new RestTemplate();
    }

    public String getAccessToken() {
        if(currentAccessToken != null && tokenExpirationTime != null && LocalDateTime.now().isBefore(tokenExpirationTime)) {
            return currentAccessToken;
        }

        fetchNewToken();
        return currentAccessToken;
    }

    private void fetchNewToken() {
        // O Spotify exige "Basic Auth" codificado em Base64
        String credentials = clientId + ":" + clientSecret;
        String encodedCredentials = Base64.getEncoder().encodeToString(credentials.getBytes());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        headers.set("Authorization", "Basic " + encodedCredentials);

        // Body obrigatório para o fluxo de "Client Credentials"
        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("grant_type", "client_credentials");

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);

        ResponseEntity<SpotifyTokenResponse> response = restTemplate.postForEntity(
                authUrl,
                request,
                SpotifyTokenResponse.class
        );

        if (response.getBody() != null) {
            this.currentAccessToken = response.getBody().getAccessToken();
            // Subtraímos 5 minutos (300 segundos) do tempo limite como margem de segurança
            this.tokenExpirationTime = LocalDateTime.now().plusSeconds(response.getBody().getExpiresIn() - 300);
        } else {
            throw new RuntimeException("Falha ao obter o token de acesso do Spotify");
        }
    }

}
