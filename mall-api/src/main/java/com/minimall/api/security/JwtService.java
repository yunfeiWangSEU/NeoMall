package com.minimall.api.security;

import com.minimall.api.domain.AppUser;
import com.minimall.api.domain.Role;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
  private final String secret;
  private final long ttlMinutes;

  public JwtService(@Value("${mini-mall.jwt-secret}") String secret, @Value("${mini-mall.jwt-ttl-minutes}") long ttlMinutes) {
    this.secret = secret;
    this.ttlMinutes = ttlMinutes;
  }

  public String createToken(AppUser user) {
    String roles = user.getRoles().stream().map(Role::getCode).sorted().reduce((a, b) -> a + "," + b).orElse("");
    long exp = Instant.now().plusSeconds(ttlMinutes * 60).getEpochSecond();
    String header = base64Url("{\"alg\":\"HS256\",\"typ\":\"JWT\"}");
    String payload = base64Url("{\"sub\":\"" + user.getEmail() + "\",\"uid\":" + user.getId() + ",\"roles\":\"" + roles + "\",\"exp\":" + exp + "}");
    return header + "." + payload + "." + sign(header + "." + payload);
  }

  public String subject(String token) {
    if (!isValid(token)) {
      return null;
    }
    String payload = new String(Base64.getUrlDecoder().decode(token.split("\\.")[1]), StandardCharsets.UTF_8);
    return extract(payload, "\"sub\":\"", "\"");
  }

  public boolean isValid(String token) {
    try {
      String[] parts = token.split("\\.");
      if (parts.length != 3 || !sign(parts[0] + "." + parts[1]).equals(parts[2])) {
        return false;
      }
      String payload = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
      long exp = Long.parseLong(extract(payload, "\"exp\":", "}"));
      return exp > Instant.now().getEpochSecond();
    } catch (Exception ignored) {
      return false;
    }
  }

  private String sign(String value) {
    try {
      Mac mac = Mac.getInstance("HmacSHA256");
      mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
      return Base64.getUrlEncoder().withoutPadding().encodeToString(mac.doFinal(value.getBytes(StandardCharsets.UTF_8)));
    } catch (Exception exception) {
      throw new IllegalStateException("Unable to sign JWT", exception);
    }
  }

  private String base64Url(String value) {
    return Base64.getUrlEncoder().withoutPadding().encodeToString(value.getBytes(StandardCharsets.UTF_8));
  }

  private String extract(String value, String prefix, String suffix) {
    int start = value.indexOf(prefix);
    if (start < 0) {
      return "";
    }
    int contentStart = start + prefix.length();
    int end = value.indexOf(suffix, contentStart);
    return end < 0 ? value.substring(contentStart) : value.substring(contentStart, end);
  }
}

