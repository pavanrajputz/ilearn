package in.devigo.ilearn.controller;

import in.devigo.ilearn.dto.RegisterRequest;
import in.devigo.ilearn.dto.UserResponse;
import in.devigo.ilearn.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService service;

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(
            @RequestBody RegisterRequest request
            ){
        UserResponse response = service.register(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
}
