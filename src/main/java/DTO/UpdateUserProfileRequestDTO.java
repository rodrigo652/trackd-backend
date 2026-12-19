package DTO;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateUserProfileRequestDTO {

    @Size(max = 240, message = "A bio deve ter no máximo 240 caracteres")
    private String bio;

    @Size(max = 500, message = "A URL do avatar deve ter no máximo 500 caracteres")
    private String avatarUrl;

    @Size(max = 4, message = "Você pode selecionar no máximo 4 álbuns favoritos")
    private List<String> favoriteAlbumIds;
}
