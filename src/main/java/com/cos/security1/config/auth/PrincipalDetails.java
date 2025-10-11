package com.cos.security1.config.auth;

// 시큐리티가 /login 주소 요청이 오면 낚아채서 로그인을 진행시킨다.
// 로그인을 진행이 완료가 되면 시큐리티가 session을 만들어줍니다.
// 시큐리티가 가지고 있는 session 공간이 있음, 같은 session 공간이지만 시큐리티 자신만의 session을 가짐, 키값으로 구분(Security ContextHolder), 세션 정보로 저장
//시큐리티가 가지고 있는 세션에 들어갈 수 있는 Object가 정해져 있음
//Object = Authentication 타입 객체
//Authentication 안에 User 정보가 있어야 한다.
//User 오브젝트 타입도 정해져 있는데 => UserDetails 타입 객체

import com.cos.security1.model.User;
import lombok.Data;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.user.OAuth2User;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Map;

//지금의 단계는 로그인 후 세션을 발급해주기 위해 세션에 앞서 첫 번쨰 단계인 UserDetails를 만들어 Authentication에 넘겨주는 것
@Data
public class PrincipalDetails implements UserDetails, OAuth2User {

    private User user;//컴포지션
    private Map<String, Object> attributes;

    //일반 로그린
    public PrincipalDetails(User user) {
        this.user = user;
    }

    // OAuth 로그인
    public PrincipalDetails(User user, Map<String, Object> attributes) {
        this.user = user;
        this.attributes = attributes;
    }

    //해당 User의 권한을 리턴하는 곳
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        Collection<GrantedAuthority> collect = new ArrayList<>();
        collect.add(new GrantedAuthority() {
            @Override
            public String getAuthority() {
                return user.getRole();
            }
        });
        return collect;
    }

    @Override
    public String getPassword() {
        return user.getPassword();
    }

    @Override
    public String getUsername() {
        return user.getUsername();
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        // 우리 사이트!! 1년동안 회원이 로그인을 안하면!! 휴먼 계정으로 하기로 함.
        //현재시간 - 로그인 시간 => 1년을 초과하면 return false;
        return true;
    }

    @Override
    public Map<String, Object> getAttributes() {
        //return Map.of();
        return attributes;
    }

    @Override
    public String getName() {
        //return "";
        return null;
    }
}
