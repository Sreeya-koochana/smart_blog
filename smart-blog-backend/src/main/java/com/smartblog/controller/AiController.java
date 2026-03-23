package com.smartblog.controller;

import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.smartblog.dto.ai.AiGenerateRequest;
import com.smartblog.dto.ai.AiSuggestionsResponse;
import com.smartblog.service.AiService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/ai")
@Validated
public class AiController {
  private final AiService ai;

  public AiController(AiService ai) {
    this.ai = ai;
  }

  @PostMapping("/titles")
  @PreAuthorize("hasAnyRole('USER','ADMIN')")
  public AiSuggestionsResponse titles(@Valid @RequestBody AiGenerateRequest req) {
    return new AiSuggestionsResponse(ai.generateTitles(req.getPrompt()));
  }

  @PostMapping("/summary")
  @PreAuthorize("hasAnyRole('USER','ADMIN')")
  public AiSuggestionsResponse summary(@Valid @RequestBody AiGenerateRequest req) {
    return new AiSuggestionsResponse(List.of(ai.generateSummary(req.getPrompt())));
  }

  @PostMapping("/tags")
  @PreAuthorize("hasAnyRole('USER','ADMIN')")
  public AiSuggestionsResponse tags(@Valid @RequestBody AiGenerateRequest req) {
    return new AiSuggestionsResponse(ai.recommendTags(req.getPrompt()));
  }

  @PostMapping("/suggest")
  @PreAuthorize("hasAnyRole('USER','ADMIN')")
  public AiSuggestionsResponse suggest(@Valid @RequestBody AiGenerateRequest req) {
    return new AiSuggestionsResponse(ai.contentSuggestions(req.getPrompt()));
  }
}

