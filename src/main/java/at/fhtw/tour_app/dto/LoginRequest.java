package at.fhtw.tour_app.dto;

import lombok.Data;

@Data
public class LoginRequest {
    private String username;
    private String password;
}
