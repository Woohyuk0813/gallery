package com.ssg.gallery.account.helper;

import com.ssg.gallery.account.dto.AccountJoinRequest;
import com.ssg.gallery.account.dto.AccountLoginRequest;
import com.ssg.gallery.account.etc.AccountConstants;
import com.ssg.gallery.block.service.BlockService;
import com.ssg.gallery.common.util.HttpUtils;
import com.ssg.gallery.common.util.TokenUtils;
import com.ssg.gallery.member.dto.CustomUserDetails;
import com.ssg.gallery.member.dto.MemberLogin;
import com.ssg.gallery.member.service.MemberService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Slf4j
@Service
@Primary
@RequiredArgsConstructor
public class TokenAccountHelper implements AccountHelper {

    private final MemberService memberService;
    private final BlockService blockService;
    private final AuthenticationManager authenticationManager;
    private final TokenUtils tokenUtils;

    private String getAccessToken(HttpServletRequest req) {
        return HttpUtils.getBearerToken(req);
    }

    private String getRefreshToken(HttpServletRequest req) {
        return HttpUtils.getCookieValue(req, AccountConstants.REFRESH_TOKEN_NAME);
    }

    private Integer getMemberId(String token) {
        if (tokenUtils.validateToken(token)) {
            var claims = tokenUtils.parseClaims(token);
            return claims.get(AccountConstants.MEMBER_ID_NAME, Integer.class);
        }
        return null;
    }

    @Override
    public void join(AccountJoinRequest joinReq) {
        memberService.save(joinReq.getName(), joinReq.getLoginId(), joinReq.getLoginPw());
    }

    @Override
    public MemberLogin login(AccountLoginRequest loginReq, HttpServletRequest req, HttpServletResponse res) {
        UsernamePasswordAuthenticationToken authenticationToken =
                new UsernamePasswordAuthenticationToken(loginReq.getLoginId(), loginReq.getLoginPw());

        Authentication authentication = authenticationManager.authenticate(authenticationToken);

        String accessToken = tokenUtils.generateToken(authentication, AccountConstants.ACCESS_TOKEN_EXP_MINUTES, "access");
        String refreshToken = tokenUtils.generateToken(authentication, AccountConstants.REFRESH_TOKEN_EXP_MINUTES, "refresh");

        HttpUtils.setCookie(res, AccountConstants.REFRESH_TOKEN_NAME, refreshToken, AccountConstants.REFRESH_TOKEN_EXP_MINUTES * 60);

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

        return MemberLogin.builder()
                .id(userDetails.getMember().getId())
                .name(userDetails.getMember().getName())
                .loginId(userDetails.getMember().getLoginId())
                .role(userDetails.getMember().getRole())
                .accessToken(accessToken)
                .build();
    }

    @Override
    public Integer getMemberId(HttpServletRequest req) {
        return this.getMemberId(getAccessToken(req));
    }

    @Override
    public boolean isLoggedIn(HttpServletRequest req) {
        String accessToken = getAccessToken(req);
        return accessToken != null && tokenUtils.validateToken(accessToken);
    }

    @Override
    public void logout(HttpServletRequest req, HttpServletResponse res) {
        String refreshToken = getRefreshToken(req);

        if (refreshToken != null) {
            HttpUtils.removeCookie(res, AccountConstants.REFRESH_TOKEN_NAME);

            if (tokenUtils.validateToken(refreshToken) && !blockService.has(refreshToken)) {
                blockService.add(refreshToken);
            }
        }
    }

    @Override
    public String regenerate(HttpServletRequest req) {
        String refreshToken = getRefreshToken(req);

        if (StringUtils.hasLength(refreshToken)
                && tokenUtils.validateToken(refreshToken)
                && !blockService.has(refreshToken)) {

            var claims = tokenUtils.parseClaims(refreshToken);
            String type = claims.get("type", String.class);

            if (!"refresh".equals(type)) {
                log.warn("잘못된 토큰 타입으로 재발급 시도: {}", type);
                return null;
            }

            Authentication authentication = tokenUtils.getAuthentication(refreshToken);
            return tokenUtils.generateToken(authentication, AccountConstants.ACCESS_TOKEN_EXP_MINUTES, "access");
        }

        return null;
    }
}
