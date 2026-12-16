package com.hospital.web;

import com.hospital.auth.AuthService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
  private final AuthService auth;
  public AuthController(AuthService auth) { this.auth = auth; }
  public record Credentials(String username, String password) {}
  private Map<String,String> view(AuthService.User u) { return Map.of("username", u.username(), "role", u.role()); }
  @PostMapping("/register") public ResponseEntity<?> register(@RequestBody Credentials c, jakarta.servlet.http.HttpServletRequest request, HttpSession session) {
    try { AuthService.User u = auth.register(c.username(), c.password()); request.changeSessionId(); session.setAttribute("user", view(u)); return ResponseEntity.status(201).body(view(u)); }
    catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error",e.getMessage())); }
  }
  @PostMapping("/login") public ResponseEntity<?> login(@RequestBody Credentials c, jakarta.servlet.http.HttpServletRequest request, HttpSession session) {
    AuthService.User u = auth.authenticate(c.username(), c.password());
    if (u == null) return ResponseEntity.status(401).body(Map.of("error","Invalid username or password"));
    request.changeSessionId(); session.setAttribute("user", view(u)); return ResponseEntity.ok(view(u));
  }
  @GetMapping("/me") public ResponseEntity<?> me(HttpSession session) { Object u=session.getAttribute("user"); return u==null?ResponseEntity.status(401).build():ResponseEntity.ok(u); }
  @PostMapping("/logout") public Map<String,String> logout(HttpSession session) { session.invalidate(); return Map.of("message","Logged out"); }
}
