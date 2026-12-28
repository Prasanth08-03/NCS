package com.netflix.clone.com.netflix.clone.Security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    @Autowired
    private JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
         String jwt= extractJwtToken(request);
         String username=null;

         if(jwt  !=null){
             username = jwtUtil.getUsernameFromToken(jwt);
         }

         if(ShouldProcessAuthentication(username)){
           processAuthentication(request,jwt,username);
         }
filterChain.doFilter(request,response);
    }



    private String extractJwtToken(HttpServletRequest request) {
        final String authorizationHeader =request.getHeader("Authorization");
        final  String requestUri=request.getRequestURI();


        if(authorizationHeader !=null && authorizationHeader.startsWith("Bearer ")){
            return authorizationHeader.substring(7);
        }
        else if (requestUri.contains("api/files/videos") || requestUri.contains("api/files/videos") &&
             request.getParameter("token")!=null) {
                return request.getParameter("token");
        }
        return null;
    }

    private boolean ShouldProcessAuthentication(String userName) {
        return  userName != null && SecurityContextHolder.getContext().getAuthentication() ==null;
    }


    private void processAuthentication(HttpServletRequest request, String jwt, String userName) {

        if(jwtUtil.validatingToken(jwt,userName)){
            UserDetails userDetails = createUserDetailsFromToken(jwt,userName);
            setAuthenticationInContext(request,userDetails);
        }

    }


    private UserDetails createUserDetailsFromToken(String jwt, String userName) {
        String role=jwtUtil.getRoleFromToken(jwt);

        return User.builder()
                .username(userName)
                .password("")
                .authorities(Collections.singletonList(new SimpleGrantedAuthority("ROLE_"+role)))
                .build();
    }
    private void setAuthenticationInContext(HttpServletRequest request, UserDetails userDetails) {
        UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(userDetails,null
        ,userDetails.getAuthorities());
        authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        SecurityContextHolder.getContext().setAuthentication(authenticationToken);

    }
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {

        String path = request.getRequestURI();

        return path.equals("/")
                || path.equals("/index.html")
                || path.equals("/favicon.ico")
                || path.endsWith(".js")
                || path.endsWith(".css")
                || path.startsWith("/assets/")

                || path.equals("/reset-password")
                || path.startsWith("/reset-password/")
                || path.equals("/forgot-password")
                || path.startsWith("/forgot-password/")
                || path.equals("/verify-email")
                || path.startsWith("/verify-email/")


                || path.equals("/api/auth/login")
                || path.equals("/api/auth/signUp")
                || path.startsWith("/api/auth/verify-email")
                || path.startsWith("/api/auth/forgot-Password")
                || path.startsWith("/api/auth/reset-Password")
                || path.startsWith("/api/videos/featured")
                || path.startsWith("/api/videos/published")
                || path.startsWith("/api/files/");
    }
}
