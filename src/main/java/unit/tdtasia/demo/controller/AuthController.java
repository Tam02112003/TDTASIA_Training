package unit.tdtasia.demo.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import unit.tdtasia.demo.dto.reponse.JwtResponse;
import unit.tdtasia.demo.dto.request.LoginRequest;
import unit.tdtasia.demo.dto.request.RegisterRequest;
import unit.tdtasia.demo.service.UserServices;
import unit.tdtasia.demo.utils.auth.JwtUtils;

import java.util.Set;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserServices userServices;
    private final JwtUtils jwtUtils;
    private final AuthenticationManager authenticationManager;

    @PostMapping("/register")
    public Object register(@RequestBody RegisterRequest request) {
        return userServices.register(request.getUsername(), request.getEmail(), request.getPassword(), Set.of("USER"));
    }

    @PostMapping("/login")
    public JwtResponse login(@RequestBody LoginRequest request){
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String token = jwtUtils.generateJwtToken(userDetails.getUsername(),userDetails);
        return  new JwtResponse(token);

    }
}
