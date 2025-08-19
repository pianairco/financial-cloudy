package ir.piana.cloud.financial.micro.authorizationserver.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.QueryParam;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/login/oauth2/code/oidc-client")
@Profile("secure")
public class UserLoginOAuth2 {
    @GetMapping
    public ResponseEntity<String> getAuthorizationCode(HttpServletRequest request, @QueryParam("code") String code) {
        System.out.println(code);
        return ResponseEntity.ok("HI");
    }
}
