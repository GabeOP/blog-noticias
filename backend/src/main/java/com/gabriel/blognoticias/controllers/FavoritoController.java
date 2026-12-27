package com.gabriel.blognoticias.controllers;

import com.gabriel.blognoticias.models.dto.FavoritoDTO;
import com.gabriel.blognoticias.services.FavoritoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/favoritos")
public class FavoritoController {

  private final FavoritoService service;

  public FavoritoController(FavoritoService service) {
    this.service = service;
  }

  @GetMapping
  public ResponseEntity<List<FavoritoDTO>> listarMeusFavoritos() {
    return ResponseEntity.ok(service.listarMeusFavoritos());
  }

  @GetMapping("/ids")
  public ResponseEntity<Set<UUID>> listarIdsSalvos() {
    return ResponseEntity.ok(service.listarIdsSalvos());
  }

  @PostMapping("/{postId}")
  public ResponseEntity<Map<String, Object>> toggleFavorito(@PathVariable UUID postId) {
    return ResponseEntity.ok(service.toggleFavorito(postId));
  }
}
