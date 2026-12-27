package com.gabriel.blognoticias.models.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public class MeuComentarioDTO {
  private UUID id;
  private String comentario;
  private LocalDateTime dataComentario;
  private int upCount;
  private UUID postId;
  private String postTitulo;

  public MeuComentarioDTO() {}

  public MeuComentarioDTO(UUID id, String comentario, LocalDateTime dataComentario, int upCount, UUID postId, String postTitulo) {
    this.id = id;
    this.comentario = comentario;
    this.dataComentario = dataComentario;
    this.upCount = upCount;
    this.postId = postId;
    this.postTitulo = postTitulo;
  }

  public UUID getId() {
    return id;
  }

  public void setId(UUID id) {
    this.id = id;
  }

  public String getComentario() {
    return comentario;
  }

  public void setComentario(String comentario) {
    this.comentario = comentario;
  }

  public LocalDateTime getDataComentario() {
    return dataComentario;
  }

  public void setDataComentario(LocalDateTime dataComentario) {
    this.dataComentario = dataComentario;
  }

  public int getUpCount() {
    return upCount;
  }

  public void setUpCount(int upCount) {
    this.upCount = upCount;
  }

  public UUID getPostId() {
    return postId;
  }

  public void setPostId(UUID postId) {
    this.postId = postId;
  }

  public String getPostTitulo() {
    return postTitulo;
  }

  public void setPostTitulo(String postTitulo) {
    this.postTitulo = postTitulo;
  }
}
