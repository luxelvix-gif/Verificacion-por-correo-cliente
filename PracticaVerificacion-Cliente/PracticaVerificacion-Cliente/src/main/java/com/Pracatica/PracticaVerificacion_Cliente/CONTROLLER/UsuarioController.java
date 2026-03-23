package com.Pracatica.PracticaVerificacion_Cliente.CONTROLLER;

import com.Pracatica.PracticaVerificacion_Cliente.DTO.LoginRequest;
import com.Pracatica.PracticaVerificacion_Cliente.DTO.ReenvioCorreo;
import com.Pracatica.PracticaVerificacion_Cliente.DTO.UsuarioDTO;
import com.Pracatica.PracticaVerificacion_Cliente.ML.Result;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

@Controller
@RequestMapping("/usuario")
public class UsuarioController {

    private final RestTemplate restTemplate = new RestTemplate();

    private final String URL = "http://localhost:8080/api";

    @GetMapping
    public String index() {
        return "index";
    }

    @GetMapping("/login")
    public String login() {
        return "Login";
    }

    @PostMapping("login")
    public String loginPost(@ModelAttribute LoginRequest loginRequest, Model model) {
        try {
            RestTemplate restTemplate = new RestTemplate();
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<LoginRequest> request = new HttpEntity<>(loginRequest, headers);
            ResponseEntity<Result> response = restTemplate.postForEntity(URL + "/login", request, Result.class);

            if (response.getStatusCode() == HttpStatus.OK) {
                model.addAttribute("success", "Bienvenido");
            }
            return "redirect:/usuario";
        } catch (HttpClientErrorException ex) {
            if (ex.getStatusCode() == HttpStatus.FORBIDDEN) {
                model.addAttribute("error", "Tu cuenta no ha sido verificada");
            } else if (ex.getStatusCode() == HttpStatus.UNAUTHORIZED) {
                model.addAttribute("error", "Email o contraseña incorrectos");
            } else {
                model.addAttribute("error", "Error al iniciar sesion");
            }
            return "login";
        }
    }

    @GetMapping("/registrar")
    public String RegistrarUsuarioVista() {
        return "registro";
    }

    @PostMapping("/registrar")
    public String registrarUsuario(UsuarioDTO usuario, Model model) {
        ResponseEntity<Object> response = restTemplate.postForEntity(URL + "/add", usuario, Object.class);
        model.addAttribute("mensaje", "Registro exitoso. Revisa tu correo para verificar tu cuenta");
        return "registro";
    }

    @GetMapping("/verificar")
    public String VerificarCuenta(@RequestParam String token, Model model) {
        try {
            ResponseEntity<Object> response = restTemplate.getForEntity(URL + "/verify?token=" + token, Object.class);
            if (response.getStatusCode().is2xxSuccessful()) {
                return "verificado";
            } else {
                return "noVerificado";
            }
        } catch (Exception ex) {
            return "noVerificado";
        }
    }

    @GetMapping("/reenviar-correo")
    public String reenviarCorreo() {
        return "CorreoReenvio";
    }

    @PostMapping("/reenviar-verificacion")
    public String reenvio(ReenvioCorreo reenvioCorreo, Model model) {
        Result result = new Result();
        try {
            ResponseEntity<Object> response = restTemplate.postForEntity(URL + "/reenviar-verificacion", reenvioCorreo, Object.class);
            model.addAttribute("mensaje", "Correo enviado, revisa tu bandeja de entrada");
            result.correct = true;
        } catch (Exception ex) {
            result.correct = false;
            result.errorMessage = ex.getLocalizedMessage();
            result.ex = ex;
        }
        return "login";
    }
    
    @GetMapping("/recuperar-password")
    public String recuperarPassword(){
        return "recuperarContraseña";
    }
}
