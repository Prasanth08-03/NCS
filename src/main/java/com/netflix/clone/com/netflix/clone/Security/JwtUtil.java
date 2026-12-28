package com.netflix.clone.com.netflix.clone.Security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Component
public class JwtUtil {

    private static final long JWT_TOKEN_VALIDITY = 30L * 24 * 60 * 60 * 100;

    @Value("${jwt secret:defaultSecretKeyForNetflixdefaultSecretKeyForNetflix}")
    private String secret;


    private SecretKey getSigningKey(){
        return Keys.hmacShaKeyFor(secret.getBytes());

    }

    public  String getUsernameFromToken(String token){
        return getClaimsFromToken(token,Claims::getSubject);
    }

    public String getRoleFromToken(String token){
     return getClaimsFromToken(token,claims -> claims.get("role",String.class));
    }

    public Date getExpirationFromToken(String token){
        return  getClaimsFromToken(token,Claims::getExpiration);
    }

  private  <T> T getClaimsFromToken(String token, Function<Claims,T> ClaimsResolver){
        final Claims claims=getAllClaimsFromToken(token);
        return ClaimsResolver.apply(claims);
  }

  private Claims getAllClaimsFromToken(String token){
        return Jwts.parser().verifyWith(getSigningKey()).build().parseSignedClaims(token).getPayload();
  }

  private Boolean isTokenExpiration(String token){
        final Date expiration=getExpirationFromToken(token);
        return expiration.before(new Date());
  }

  public String  generateToken(String userName, String role){
      Map<String, Object> claims=new HashMap<>();
     claims.put("role", role);
      return doGenerateToken(claims,userName);
  }

    private String doGenerateToken(Map<String, Object> claims, String subject) {
        return Jwts.builder()
                .claims(claims)
                .subject(subject)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + JWT_TOKEN_VALIDITY))
                .signWith(getSigningKey())
                .compact();
    }
    public Boolean validatingToken(String token, String userName){
        try{
            getAllClaimsFromToken(token);
            return !isTokenExpiration(token);
        } catch (Exception e) {
            return false;
        }
    }

}
