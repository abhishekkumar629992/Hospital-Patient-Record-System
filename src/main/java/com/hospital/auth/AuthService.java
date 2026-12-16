package com.hospital.auth;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import java.nio.file.*;
import java.security.*;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.util.*;

@Service
public class AuthService {
  private final ObjectMapper mapper = new ObjectMapper();
  private final Path file = Path.of("data", "users.json");
  private final Map<String, User> users = new LinkedHashMap<>();
  public record User(String username, String passwordHash, String role) {}

  @PostConstruct public synchronized void load() {
    try {
      Files.createDirectories(file.getParent());
      if (Files.exists(file)) users.putAll(mapper.readValue(file.toFile(), new TypeReference<Map<String,User>>(){}));
      String admin = System.getenv("CAREPOINT_ADMIN_USERNAME");
      String password = System.getenv("CAREPOINT_ADMIN_PASSWORD");
      if (admin != null && !admin.isBlank() && password != null && password.length() >= 12 && !users.containsKey(admin.toLowerCase(Locale.ROOT))) {
        users.put(admin.toLowerCase(Locale.ROOT), new User(admin, hash(password), "ADMIN")); save();
      }
    } catch (Exception e) { throw new IllegalStateException("Could not load account store", e); }
  }
  public synchronized User register(String username, String password) {
    String key = username == null ? "" : username.trim().toLowerCase(Locale.ROOT);
    if (!key.matches("[a-zA-Z0-9._-]{3,30}")) throw new IllegalArgumentException("Username must be 3-30 characters (letters, numbers, dot, _ or -)");
    if (password == null || password.length() < 10) throw new IllegalArgumentException("Password must be at least 10 characters");
    if (users.containsKey(key)) throw new IllegalArgumentException("Username is already registered");
    User user = new User(username.trim(), hash(password), "STAFF");
    users.put(key, user); save(); return user;
  }
  public synchronized User authenticate(String username, String password) {
    User user = users.get(username == null ? "" : username.trim().toLowerCase(Locale.ROOT));
    if (user == null || !verify(password == null ? "" : password, user.passwordHash())) return null;
    return user;
  }
  private String hash(String password) {
    try { byte[] salt = new byte[16]; SecureRandom.getInstanceStrong().nextBytes(salt);
      PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, 210000, 256);
      byte[] key = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded(); spec.clearPassword();
      return Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(key);
    } catch (Exception e) { throw new IllegalStateException("Password hashing failed", e); }
  }
  private boolean verify(String password, String encoded) {
    try { String[] parts = encoded.split(":"); byte[] salt = Base64.getDecoder().decode(parts[0]);
      PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, 210000, 256);
      byte[] actual = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded(); spec.clearPassword();
      return MessageDigest.isEqual(actual, Base64.getDecoder().decode(parts[1]));
    } catch (Exception e) { return false; }
  }
  private void save() { try { mapper.writerWithDefaultPrettyPrinter().writeValue(file.toFile(), users); } catch (Exception e) { throw new IllegalStateException("Could not save accounts", e); } }
}
