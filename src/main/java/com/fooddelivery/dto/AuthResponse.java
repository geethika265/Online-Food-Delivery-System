package com.fooddelivery.dto;

import com.fooddelivery.model.UserAccount;

public class AuthResponse {

    private String message;
    private UserAccount user;

    public AuthResponse(String message, UserAccount user) {
        this.message = message;
        this.user = user;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public UserAccount getUser() {
        return user;
    }

    public void setUser(UserAccount user) {
        this.user = user;
    }
}
