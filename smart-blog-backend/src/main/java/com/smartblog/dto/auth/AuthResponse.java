package com.smartblog.dto.auth;

import java.util.Set;

public class AuthResponse {
  private String accessToken;
  private String tokenType;
  private String username;
  private Set<String> roles;

  public AuthResponse(String accessToken, String tokenType, String username, Set<String> roles) {
    this.accessToken = accessToken;
    this.tokenType = tokenType;
    this.username = username;
    this.roles = roles;
  }

  public AuthResponse() {}

  public String getAccessToken() {
    return accessToken;
  }

  public void setAccessToken(String accessToken) {
    this.accessToken = accessToken;
  }

  public String getTokenType() {
    return tokenType;
  }

  public void setTokenType(String tokenType) {
    this.tokenType = tokenType;
  }

  public String getUsername() {
    return username;
  }

  public void setUsername(String username) {
    this.username = username;
  }

  public Set<String> getRoles() {
    return roles;
  }

  public void setRoles(Set<String> roles) {
    this.roles = roles;
  }
}

