package com.smartblog.exception;

import java.time.Instant;
import java.util.Map;

public class ApiError {
  private Instant timestamp;
  private int status;
  private String error;
  private String message;
  private String path;
  private Map<String, Object> details;

  public ApiError() {}

  public ApiError(
      Instant timestamp, int status, String error, String message, String path, Map<String, Object> details) {
    this.timestamp = timestamp;
    this.status = status;
    this.error = error;
    this.message = message;
    this.path = path;
    this.details = details;
  }

  public static Builder builder() {
    return new Builder();
  }

  public Instant getTimestamp() {
    return timestamp;
  }

  public int getStatus() {
    return status;
  }

  public String getError() {
    return error;
  }

  public String getMessage() {
    return message;
  }

  public String getPath() {
    return path;
  }

  public Map<String, Object> getDetails() {
    return details;
  }

  public static class Builder {
    private Instant timestamp;
    private int status;
    private String error;
    private String message;
    private String path;
    private Map<String, Object> details;

    public Builder timestamp(Instant timestamp) {
      this.timestamp = timestamp;
      return this;
    }

    public Builder status(int status) {
      this.status = status;
      return this;
    }

    public Builder error(String error) {
      this.error = error;
      return this;
    }

    public Builder message(String message) {
      this.message = message;
      return this;
    }

    public Builder path(String path) {
      this.path = path;
      return this;
    }

    public Builder details(Map<String, Object> details) {
      this.details = details;
      return this;
    }

    public ApiError build() {
      return new ApiError(timestamp, status, error, message, path, details);
    }
  }
}

