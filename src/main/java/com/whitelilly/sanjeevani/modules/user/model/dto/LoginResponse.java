package com.whitelilly.sanjeevani.modules.user.model.dto;

import com.whitelilly.sanjeevani.modules.user.model.entity.User;
import lombok.Data;

@Data
public class LoginResponse {
    private String token;
    private String tokenType = "Bearer";
    private UserDTO user;

    public LoginResponse(String token, User user) {
        this.token = token;
        this.user = new UserDTO(user);
    }
}