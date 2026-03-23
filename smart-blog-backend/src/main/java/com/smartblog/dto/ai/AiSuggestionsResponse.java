package com.smartblog.dto.ai;

import java.util.List;

public class AiSuggestionsResponse {
  private List<String> suggestions;

  public AiSuggestionsResponse() {}

  public AiSuggestionsResponse(List<String> suggestions) {
    this.suggestions = suggestions;
  }

  public List<String> getSuggestions() {
    return suggestions;
  }

  public void setSuggestions(List<String> suggestions) {
    this.suggestions = suggestions;
  }
}

