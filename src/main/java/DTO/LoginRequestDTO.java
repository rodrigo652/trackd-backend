package DTO;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequestDTO {

    @NotBlank(message = "O e-mail ou nome de usuário é obrigatório")
    private String login;

    @NotBlank(message = "A senha é obrigatória")
    private String password;
}

