package com.ssg.gallery.common.security;

import com.ssg.gallery.block.service.BlockService;
import com.ssg.gallery.common.util.HttpUtils;
import com.ssg.gallery.common.util.TokenUtils;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Slf4j
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final TokenUtils tokenUtils;
    private final BlockService blockService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String token = HttpUtils.getBearerToken(request);

        if (token != null) {
            if (tokenUtils.validateToken(token)) {
                if (!blockService.has(token)) {
                    if (SecurityContextHolder.getContext().getAuthentication() == null) {
                        Authentication authentication = tokenUtils.getAuthentication(token);
                        SecurityContextHolder.getContext().setAuthentication(authentication);

                        Claims claims = tokenUtils.parseClaims(token);
                        log.debug("JWT 인증 성공: loginId={}, memberId={}, auth={}",
                                claims.getSubject(),
                                claims.get("memberId"),
                                claims.get("auth"));
                    }
                } else {
                    log.warn("차단된 토큰 사용 시도: {}", token);
                }
            } else {
                log.warn("유효하지 않은 JWT 토큰: {}", token);
            }
        }

        filterChain.doFilter(request, response);
    }
}
