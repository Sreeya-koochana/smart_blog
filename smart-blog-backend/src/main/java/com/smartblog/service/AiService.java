package com.smartblog.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class AiService {

  public List<String> generateTitles(String prompt) {
    String base = normalize(prompt);
    return List.of(
        "The Smart Guide to " + base,
        base + ": Best Practices and Pitfalls",
        "How to Master " + base + " in 2026",
        base + " Explained (With Examples)",
        "What I Wish I Knew About " + base);
  }

  public String generateSummary(String content) {
    String cleaned = content == null ? "" : content.replaceAll("\\s+", " ").trim();
    if (cleaned.length() <= 220) return cleaned;
    return cleaned.substring(0, 220).trim() + "...";
  }

  public List<String> recommendTags(String content) {
    String text = normalize(content).toLowerCase(Locale.ROOT);
    List<String> tags = new ArrayList<>();
    if (text.contains("spring")) tags.add("spring-boot");
    if (text.contains("security") || text.contains("jwt")) tags.add("security");
    if (text.contains("react")) tags.add("react");
    if (text.contains("mysql") || text.contains("sql")) tags.add("database");
    if (text.contains("ai") || text.contains("openai")) tags.add("ai");
    if (tags.isEmpty()) tags.add("general");
    return tags;
  }

  public List<String> contentSuggestions(String currentText) {
    String base = normalize(currentText);
    return List.of(
        "Add a short intro paragraph that sets context for: " + base,
        "Include a concrete example or code snippet related to: " + base,
        "Add a small 'Common mistakes' section.",
        "End with a bullet-point recap and next steps.");
  }

  public List<Long> relatedBlogIdsByTags(List<Set<String>> blogTags, Set<String> targetTags) {
    // Simple heuristic: overlap score
    return blogTags.stream()
        .map(tags -> score(tags, targetTags))
        .sorted(Comparator.reverseOrder())
        .limit(5)
        .map(Integer::longValue)
        .toList();
  }

  private int score(Set<String> a, Set<String> b) {
    if (a == null || b == null) return 0;
    return (int) a.stream().filter(b::contains).count();
  }

  private String normalize(String s) {
    if (s == null) return "Your Topic";
    String cleaned = s.replaceAll("\\s+", " ").trim();
    return cleaned.isBlank() ? "Your Topic" : cleaned;
  }

  public Set<String> normalizeTags(Set<String> tags) {
    if (tags == null) return Set.of();
    return tags.stream()
        .filter(t -> t != null && !t.isBlank())
        .map(t -> t.trim().toLowerCase(Locale.ROOT))
        .collect(Collectors.toSet());
  }
}

