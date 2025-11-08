package unit.tdtasia.demo.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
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
@Tag(name = "Block Chain API", description = "Management of Block Chain")
public class AuthController {

    private final UserServices userServices;
    private final JwtUtils jwtUtils;
    private final AuthenticationManager authenticationManager;

    public AuthController(UserServices userServices, JwtUtils jwtUtils, AuthenticationManager authenticationManager) {
        this.userServices = userServices;
        this.jwtUtils = jwtUtils;
        this.authenticationManager = authenticationManager;
    }

    //TODO: RESPONSE MESSAGE USERNAME ALREADY EXISTS
    //TODO: RESPONSE MESSAGE EMAIL ALREADY EXISTS
    @PostMapping("/register")
    public Object register(@Valid @RequestBody RegisterRequest request) {
        return userServices.register(request.getUsername(), request.getEmail(), request.getPassword(), Set.of("USER"));
    }

    @PostMapping("/login")
    public JwtResponse login(@Valid @RequestBody LoginRequest request){
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String token = jwtUtils.generateJwtToken(userDetails.getUsername(),userDetails);
        return  new JwtResponse(token);

    }
}
