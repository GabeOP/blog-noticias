package com.gabriel.blognoticias.models.dto;

public class SenhaUpdateDTO {
  private String senhaAtual;
  private String novaSenha;

  public SenhaUpdateDTO() {}

  public SenhaUpdateDTO(String senhaAtual, String novaSenha) {
    this.senhaAtual = senhaAtual;
    this.novaSenha = novaSenha;
  }

  public String getSenhaAtual() {
    return senhaAtual;
  }

  public void setSenhaAtual(String senhaAtual) {
    this.senhaAtual = senhaAtual;
  }

  public String getNovaSenha() {
    return novaSenha;
  }

  public void setNovaSenha(String novaSenha) {
    this.novaSenha = novaSenha;
  }
}
