package com.skillbridge.backend.controller;
import com.skillbridge.backend.config.PasswordTokens;
import com.skillbridge.backend.model.*;
import jakarta.persistence.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
@RestController @RequestMapping("/api/auth")
public class AuthController {
 @PersistenceContext private EntityManager em;
 public record Credentials(String name,String email,String password,String role) {}
 static String email(String value) {
  if (value==null || !value.trim().matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+") || value.length()>254)
   throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Enter a valid email.");
  return value.trim().toLowerCase(Locale.ROOT);
 }
 static Map<String,Object> publicAccount(Account a) { return Map.of("id",a.id,"name",a.name,"email",a.email,"role",a.role); }
 private Account find(String email) {
  return em.createQuery("select a from Account a where a.email = :email",Account.class).setParameter("email",email).getResultStream().findFirst().orElse(null);
 }
 private Map<String,Object> session(Account a) {
  String token=PasswordTokens.token(); LoginSession s=new LoginSession();
  s.tokenHash=PasswordTokens.hashToken(token); s.accountId=a.id; s.expiresAt=System.currentTimeMillis()+43200000L; em.persist(s);
  return Map.of("token",token,"account",publicAccount(a));
 }
 @PostMapping("/signup") @Transactional
 public Map<String,Object> signup(@RequestBody Credentials c) {
  String email=email(c.email());
  if (c.name()==null || c.name().isBlank() || c.name().length()>120 || c.password()==null || c.password().length()<10 || c.password().length()>128 || !("YOUTH".equals(c.role()) || "EMPLOYER".equals(c.role())))
   throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Provide a name, role and password of 10–128 characters.");
  if (find(email)!=null) throw new ResponseStatusException(HttpStatus.CONFLICT,"Email already registered.");
  Account a=new Account(); a.name=c.name().trim(); a.email=email; a.role=c.role(); a.passwordHash=PasswordTokens.passwordHash(c.password()); em.persist(a); return session(a);
 }
 @PostMapping("/login") @Transactional
 public Map<String,Object> login(@RequestBody Credentials c) {
  Account a=find(email(c.email()));
  if (a==null || c.password()==null || c.password().length()>128 || !PasswordTokens.verify(c.password(),a.passwordHash))
   throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid email or password.");
  return session(a);
 }
 @GetMapping("/me") public Map<String,Object> me(HttpServletRequest req) { return publicAccount((Account)req.getAttribute("account")); }
 @PostMapping("/logout") @Transactional public void logout(HttpServletRequest req) {
  LoginSession s=em.find(LoginSession.class,PasswordTokens.hashToken(req.getHeader("Authorization").substring(7))); if (s!=null) em.remove(s);
 }
}
