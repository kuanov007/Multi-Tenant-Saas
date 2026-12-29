package uz.azamatkuanov.multi_tenant.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;
import uz.azamatkuanov.multi_tenant.model.dto.auth.AuthResponse;
import uz.azamatkuanov.multi_tenant.model.dto.auth.LoginRequest;
import uz.azamatkuanov.multi_tenant.model.dto.auth.MeResponse;
import uz.azamatkuanov.multi_tenant.repository.UserRepository;
import uz.azamatkuanov.multi_tenant.security.JwtService;
import uz.azamatkuanov.multi_tenant.security.UserPrincipal;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserRepository userRepository;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        var existingUser = userRepository.findByUsernameAndDeletedFalse(request.username())
                .orElseThrow(() -> new UsernameNotFoundException("Bunday foydalanuvchi ro'yxatdan o'tmagan."));
        if (!existingUser.isActive()) {
            throw new DisabledException("Sizning hisobingiz bloklangan. Administratorga murojaat qiling.");
        }

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password())
        );

        UserPrincipal user = (UserPrincipal) authentication.getPrincipal();
        String token = jwtService.generateToken(user);

        return ResponseEntity.ok(new AuthResponse(
                token,
                user.getId(),
                user.getCompanyId(),
                user.getUsername(),
                user.getRole()
        ));
    }

    @GetMapping("/me")
    public ResponseEntity<MeResponse> me(@AuthenticationPrincipal UserPrincipal user) {
        return ResponseEntity.ok(new MeResponse(
                user.getId(),
                user.getCompanyId(),
                user.getUsername(),
                user.getRole()
        ));
    }
}