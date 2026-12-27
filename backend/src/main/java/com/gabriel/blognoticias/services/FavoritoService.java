package com.gabriel.blognoticias.services;

import com.gabriel.blognoticias.models.dto.FavoritoDTO;
import com.gabriel.blognoticias.models.dto.PostDTO;
import com.gabriel.blognoticias.models.entities.Favorito;
import com.gabriel.blognoticias.models.entities.Post;
import com.gabriel.blognoticias.models.entities.Usuario;
import com.gabriel.blognoticias.models.exception.NaoEncontradoException;
import com.gabriel.blognoticias.repositories.FavoritoRepository;
import com.gabriel.blognoticias.repositories.PostRepository;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class FavoritoService {

  private final FavoritoRepository favoritoRepository;
  private final PostRepository postRepository;
  private final ModelMapper modelMapper;

  public FavoritoService(
      FavoritoRepository favoritoRepository,
      PostRepository postRepository,
      ModelMapper modelMapper) {
    this.favoritoRepository = favoritoRepository;
    this.postRepository = postRepository;
    this.modelMapper = modelMapper;
  }

  private Usuario getUsuarioAutenticado() {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
      throw new AccessDeniedException("Usuário não autenticado.");
    }
    return (Usuario) auth.getPrincipal();
  }

  @Transactional
  public Map<String, Object> toggleFavorito(UUID postId) {
    Usuario usuarioAtual = getUsuarioAutenticado();
    Post post = postRepository.findById(postId)
        .orElseThrow(() -> new NaoEncontradoException("Postagem não encontrada"));

    Optional<Favorito> favoritoExistente =
        favoritoRepository.findByUsuarioIdAndPostId(usuarioAtual.getId(), postId);

    boolean salvo;
    if (favoritoExistente.isPresent()) {
      favoritoRepository.delete(favoritoExistente.get());
      salvo = false;
    } else {
      Favorito novoFavorito = new Favorito(usuarioAtual, post);
      favoritoRepository.save(novoFavorito);
      salvo = true;
    }

    Map<String, Object> response = new HashMap<>();
    response.put("postId", postId);
    response.put("salvo", salvo);
    return response;
  }

  @Transactional(readOnly = true)
  public List<FavoritoDTO> listarMeusFavoritos() {
    Usuario usuarioAtual = getUsuarioAutenticado();
    return favoritoRepository.findByUsuarioIdOrderByDataSalvoDesc(usuarioAtual.getId())
        .stream()
        .map(favorito -> {
          Post post = favorito.getPost();
          PostDTO postDTO = modelMapper.map(post, PostDTO.class);
          postDTO.setUpvotes(post.getUpvotes());
          postDTO.setUpCount(post.getUpCount());
          return new FavoritoDTO(post.getId(), favorito.getDataSalvo(), postDTO);
        })
        .collect(Collectors.toList());
  }

  @Transactional(readOnly = true)
  public Set<UUID> listarIdsSalvos() {
    Usuario usuarioAtual = getUsuarioAutenticado();
    return favoritoRepository.findPostIdsByUsuarioId(usuarioAtual.getId());
  }
}
