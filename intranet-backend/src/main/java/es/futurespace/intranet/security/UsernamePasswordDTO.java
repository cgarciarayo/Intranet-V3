package es.futurespace.intranet.security;

import lombok.Data;

@Data
public class UsernamePasswordDTO {
    private String username;
    private String password;

    private String seed;
}
