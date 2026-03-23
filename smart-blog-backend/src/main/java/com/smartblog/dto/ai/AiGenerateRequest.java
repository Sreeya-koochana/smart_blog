package com.smartblog.dto.ai;

import jakarta.validation.constraints.NotBlank;

public class AiGenerateRequest {
  @NotBlank private String prompt;

  public AiGenerateRequest() {}

  public String getPrompt() {
    return prompt;
  }

  public void setPrompt(String prompt) {
    this.prompt = prompt;
  }
}

