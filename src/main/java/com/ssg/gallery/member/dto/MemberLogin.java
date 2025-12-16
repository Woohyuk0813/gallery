package com.ssg.gallery.member.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class MemberLogin {
    private final Integer id;
    private final String name;
    private final String loginId;
    private final String role;
    private final String accessToken;
}
