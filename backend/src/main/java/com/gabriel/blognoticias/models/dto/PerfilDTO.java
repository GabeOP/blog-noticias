package com.gabriel.blognoticias.models.dto;

import java.util.UUID;

public class PerfilDTO {
  private UUID id;
  private String nome;
  private String email;
  private int totalPosts;
  private int totalComentarios;

  public PerfilDTO() {}

  public PerfilDTO(UUID id, String nome, String email, int totalPosts, int totalComentarios) {
    this.id = id;
    this.nome = nome;
    this.email = email;
    this.totalPosts = totalPosts;
    this.totalComentarios = totalComentarios;
  }

  public UUID getId() {
    return id;
  }

  public void setId(UUID id) {
    this.id = id;
  }

  public String getNome() {
    return nome;
  }

  public void setNome(String nome) {
    this.nome = nome;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public int getTotalPosts() {
    return totalPosts;
  }

  public void setTotalPosts(int totalPosts) {
    this.totalPosts = totalPosts;
  }

  public int getTotalComentarios() {
    return totalComentarios;
  }

  public void setTotalComentarios(int totalComentarios) {
    this.totalComentarios = totalComentarios;
  }
}
