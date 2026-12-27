package com.gabriel.blognoticias.models.entities;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.UUID;

@Entity
@Table(name = "favorito", uniqueConstraints = @UniqueConstraint(columnNames = {"usuario_id", "post_id"}))
public class Favorito {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @ManyToOne(fetch = FetchType.EAGER)
  @JoinColumn(name = "usuario_id", nullable = false)
  private Usuario usuario;

  @ManyToOne(fetch = FetchType.EAGER)
  @JoinColumn(name = "post_id", nullable = false)
  private Post post;

  private LocalDateTime dataSalvo = LocalDateTime.now(ZoneId.of("America/Sao_Paulo"));

  public Favorito() {}

  public Favorito(Usuario usuario, Post post) {
    this.usuario = usuario;
    this.post = post;
    this.dataSalvo = LocalDateTime.now(ZoneId.of("America/Sao_Paulo"));
  }

  public Favorito(UUID id, Usuario usuario, Post post, LocalDateTime dataSalvo) {
    this.id = id;
    this.usuario = usuario;
    this.post = post;
    this.dataSalvo = dataSalvo;
  }

  @PrePersist
  public void prePersist() {
    if (this.dataSalvo == null) {
      this.dataSalvo = LocalDateTime.now(ZoneId.of("America/Sao_Paulo"));
    }
  }

  public UUID getId() {
    return id;
  }

  public void setId(UUID id) {
    this.id = id;
  }

  public Usuario getUsuario() {
    return usuario;
  }

  public void setUsuario(Usuario usuario) {
    this.usuario = usuario;
  }

  public Post getPost() {
    return post;
  }

  public void setPost(Post post) {
    this.post = post;
  }

  public LocalDateTime getDataSalvo() {
    return dataSalvo;
  }

  public void setDataSalvo(LocalDateTime dataSalvo) {
    this.dataSalvo = dataSalvo;
  }
}
