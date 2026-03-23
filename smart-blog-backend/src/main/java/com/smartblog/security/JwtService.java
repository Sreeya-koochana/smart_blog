package com.smartblog.security;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;
import java.util.Map;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {
  private final JwtProperties props;

  public JwtService(JwtProperties props) {
    this.props = props;
  }

  public String generateAccessToken(UserDetails user) {
    Instant now = Instant.now();
    Instant exp = now.plus(props.getAccessTokenMinutes(), ChronoUnit.MINUTES);
    List<String> roles =
        user.getAuthorities().stream().map(GrantedAuthority::getAuthority).distinct().toList();

    return Jwts.builder()
        .issuer(props.getIssuer())
        .subject(user.getUsername())
        .issuedAt(Date.from(now))
        .expiration(Date.from(exp))
        .claims(Map.of("roles", roles))
        .signWith(Keys.hmacShaKeyFor(props.getSecret().getBytes(StandardCharsets.UTF_8)))
        .compact();
  }

  public Claims parseClaims(String jwt) {
    return Jwts.parser()
        .verifyWith(Keys.hmacShaKeyFor(props.getSecret().getBytes(StandardCharsets.UTF_8)))
        .build()
        .parseSignedClaims(jwt)
        .getPayload();
  }
}

