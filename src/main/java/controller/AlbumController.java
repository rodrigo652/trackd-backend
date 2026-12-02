package controller;

import DTO.AlbumDetailsResponseDTO;
import DTO.AlbumSummaryDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import service.AlbumService;

import java.util.List;

@RestController
@RequestMapping("/api/albums")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AlbumController {

    private final AlbumService albumService;

    @GetMapping("/search")
    public ResponseEntity<List<AlbumSummaryDTO>> searchAlbums(
            @RequestParam("q") String query,
            @RequestParam(value = "limit", defaultValue = "10") int limit
    ) {
        List<AlbumSummaryDTO> albums = albumService.searchAlbums(query, limit);
        return ResponseEntity.ok(albums);
    }

    @GetMapping("/{spotifyAlbumId}")
    public ResponseEntity<AlbumDetailsResponseDTO> getAlbumDetails(@PathVariable String spotifyAlbumId) {
        AlbumDetailsResponseDTO albumDetails = albumService.getAlbumDetails(spotifyAlbumId);
        return ResponseEntity.ok(albumDetails);
    }
}

