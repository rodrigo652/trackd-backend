package controller;

import DTO.UpdateUserProfileRequestDTO;
import DTO.UserProfileResponseDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import model.User;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import service.UserService;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class UserController {

    private final UserService userService;

    @GetMapping("/{username}")
    public ResponseEntity<UserProfileResponseDTO> getPublicProfile(@PathVariable String username) {
        return ResponseEntity.ok(userService.getPublicProfile(username));
    }

    @PatchMapping("/me")
    public ResponseEntity<UserProfileResponseDTO> updateMyProfile(
            @AuthenticationPrincipal User authenticatedUser,
            @Valid @RequestBody UpdateUserProfileRequestDTO request
    ) {
        if (authenticatedUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        return ResponseEntity.ok(userService.updateProfile(authenticatedUser.getId(), request));
    }
}
