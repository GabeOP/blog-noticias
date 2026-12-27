package com.gabriel.blognoticias.services;

import com.gabriel.blognoticias.models.dto.MeuComentarioDTO;
import com.gabriel.blognoticias.models.dto.PerfilDTO;
import com.gabriel.blognoticias.models.dto.PerfilUpdateDTO;
import com.gabriel.blognoticias.models.dto.PostDTO;
import com.gabriel.blognoticias.models.dto.SenhaUpdateDTO;
import com.gabriel.blognoticias.models.entities.Comentario;
import com.gabriel.blognoticias.models.entities.Permission;
import com.gabriel.blognoticias.models.entities.Post;
import com.gabriel.blognoticias.models.entities.Role;
import com.gabriel.blognoticias.models.entities.Usuario;
import com.gabriel.blognoticias.models.exception.CampoNaoPreenchidoException;
import com.gabriel.blognoticias.models.exception.JaCadastradoException;
import com.gabriel.blognoticias.models.exception.NaoEncontradoException;
import com.gabriel.blognoticias.repositories.ComentarioRepository;
import com.gabriel.blognoticias.repositories.PostRepository;
import com.gabriel.blognoticias.repositories.UsuarioRepository;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class PerfilService {

  private final UsuarioRepository usuarioRepository;
  private final PostRepository postRepository;
  private final ComentarioRepository comentarioRepository;
  private final PasswordEncoder passwordEncoder;
  private final ModelMapper modelMapper;

  public PerfilService(
      UsuarioRepository usuarioRepository,
      PostRepository postRepository,
      ComentarioRepository comentarioRepository,
      PasswordEncoder passwordEncoder,
      ModelMapper modelMapper) {
    this.usuarioRepository = usuarioRepository;
    this.postRepository = postRepository;
    this.comentarioRepository = comentarioRepository;
    this.passwordEncoder = passwordEncoder;
    this.modelMapper = modelMapper;
  }

  @Transactional(readOnly = true)
  public PerfilDTO getPerfilAtual() {
    Usuario usuario = getUsuarioAutenticado();
    int totalPosts = postRepository.findByAutorIdOrderByDataPostagemDesc(usuario.getId()).size();
    int totalComentarios = comentarioRepository.findByAutorComentarioIdOrderByDataComentarioDesc(usuario.getId()).size();

    return new PerfilDTO(
        usuario.getId(),
        usuario.getNome(),
        usuario.getEmail(),
        extractRoles(usuario),
        extractPermissions(usuario),
        totalPosts,
        totalComentarios
    );
  }

  @Transactional
  public Usuario atualizarPerfil(PerfilUpdateDTO dto) {
    if (dto == null
        || dto.getNome() == null || dto.getNome().trim().isEmpty()
        || dto.getEmail() == null || dto.getEmail().trim().isEmpty()) {
      throw new CampoNaoPreenchidoException("Preencha todos os campos.");
    }

    Usuario usuario = getUsuarioAutenticado();
    String novoNome = dto.getNome().trim();
    String novoEmail = dto.getEmail().trim();

    if (usuarioRepository.existsByNomeAndIdNot(novoNome, usuario.getId())) {
      throw new JaCadastradoException("Nome de usuário já está em uso.");
    }

    if (usuarioRepository.existsByEmailAndIdNot(novoEmail, usuario.getId())) {
      throw new JaCadastradoException("E-mail já está em uso.");
    }

    usuario.setNome(novoNome);
    usuario.setEmail(novoEmail);
    return usuarioRepository.save(usuario);
  }

  @Transactional
  public void alterarSenha(SenhaUpdateDTO dto) {
    if (dto == null
        || dto.getSenhaAtual() == null || dto.getSenhaAtual().trim().isEmpty()
        || dto.getNovaSenha() == null || dto.getNovaSenha().trim().isEmpty()) {
      throw new CampoNaoPreenchidoException("Preencha todos os campos.");
    }

    Usuario usuario = getUsuarioAutenticado();

    if (!passwordEncoder.matches(dto.getSenhaAtual(), usuario.getSenha())) {
      throw new IllegalArgumentException("Senha atual incorreta.");
    }

    if (dto.getNovaSenha().length() < 6) {
      throw new IllegalArgumentException("A nova senha deve ter pelo menos 6 caracteres.");
    }

    usuario.setSenha(passwordEncoder.encode(dto.getNovaSenha()));
    usuarioRepository.save(usuario);
  }

  @Transactional(readOnly = true)
  public List<PostDTO> listarMeusPosts() {
    Usuario usuario = getUsuarioAutenticado();
    List<Post> posts = postRepository.findByAutorIdOrderByDataPostagemDesc(usuario.getId());

    return posts.stream().map(post -> {
      PostDTO dto = modelMapper.map(post, PostDTO.class);
      dto.setUpvotes(post.getUpvotes());
      dto.setUpCount(post.getUpCount());
      return dto;
    }).collect(Collectors.toList());
  }

  @Transactional(readOnly = true)
  public List<MeuComentarioDTO> listarMeusComentarios() {
    Usuario usuario = getUsuarioAutenticado();
    List<Comentario> comentarios = comentarioRepository.findByAutorComentarioIdOrderByDataComentarioDesc(usuario.getId());

    return comentarios.stream().map(c -> new MeuComentarioDTO(
        c.getId(),
        c.getComentario(),
        c.getDataComentario(),
        c.getUpCount(),
        c.getPostagem_id() != null ? c.getPostagem_id().getId() : null,
        c.getPostagem_id() != null ? c.getPostagem_id().getTitulo() : null
    )).collect(Collectors.toList());
  }

  private Usuario getUsuarioAutenticado() {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
      throw new AccessDeniedException("Usuário não autenticado.");
    }

    Usuario principal = (Usuario) auth.getPrincipal();
    return usuarioRepository.findById(principal.getId())
        .orElseThrow(() -> new NaoEncontradoException("Usuário não encontrado."));
  }

  public Set<String> extractRoles(Usuario usuario) {
    return usuario.getRoles() != null
        ? usuario.getRoles().stream().map(Role::getNome).collect(Collectors.toSet())
        : Collections.emptySet();
  }

  public Set<String> extractPermissions(Usuario usuario) {
    return usuario.getRoles() != null
        ? usuario.getRoles().stream()
            .filter(r -> r.getPermissions() != null)
            .flatMap(r -> r.getPermissions().stream())
            .map(Permission::getNome)
            .collect(Collectors.toSet())
        : Collections.emptySet();
  }
}
