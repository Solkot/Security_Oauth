package com.cos.security1.controller;

import com.cos.security1.config.auth.PrincipalDetails;
import com.cos.security1.model.User;
import com.cos.security1.repository.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller //View를 리턴
public class IndexController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BCryptPasswordEncoder bCryptPasswordEncoder;

    @GetMapping("/test/login")
    public @ResponseBody String testLogin(Authentication authentication, //DI -> downcasting -> userObject //DI(의존성 주입)
                                          @AuthenticationPrincipal PrincipalDetails userDetails) { //DI -> getUser, 원랴는 UserDetails를 받기에 PrincipalDetails로도 받을 수 있음
        System.out.println("/test/login==");
        PrincipalDetails principalDetails = (PrincipalDetails) authentication.getPrincipal(); //원래는 UserDetail로 DownCasting해서 받아야 하지만, PrincipalDetails이 UserDetail을 implementation하기에 가능
        System.out.println("authentication : "+ principalDetails.getUser());
        System.out.println("userDetails: "+ userDetails.getUser());
        return "세션 정보 확인하기";
    }

    @GetMapping("/test/oauth/login")
    public @ResponseBody String testOAuthLogin(
            Authentication authentication,
            @AuthenticationPrincipal OAuth2User oauth){
        System.out.println("/test/oauth/login==");
        OAuth2User  oauth2User = (OAuth2User) authentication.getPrincipal();
        System.out.println("authentication : "+ oauth2User.getAttributes());
        System.out.println("oauth2User : "+ oauth.getAttributes());

        return "OAuth 세션 정보 확인하기";
    }


    // localhost:8080/
    // localhost:8080
    @GetMapping({"","/"})
    public String index(){
        // mustache 기본 폴더 src/main/resources
        // 뷰리졸버 설정 : templates (prefix), .mustache (suffix) 생략 가능
        return "index";
    }
    // OAuth 로그인을 해도 PrincipalDetails
    // 일반 로그인을 해도 PrincipalDetails 로 받을 수 있다. 따로 분리할 필요가 없다는 게 장점
    // @AuthenticationPrincipal을 안 쓰면 다운 캐스팅을 해야 하는데, 쓰기 때문에 굳이 필요 없다.
    // loadUser와 Oauth의 loaduser은 우리가 직접 조작 안 해도 실행되서 로그인을 하지만, 건드리는 이유는 principalDetails로 통일시키기 위해
    @GetMapping("/user")
    public @ResponseBody String user(@AuthenticationPrincipal PrincipalDetails principalDetails){
        System.out.println("principalDetails: " + principalDetails.getUser());
        return "user";
    }

    @GetMapping("/admin")
    public @ResponseBody String admin(){
        return "admin";
    }

    @GetMapping("/manager")
    public @ResponseBody String manager(){
        return "manager";
    }
    // 스프링 시큐리티가 해당주소를 낚아챔 -> 필터를 필터 체인에 설정해주어야 함(@EnableWebSecurity)
    // SecurityConfig 파일 생성 후 작동 안 함
    @GetMapping("/loginForm")
    public String loginForm(){
        return "loginForm";
    }

    @GetMapping("/joinForm")
    public String joinForm(){
        return "joinForm";
    }

    @PostMapping("/join")
    public String join(User user){
        System.out.println("User(id=" + user.getId() +
                            ", username=" + user.getUsername() +
                            ", password=" + user.getPassword() +
                            ", email=" + user.getEmail() +
                            ", role=" + user.getRole() +
                            ", createDate=" + user.getCreateDate());
        user.setRole("USER");
        String rawPassword = user.getPassword();
        String encPassword = bCryptPasswordEncoder.encode(rawPassword);
        user.setPassword(encPassword);
        userRepository.save(user); //회원가입 잘 됨. : 1234 => 시큐리티로 로그인을 할 수 없음. 이유는 패스워드가 암호화가 안 되어있기 때문에
        return "redirect:/loginForm";
    }

    @GetMapping("/joinProc")
    public @ResponseBody String joinProc(){
        return "회원가입 완료됨!";
    }

    @Secured("ROLE_ADMIN")
    @GetMapping("/info")
    public @ResponseBody String info() {
        return "개인정보";
    }

    @PreAuthorize("hasRole('MANAGER') or hasRole('ADMIN')")
    @GetMapping("/data")
    public @ResponseBody String data() {
        return "데이터 정보";
    }
}