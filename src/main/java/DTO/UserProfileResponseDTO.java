package DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileResponseDTO {

    private UUID id;
    private String username;
    private String bio;
    private String avatarUrl;
    private List<String> favoriteAlbumIds;
    private List<AlbumSummaryDTO> favoriteAlbums;
    private LocalDateTime createdAt;
}
