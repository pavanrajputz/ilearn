package in.devigo.ilearn.service;

import in.devigo.ilearn.dto.RegisterRequest;
import in.devigo.ilearn.dto.UserResponse;
import in.devigo.ilearn.entity.User;
import in.devigo.ilearn.exception.DuplicateResourceFound;
import in.devigo.ilearn.exception.InvalidRequest;
import in.devigo.ilearn.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepo;
    private final PasswordEncoder encoder;

    @Transactional
    public UserResponse register(
            RegisterRequest request
    ){
        var email = request.email()
                .strip()
                .toLowerCase(Locale.ROOT);

        if(userRepo.existsByEmail(email)){
            throw new DuplicateResourceFound(
                    "Email is already registered."
            );
        }

        validatePassword(request.password());

        var user = User.builder()
                .name(request.name())
                .email(email)
                .password(
                        encoder
                                .encode(request.password())
                )
                .role(request.role())
                .build();

        var saved = userRepo.save(user);

        return mapToResponse(saved);
    }

    private void validatePassword(String password){
        if(password.getBytes(StandardCharsets.UTF_8)
                .length>72){
            throw new InvalidRequest(
                    "Password must not exceeds 72 characters."
            );
        }
    }

    private UserResponse mapToResponse(User user){
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getCreatedAt()
        );
    }
}
