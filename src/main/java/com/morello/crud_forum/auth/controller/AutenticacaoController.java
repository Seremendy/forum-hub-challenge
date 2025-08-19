// api/auth/AutenticacaoController.java
package com.morello.crud_forum.auth.controller;

import com.morello.crud_forum.auth.dto.LoginRequest;
import com.morello.crud_forum.auth.dto.TokenResponse;
import com.morello.crud_forum.auth.domain.Usuario;
import com.morello.crud_forum.security.TokenService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AutenticacaoController {

    private final AuthenticationManager authManager;
    private final TokenService tokenService;

    public AutenticacaoController(AuthenticationManager authManager, TokenService tokenService) {
        this.authManager = authManager;
        this.tokenService = tokenService;
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@RequestBody @Valid LoginRequest body) {
        var credentials = new UsernamePasswordAuthenticationToken(body.login(), body.senha());
        var auth = authManager.authenticate(credentials);
        var user = (Usuario) auth.getPrincipal();
        var jwt = tokenService.gerarToken(user);
        return ResponseEntity.ok(new TokenResponse(jwt, "Bearer"));
    }
}
