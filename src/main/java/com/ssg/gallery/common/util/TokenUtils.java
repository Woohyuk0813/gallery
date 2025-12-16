package com.ssg.gallery.common.util;

import com.ssg.gallery.member.dto.CustomUserDetails;
import com.ssg.gallery.member.entity.Member;
import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.security.Key;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class TokenUtils {

    private final Key key;

    public TokenUtils(@Value("${jwt.secret}") String secretKey) {
        try {
            byte[] keyBytes = Decoders.BASE64.decode(secretKey);
            this.key = Keys.hmacShaKeyFor(keyBytes);
        } catch (Exception e) {
            throw new RuntimeException("JWT 비밀키 설정을 확인하세요.", e);
        }
    }

    // Authentication 기반 토큰 생성
    public String generateToken(Authentication authentication, int expireMinutes, String tokenType) {
        String authorities = authentication.getAuthorities().stream()
                .map(a -> a.getAuthority())
                .collect(Collectors.joining(","));

        long now = (new Date()).getTime();
        Date validity = new Date(now + (1000L * 60 * expireMinutes));

        Integer memberId = null;
        String role = null;
        String subject = authentication.getName();

        if (authentication.getPrincipal() instanceof CustomUserDetails customUserDetails) {
            memberId = customUserDetails.getMember().getId();
            role = customUserDetails.getMember().getRole();
        }

        return Jwts.builder()
                .setSubject(subject) // loginId
                .claim("auth", authorities)
                .claim("memberId", memberId)
                .claim("role", role)
                .claim("type", tokenType)
                .setExpiration(validity)
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    // 토큰에서 인증 객체 복원
    public Authentication getAuthentication(String accessToken) {
        Claims claims = parseClaims(accessToken);

        if (claims.get("auth") == null) {
            throw new RuntimeException("권한 정보가 없는 토큰입니다.");
        }

        List<SimpleGrantedAuthority> authorities = Arrays.stream(claims.get("auth").toString().split(","))
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());

        Integer memberId = claims.get("memberId", Integer.class);
        String role = claims.get("role", String.class);
        String loginId = claims.getSubject();

        Member member = new Member(memberId, loginId, role);
        CustomUserDetails principal = new CustomUserDetails(member);

        return new UsernamePasswordAuthenticationToken(principal, "", authorities);
    }

    // 토큰 위조/만료 여부 검사
    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token);
            return true;
        } catch (ExpiredJwtException e) {
            log.error("토큰이 만료되었습니다: {}", e.getMessage());
        } catch (UnsupportedJwtException e) {
            log.error("지원하지 않는 JWT 형식입니다: {}", e.getMessage());
        } catch (MalformedJwtException e) {
            log.error("JWT 구조가 잘못되었습니다: {}", e.getMessage());
        } catch (SignatureException e) {
            log.error("JWT 서명이 유효하지 않습니다: {}", e.getMessage());
        } catch (IllegalArgumentException e) {
            log.error("JWT 토큰이 비어있습니다: {}", e.getMessage());
        }
        return false;
    }

    // 토큰 payload 반환 (만료된 토큰도 Claims 반환)
    public Claims parseClaims(String accessToken) {
        try {
            return Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(accessToken).getBody();
        } catch (ExpiredJwtException e) {
            return e.getClaims();
        }
    }
}
