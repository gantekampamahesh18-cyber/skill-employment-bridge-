package com.skillbridge.backend.config;
import com.skillbridge.backend.model.*;
import jakarta.persistence.*;
import jakarta.servlet.http.*;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.*;
@Configuration
public class ApiAccessConfig implements WebMvcConfigurer {
 @PersistenceContext private EntityManager em;
 @Override public void addInterceptors(InterceptorRegistry registry) {
  registry.addInterceptor(new HandlerInterceptor() {
   @Override public boolean preHandle(HttpServletRequest req,HttpServletResponse res,Object handler) throws Exception {
    if ("OPTIONS".equals(req.getMethod())) return true;
    String path=req.getRequestURI().substring(req.getContextPath().length());
    if (path.equals("/api/auth/login") || path.equals("/api/auth/signup") || path.equals("/api/health")) return true;
    if (!(path.startsWith("/api/platform/") || path.equals("/api/auth/me") || path.equals("/api/auth/logout"))) { res.sendError(403); return false; }
    String h=req.getHeader("Authorization");
    if (h==null || !h.startsWith("Bearer ")) { res.sendError(401); return false; }
    LoginSession s=em.find(LoginSession.class,PasswordTokens.hashToken(h.substring(7)));
    if (s==null || s.expiresAt<System.currentTimeMillis()) { res.sendError(401); return false; }
    Account a=em.find(Account.class,s.accountId);
    if (a==null) { res.sendError(401); return false; }
    req.setAttribute("account",a); return true;
   }
  }).addPathPatterns("/api/**");
 }
}
