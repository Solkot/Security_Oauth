package com.cos.security1.config;

import com.cos.security1.config.oauth.PrincipalOauth2UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.authentication.configuration.EnableGlobalAuthentication;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

// Spring Security 6.x 이후부터는 @EnableGlobalMethodSecurity가 deprecated 되고 대신 @EnableMethodSecurity 로 대체
// 기능은 @Secured 어노테이션 활성화
// prePostEnabled는 @preAuthorize, @postAuthorize 어노테이션 활성화, 다중 권한을 걸 수 있음
// 좀 더 전역적인 권한 설정시 SpringSecurity filter chain에서 걸
@Configuration
@EnableWebSecurity // 스프링 시큐리티 필터가 필터체인에 등록됨
@EnableMethodSecurity(securedEnabled = true, prePostEnabled = true)

//1. 코드 받기(인증) - 구글에 로그인이 된 정상적인 상태
//2. 액세스 토큰(권한) - 코드를 통해 액세스 토큰을 받으면 권한이 생김
//3. 권한을 통해 사용자 프로필 정보를 가져옴
//4-1. 그 정보를 토대로 회원가입을 자동으로 실행
//4-2. 정보가 부족한 경우
//- (이메일, 전화번호, 이름, 아이디) 쇼핑몰 -> 집주소 추가적으로 필요 -> (vip, 일반 등급)
//        - 추가적인 정보가 필요 없다면 자동으로 회원가입 시키면 됨
public class SecurityConfig {

    @Autowired
    private PrincipalOauth2UserService principalOauth2UserService;

    @Bean
    public BCryptPasswordEncoder encodePwd() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/user/**").authenticated()
                        .requestMatchers("/manager/**").hasAnyRole("ADMIN", "MANAGER") //ROLE_ADMIN에서 이제 ROLE_ 같은 접두사는 자동으로 붙기 때문에 사용 X
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .anyRequest().permitAll()
                )
                .formLogin(form -> form
                        .loginPage("/loginForm")
                        .loginProcessingUrl("/login")// /login 주소가 호출이 되면 시큐리티가 낚아채서 대신 로그인을 진행해줍니다.
                        .defaultSuccessUrl("/") //로그인 성공 후 이동할 기본 URL 지정
                        .permitAll() // 로그인 페이지와 로그인 요청 URL은 누구나 접근 가능하도록 허용
                ).oauth2Login(oauth2 -> oauth2
                        .loginPage("/loginForm") // OAuth2 로그인도 같은 커스텀 로그인 페이지 사용
                        //구글 로그인이 완료된 후에 후처리가 필요, Tip 코드 X(액세스 토큰 + 사용자 프로필 정보)
                        .userInfoEndpoint(userInfo -> userInfo
                                .userService(principalOauth2UserService)
                        )
                        .defaultSuccessUrl("/")
                );
//                ).logout(logout -> logout
//                                .logoutUrl("/logout")
//                                .logoutSuccessUrl("/loginForm?logout") // 로그아웃 성공 후 이동할 URL
        return http.build();
    }
    //스프링 5.X에서는 CSRF 설정인 .csrf().disable()와 URL 접근 설정인 .authorizeRequests(), URL 매핑dls antMatchers(), 로그인 설정 등이 모두 체이닝 방식이 아닌 람다로 변형되었다.
    //https://dmaolon00.tistory.com/entry/authorizeRequests-is-deprecated-%ED%95%B4%EA%B2%B0-Spring-Security-Configuration 참조
}
