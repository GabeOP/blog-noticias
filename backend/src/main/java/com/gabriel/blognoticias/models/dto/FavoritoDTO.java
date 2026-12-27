package com.gabriel.blognoticias.models.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public class FavoritoDTO {
  private UUID postId;
  private LocalDateTime dataSalvo;
  private PostDTO post;

  public FavoritoDTO() {}

  public FavoritoDTO(UUID postId, LocalDateTime dataSalvo, PostDTO post) {
    this.postId = postId;
    this.dataSalvo = dataSalvo;
    this.post = post;
  }

  public UUID getPostId() {
    return postId;
  }

  public void setPostId(UUID postId) {
    this.postId = postId;
  }

  public LocalDateTime getDataSalvo() {
    return dataSalvo;
  }

  public void setDataSalvo(LocalDateTime dataSalvo) {
    this.dataSalvo = dataSalvo;
  }

  public PostDTO getPost() {
    return post;
  }

  public void setPost(PostDTO post) {
    this.post = post;
  }
}
