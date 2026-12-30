package com.skillbridge.backend.config;
import java.security.*;
import java.util.Base64;
import java.nio.charset.StandardCharsets;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
public final class PasswordTokens {
 private static final SecureRandom RANDOM=new SecureRandom();
 private PasswordTokens() {}
 public static String passwordHash(String password) {
  byte[] salt=new byte[16]; RANDOM.nextBytes(salt);
  return Base64.getEncoder().encodeToString(salt)+":"+derive(password,salt);
 }
 private static String derive(String password,byte[] salt) {
  PBEKeySpec spec=new PBEKeySpec(password.toCharArray(),salt,600000,256);
  try { return Base64.getEncoder().encodeToString(SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded()); }
  catch(GeneralSecurityException e) { throw new IllegalStateException(e); }
  finally { spec.clearPassword(); }
 }
 public static boolean verify(String password,String stored) {
  try { String[] p=stored.split(":"); return MessageDigest.isEqual(derive(password,Base64.getDecoder().decode(p[0])).getBytes(StandardCharsets.UTF_8),p[1].getBytes(StandardCharsets.UTF_8)); }
  catch(RuntimeException e) { return false; }
 }
 public static String token() { byte[] b=new byte[32]; RANDOM.nextBytes(b); return Base64.getUrlEncoder().withoutPadding().encodeToString(b); }
 public static String hashToken(String t) {
  try { return java.util.HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(t.getBytes(StandardCharsets.UTF_8))); }
  catch(GeneralSecurityException e) { throw new IllegalStateException(e); }
 }
}
