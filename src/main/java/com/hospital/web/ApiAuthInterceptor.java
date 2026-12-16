package com.hospital.web;

import jakarta.servlet.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import java.util.Map;

@Component
public class ApiAuthInterceptor implements HandlerInterceptor {
  @Override public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
    String path=request.getRequestURI();
    if (path.equals("/api/auth/login") || path.equals("/api/auth/register")) return true;
    Object user=request.getSession(false)==null?null:request.getSession(false).getAttribute("user");
    if (user==null) { response.setStatus(401); response.setContentType("application/json"); response.getWriter().write("{\"error\":\"Please log in\"}"); return false; }
    return true;
  }
}
