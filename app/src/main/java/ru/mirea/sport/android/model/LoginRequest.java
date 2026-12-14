package ru.mirea.sport.android.model;

public class LoginRequest {
    public String email;
    public String password;
    public String clientType = "NATIVE";

    public LoginRequest(String email, String password) {
        this.email = email;
        this.password = password;
    }
}