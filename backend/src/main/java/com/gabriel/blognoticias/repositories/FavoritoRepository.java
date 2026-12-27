package com.gabriel.blognoticias.repositories;

import com.gabriel.blognoticias.models.entities.Favorito;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface FavoritoRepository extends JpaRepository<Favorito, UUID> {

  Optional<Favorito> findByUsuarioIdAndPostId(UUID usuarioId, UUID postId);

  boolean existsByUsuarioIdAndPostId(UUID usuarioId, UUID postId);

  List<Favorito> findByUsuarioIdOrderByDataSalvoDesc(UUID usuarioId);

  @Query("SELECT f.post.id FROM Favorito f WHERE f.usuario.id = :usuarioId")
  Set<UUID> findPostIdsByUsuarioId(@Param("usuarioId") UUID usuarioId);
}
