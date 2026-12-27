package com.gabriel.blognoticias.controllers;

import com.gabriel.blognoticias.configs.security.TokenService;
import com.gabriel.blognoticias.models.dto.ErrorDTO;
import com.gabriel.blognoticias.models.dto.MeuComentarioDTO;
import com.gabriel.blognoticias.models.dto.PerfilDTO;
import com.gabriel.blognoticias.models.dto.PerfilUpdateDTO;
import com.gabriel.blognoticias.models.dto.PostDTO;
import com.gabriel.blognoticias.models.dto.SenhaUpdateDTO;
import com.gabriel.blognoticias.models.dto.UsuarioAuthDTO;
import com.gabriel.blognoticias.models.entities.Usuario;
import com.gabriel.blognoticias.services.PerfilService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.List;

@RestController
@RequestMapping("/perfil")
public class PerfilController {

  private final PerfilService perfilService;
  private final TokenService tokenService;

  public PerfilController(PerfilService perfilService, TokenService tokenService) {
    this.perfilService = perfilService;
    this.tokenService = tokenService;
  }

  @GetMapping
  public ResponseEntity<PerfilDTO> getPerfil() {
    return ResponseEntity.ok(perfilService.getPerfilAtual());
  }

  @PutMapping
  public ResponseEntity<UsuarioAuthDTO> atualizarPerfil(
      @RequestBody PerfilUpdateDTO dto,
      HttpServletResponse response) {
    Usuario usuarioAtualizado = perfilService.atualizarPerfil(dto);

    String token = tokenService.generateToken(usuarioAtualizado);
    ResponseCookie cookie = ResponseCookie.from("token", token)
        .httpOnly(true)
        .secure(true)
        .path("/")
        .maxAge(Duration.ofHours(2))
        .sameSite("None")
        .build();
    response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());

    UsuarioAuthDTO authDTO = new UsuarioAuthDTO(
        usuarioAtualizado.getId(),
        usuarioAtualizado.getNome(),
        usuarioAtualizado.getEmail(),
        perfilService.extractRoles(usuarioAtualizado),
        perfilService.extractPermissions(usuarioAtualizado)
    );
    return ResponseEntity.ok(authDTO);
  }

  @PutMapping("/senha")
  public ResponseEntity<?> alterarSenha(@RequestBody SenhaUpdateDTO dto) {
    try {
      perfilService.alterarSenha(dto);
      return ResponseEntity.ok("Senha alterada com sucesso.");
    } catch (IllegalArgumentException ex) {
      return ResponseEntity.badRequest().body(new ErrorDTO(ex.getMessage()));
    }
  }

  @GetMapping("/posts")
  public ResponseEntity<List<PostDTO>> listarMeusPosts() {
    return ResponseEntity.ok(perfilService.listarMeusPosts());
  }

  @GetMapping("/comentarios")
  public ResponseEntity<List<MeuComentarioDTO>> listarMeusComentarios() {
    return ResponseEntity.ok(perfilService.listarMeusComentarios());
  }
}
