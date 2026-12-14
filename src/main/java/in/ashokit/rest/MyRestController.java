
package in.ashokit.rest;

import in.ashokit.binding.AuthenticationRequest;
import in.ashokit.binding.AuthenticationResponse;
import in.ashokit.security.MyUserDetailService;
import in.ashokit.util.JwtUtil;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MyRestController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private MyUserDetailService userDetailService;

    @Autowired
    private JwtUtil jwtUtil;

    // Authentication API
    @PostMapping("/authenticate")
    public ResponseEntity<AuthenticationResponse> authentication(
            @RequestBody AuthenticationRequest request) throws Exception {

        try {

            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsername(),
                            request.getPassword()
                    )
            );

        } catch (Exception e) {

            throw new Exception("Invalid Credentials");
        }

        UserDetails userDetails =
                userDetailService.loadUserByUsername(
                        request.getUsername()
                );

        String jwt = jwtUtil.generateToken(userDetails);

        AuthenticationResponse response =
                new AuthenticationResponse(jwt);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    // Protected API
    @GetMapping("/hello")
    public String sayHello() {
        return "Hello World";
    }
}
