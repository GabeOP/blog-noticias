package com.gabriel.blognoticias.services;

import com.gabriel.blognoticias.models.dto.FavoritoDTO;
import com.gabriel.blognoticias.models.dto.PostDTO;
import com.gabriel.blognoticias.models.entities.Favorito;
import com.gabriel.blognoticias.models.entities.Post;
import com.gabriel.blognoticias.models.entities.Usuario;
import com.gabriel.blognoticias.models.exception.NaoEncontradoException;
import com.gabriel.blognoticias.repositories.FavoritoRepository;
import com.gabriel.blognoticias.repositories.PostRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class FavoritoServiceTest {

  @InjectMocks
  private FavoritoService favoritoService;

  @Mock
  private FavoritoRepository favoritoRepository;

  @Mock
  private PostRepository postRepository;

  @Mock
  private ModelMapper modelMapper;

  private UUID usuarioId;
  private UUID postId1;
  private UUID postId2;
  private Usuario usuario;
  private Post post1;
  private Post post2;

  @BeforeEach
  void setUp() {
    usuarioId = UUID.randomUUID();
    postId1 = UUID.randomUUID();
    postId2 = UUID.randomUUID();

    usuario = new Usuario(usuarioId, "Gabriel", "gabriel@teste.com", "123");
    post1 = new Post(postId1, "Post 1", "Conteúdo 1", "http://img/1.jpg", usuario);
    post2 = new Post(postId2, "Post 2", "Conteúdo 2", "http://img/2.jpg", usuario);

    UsernamePasswordAuthenticationToken auth =
        new UsernamePasswordAuthenticationToken(usuario, null, Collections.emptyList());
    SecurityContextHolder.getContext().setAuthentication(auth);
  }

  @AfterEach
  void tearDown() {
    SecurityContextHolder.clearContext();
  }

  @Test
  void whenToggleFavoritoNotSavedThenSaveAndReturnTrue() {
    when(postRepository.findById(postId1)).thenReturn(Optional.of(post1));
    when(favoritoRepository.findByUsuarioIdAndPostId(usuarioId, postId1))
        .thenReturn(Optional.empty());
    when(favoritoRepository.save(any(Favorito.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    Map<String, Object> result = favoritoService.toggleFavorito(postId1);

    assertEquals(postId1, result.get("postId"));
    assertEquals(true, result.get("salvo"));
    verify(favoritoRepository, times(1)).save(any(Favorito.class));
    verify(favoritoRepository, never()).delete(any(Favorito.class));
  }

  @Test
  void whenToggleFavoritoAlreadySavedThenDeleteAndReturnFalse() {
    Favorito existente = new Favorito(UUID.randomUUID(), usuario, post1, LocalDateTime.now());
    when(postRepository.findById(postId1)).thenReturn(Optional.of(post1));
    when(favoritoRepository.findByUsuarioIdAndPostId(usuarioId, postId1))
        .thenReturn(Optional.of(existente));

    Map<String, Object> result = favoritoService.toggleFavorito(postId1);

    assertEquals(postId1, result.get("postId"));
    assertEquals(false, result.get("salvo"));
    verify(favoritoRepository, times(1)).delete(existente);
    verify(favoritoRepository, never()).save(any(Favorito.class));
  }

  @Test
  void whenToggleFavoritoPostNotFoundThenThrowNaoEncontradoException() {
    UUID postInexistente = UUID.randomUUID();
    when(postRepository.findById(postInexistente)).thenReturn(Optional.empty());

    assertThrows(NaoEncontradoException.class, () -> favoritoService.toggleFavorito(postInexistente));
    verify(favoritoRepository, never()).save(any(Favorito.class));
    verify(favoritoRepository, never()).delete(any(Favorito.class));
  }

  @Test
  void whenListarMeusFavoritosThenReturnOrderedListOfFavoritoDTO() {
    LocalDateTime maisRecente = LocalDateTime.of(2026, 12, 27, 12, 0);
    LocalDateTime maisAntigo = LocalDateTime.of(2026, 12, 26, 12, 0);

    Favorito favRecente = new Favorito(UUID.randomUUID(), usuario, post2, maisRecente);
    Favorito favAntigo = new Favorito(UUID.randomUUID(), usuario, post1, maisAntigo);

    PostDTO postDTO2 = new PostDTO();
    postDTO2.setId(postId2);
    postDTO2.setTitulo("Post 2");

    PostDTO postDTO1 = new PostDTO();
    postDTO1.setId(postId1);
    postDTO1.setTitulo("Post 1");

    when(favoritoRepository.findByUsuarioIdOrderByDataSalvoDesc(usuarioId))
        .thenReturn(List.of(favRecente, favAntigo));
    when(modelMapper.map(eq(post2), eq(PostDTO.class))).thenReturn(postDTO2);
    when(modelMapper.map(eq(post1), eq(PostDTO.class))).thenReturn(postDTO1);

    List<FavoritoDTO> result = favoritoService.listarMeusFavoritos();

    assertEquals(2, result.size());
    assertEquals(postId2, result.get(0).getPostId());
    assertEquals(maisRecente, result.get(0).getDataSalvo());
    assertEquals("Post 2", result.get(0).getPost().getTitulo());
    assertEquals(postId1, result.get(1).getPostId());
    assertEquals(maisAntigo, result.get(1).getDataSalvo());
    assertEquals("Post 1", result.get(1).getPost().getTitulo());
  }

  @Test
  void whenListarIdsSalvosThenReturnSetOfPostIds() {
    Set<UUID> expectedIds = Set.of(postId1, postId2);
    when(favoritoRepository.findPostIdsByUsuarioId(usuarioId)).thenReturn(expectedIds);

    Set<UUID> result = favoritoService.listarIdsSalvos();

    assertEquals(expectedIds, result);
    verify(favoritoRepository, times(1)).findPostIdsByUsuarioId(usuarioId);
  }
}
