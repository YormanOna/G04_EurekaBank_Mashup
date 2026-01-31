package ec.edu.monster.controller;

import ec.edu.monster.dto.LoginRequest;
import ec.edu.monster.dto.LoginResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final String VALID_USER = "MONSTER";
    private static final String VALID_PASSWORD = "MONSTER9";

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest loginRequest) {
        if (loginRequest.getUser() == null || loginRequest.getPassword() == null) {
            return ResponseEntity.badRequest()
                    .body(new LoginResponse(false, "Usuario y contraseña son requeridos", null));
        }

        if (VALID_USER.equals(loginRequest.getUser()) && 
            VALID_PASSWORD.equals(loginRequest.getPassword())) {
            return ResponseEntity.ok(
                    new LoginResponse(true, "Login exitoso", loginRequest.getUser())
            );
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new LoginResponse(false, "Credenciales inválidas", null));
        }
    }
}
