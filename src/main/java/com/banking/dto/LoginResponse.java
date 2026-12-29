package com.banking.dto;

public class LoginResponse {

    private String message;
    private String email;
    private String token;

    public LoginResponse(String message, String email,String token) {
        this.message = message;
        this.email = email;
        this.token=token;
    }

    public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getMessage() {
        return message;
    }

    public String getEmail() {
        return email;
    }
}