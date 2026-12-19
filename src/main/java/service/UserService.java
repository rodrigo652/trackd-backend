package service;

import DTO.AlbumSummaryDTO;
import DTO.SpotifyAlbumResponse;
import DTO.UpdateUserProfileRequestDTO;
import DTO.UserProfileResponseDTO;
import exception.ResourceNotFoundException;
import integration.spotify.response.client.SpotifyApiClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import model.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import repository.UserRepository;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private static final int MAX_FAVORITE_ALBUMS = 4;

    private final UserRepository userRepository;
    private final SpotifyApiClient spotifyApiClient;

    @Transactional(readOnly = true)
    public UserProfileResponseDTO getPublicProfile(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado: " + username));

        return toProfileResponse(user);
    }

    @Transactional
    public UserProfileResponseDTO updateProfile(UUID userId, UpdateUserProfileRequestDTO request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado com id: " + userId));

        if (request.getBio() != null) {
            String normalizedBio = request.getBio().trim();
            user.setBio(normalizedBio.isEmpty() ? null : normalizedBio);
        }

        if (request.getAvatarUrl() != null) {
            String normalizedAvatar = request.getAvatarUrl().trim();
            user.setAvatarUrl(normalizedAvatar.isEmpty() ? null : normalizedAvatar);
        }

        if (request.getFavoriteAlbumIds() != null) {
            List<String> sanitizedIds = sanitizeFavoriteAlbumIds(request.getFavoriteAlbumIds());
            user.setFavoriteAlbumIds(new ArrayList<>(sanitizedIds));
        }

        User savedUser = userRepository.saveAndFlush(user);
        return toProfileResponse(savedUser);
    }

    private List<String> sanitizeFavoriteAlbumIds(List<String> rawIds) {
        LinkedHashSet<String> uniqueOrdered = new LinkedHashSet<>();
        for (String rawId : rawIds) {
            if (rawId != null && !rawId.trim().isEmpty()) {
                uniqueOrdered.add(rawId.trim());
            }
        }

        if (uniqueOrdered.size() > MAX_FAVORITE_ALBUMS) {
            throw new IllegalArgumentException("Você pode selecionar no máximo 4 álbuns favoritos");
        }

        return new ArrayList<>(uniqueOrdered);
    }

    private UserProfileResponseDTO toProfileResponse(User user) {
        List<String> favoriteIds = user.getFavoriteAlbumIds() != null
                ? List.copyOf(user.getFavoriteAlbumIds())
                : List.of();

        List<AlbumSummaryDTO> favoriteAlbums = favoriteIds.stream()
                .map(this::fetchAlbumSummarySafe)
                .filter(Objects::nonNull)
                .toList();

        return UserProfileResponseDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .bio(user.getBio())
                .avatarUrl(user.getAvatarUrl())
                .favoriteAlbumIds(favoriteIds)
                .favoriteAlbums(favoriteAlbums)
                .createdAt(user.getCreatedAt())
                .build();
    }

    private AlbumSummaryDTO fetchAlbumSummarySafe(String spotifyAlbumId) {
        try {
            SpotifyAlbumResponse album = spotifyApiClient.getAlbumById(spotifyAlbumId);
            return AlbumSummaryDTO.fromSpotifyAlbum(album);
        } catch (Exception ex) {
            log.warn("Falha ao buscar álbum favorito {} no Spotify: {}", spotifyAlbumId, ex.getMessage());
            return AlbumSummaryDTO.builder()
                    .spotifyAlbumId(spotifyAlbumId)
                    .build();
        }
    }
}
