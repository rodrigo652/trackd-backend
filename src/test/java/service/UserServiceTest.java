package service;

import DTO.SpotifyAlbumResponse;
import DTO.SpotifyArtistResponse;
import DTO.SpotifyImageResponse;
import DTO.UpdateUserProfileRequestDTO;
import DTO.UserProfileResponseDTO;
import exception.ResourceNotFoundException;
import integration.spotify.response.client.SpotifyApiClient;
import model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import repository.UserRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private SpotifyApiClient spotifyApiClient;

    @InjectMocks
    private UserService userService;

    private User user;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(UUID.randomUUID())
                .username("rodrigo")
                .email("rodrigo@example.com")
                .password("encoded")
                .bio("Apaixonado por música")
                .avatarUrl("https://img.example/avatar.png")
                .favoriteAlbumIds(new ArrayList<>(List.of("alb1", "alb2")))
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    void getPublicProfileShouldReturnExtendedFieldsAndEnrichedFavorites() {
        when(userRepository.findByUsername("rodrigo")).thenReturn(Optional.of(user));
        when(spotifyApiClient.getAlbumById("alb1")).thenReturn(
                SpotifyAlbumResponse.builder()
                        .id("alb1")
                        .name("Discovery")
                        .artists(List.of(SpotifyArtistResponse.builder().name("Daft Punk").build()))
                        .images(List.of(SpotifyImageResponse.builder().url("https://img/1.jpg").build()))
                        .build()
        );
        when(spotifyApiClient.getAlbumById("alb2")).thenReturn(
                SpotifyAlbumResponse.builder()
                        .id("alb2")
                        .name("Random Access Memories")
                        .artists(List.of(SpotifyArtistResponse.builder().name("Daft Punk").build()))
                        .images(List.of(SpotifyImageResponse.builder().url("https://img/2.jpg").build()))
                        .build()
        );

        UserProfileResponseDTO profile = userService.getPublicProfile("rodrigo");

        assertEquals("rodrigo", profile.getUsername());
        assertEquals("Apaixonado por música", profile.getBio());
        assertEquals("https://img.example/avatar.png", profile.getAvatarUrl());
        assertEquals(List.of("alb1", "alb2"), profile.getFavoriteAlbumIds());
        assertEquals(2, profile.getFavoriteAlbums().size());
        assertEquals("Discovery", profile.getFavoriteAlbums().get(0).getAlbumName());
        assertEquals("Random Access Memories", profile.getFavoriteAlbums().get(1).getAlbumName());
    }

    @Test
    void getPublicProfileShouldThrowWhenUserDoesNotExist() {
        when(userRepository.findByUsername("desconhecido")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> userService.getPublicProfile("desconhecido"));
    }

    @Test
    void updateProfileShouldUpdateBioAvatarAndOrderedFavorites() {
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(userRepository.saveAndFlush(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
        when(spotifyApiClient.getAlbumById(anyString())).thenReturn(
                SpotifyAlbumResponse.builder().id("x").name("Album").build()
        );

        UpdateUserProfileRequestDTO request = UpdateUserProfileRequestDTO.builder()
                .bio("Nova bio")
                .avatarUrl("https://img.example/new.png")
                .favoriteAlbumIds(List.of("a4", "a2", "a1", "a3"))
                .build();

        UserProfileResponseDTO updated = userService.updateProfile(user.getId(), request);

        assertEquals("Nova bio", updated.getBio());
        assertEquals("https://img.example/new.png", updated.getAvatarUrl());
        assertEquals(List.of("a4", "a2", "a1", "a3"), updated.getFavoriteAlbumIds());
    }

    @Test
    void updateProfileShouldRejectMoreThanFourFavoriteAlbums() {
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));

        UpdateUserProfileRequestDTO request = UpdateUserProfileRequestDTO.builder()
                .favoriteAlbumIds(List.of("a1", "a2", "a3", "a4", "a5"))
                .build();

        assertThrows(IllegalArgumentException.class,
                () -> userService.updateProfile(user.getId(), request));
        verify(userRepository, never()).saveAndFlush(any());
    }
}
