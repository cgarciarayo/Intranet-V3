package es.futurespace.intranet.security;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UsernamePasswordDTO {
    @NotNull
    private String username;

    @NotNull
    private String password;

    @NotNull
    private String salt;

    @NotNull
    private String iv;
}
