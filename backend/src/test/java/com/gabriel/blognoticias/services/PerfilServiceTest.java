package com.gabriel.blognoticias.services;

import com.gabriel.blognoticias.models.dto.MeuComentarioDTO;
import com.gabriel.blognoticias.models.dto.PerfilDTO;
import com.gabriel.blognoticias.models.dto.PerfilUpdateDTO;
import com.gabriel.blognoticias.models.dto.PostDTO;
import com.gabriel.blognoticias.models.dto.SenhaUpdateDTO;
import com.gabriel.blognoticias.models.dto.UsuarioResponseDTO;
import com.gabriel.blognoticias.models.entities.Comentario;
import com.gabriel.blognoticias.models.entities.Permission;
import com.gabriel.blognoticias.models.entities.Post;
import com.gabriel.blognoticias.models.entities.Role;
import com.gabriel.blognoticias.models.entities.Usuario;
import com.gabriel.blognoticias.models.exception.JaCadastradoException;
import com.gabriel.blognoticias.repositories.ComentarioRepository;
import com.gabriel.blognoticias.repositories.PostRepository;
import com.gabriel.blognoticias.repositories.UsuarioRepository;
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
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PerfilServiceTest {

  private static final UUID USER_ID = UUID.randomUUID();

  @InjectMocks
  private PerfilService perfilService;

  @Mock
  private UsuarioRepository usuarioRepository;

  @Mock
  private PostRepository postRepository;

  @Mock
  private ComentarioRepository comentarioRepository;

  @Mock
  private PasswordEncoder passwordEncoder;

  @Mock
  private ModelMapper modelMapper;

  private Usuario usuario;
  private Post post;
  private Comentario comentario;

  @BeforeEach
  void setUp() {
    Permission perm = new Permission();
    perm.setNome("POST_CREATE");

    Role role = new Role();
    role.setNome("ROLE_COMUM");
    role.setPermissions(Set.of(perm));

    usuario = new Usuario(USER_ID, "gabriel", "senhaCodificada", "gabriel@teste.com");
    usuario.setRoles(Set.of(role));

    post = new Post(UUID.randomUUID(), "Título do Post", "Conteúdo", "https://img.com/a.jpg", usuario);
    comentario = new Comentario(UUID.randomUUID(), post, usuario, "Ótimo post!");

    UsernamePasswordAuthenticationToken auth =
        new UsernamePasswordAuthenticationToken(usuario, null, usuario.getAuthorities());
    SecurityContextHolder.getContext().setAuthentication(auth);
  }

  @AfterEach
  void tearDown() {
    SecurityContextHolder.clearContext();
  }

  @Test
  void shouldReturnPerfilAtualWithCounts() {
    when(usuarioRepository.findById(USER_ID)).thenReturn(Optional.of(usuario));
    when(postRepository.findByAutorIdOrderByDataPostagemDesc(USER_ID)).thenReturn(List.of(post));
    when(comentarioRepository.findByAutorComentarioIdOrderByDataComentarioDesc(USER_ID)).thenReturn(List.of(comentario));

    PerfilDTO perfil = perfilService.getPerfilAtual();

    assertEquals(USER_ID, perfil.getId());
    assertEquals("gabriel", perfil.getNome());
    assertEquals("gabriel@teste.com", perfil.getEmail());
    assertEquals(1, perfil.getTotalPosts());
    assertEquals(1, perfil.getTotalComentarios());
  }

  @Test
  void shouldUpdatePerfilSuccessfully() {
    PerfilUpdateDTO dto = new PerfilUpdateDTO("novoNome", "novo@teste.com");
    when(usuarioRepository.findById(USER_ID)).thenReturn(Optional.of(usuario));
    when(usuarioRepository.existsByNomeAndIdNot("novoNome", USER_ID)).thenReturn(false);
    when(usuarioRepository.existsByEmailAndIdNot("novo@teste.com", USER_ID)).thenReturn(false);
    when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

    Usuario atualizado = perfilService.atualizarPerfil(dto);

    assertEquals("novoNome", atualizado.getNome());
    assertEquals("novo@teste.com", atualizado.getEmail());
    verify(usuarioRepository).save(usuario);
  }

  @Test
  void shouldThrowJaCadastradoWhenNomeAlreadyExists() {
    PerfilUpdateDTO dto = new PerfilUpdateDTO("existente", "novo@teste.com");
    when(usuarioRepository.findById(USER_ID)).thenReturn(Optional.of(usuario));
    when(usuarioRepository.existsByNomeAndIdNot("existente", USER_ID)).thenReturn(true);

    assertThrows(JaCadastradoException.class, () -> perfilService.atualizarPerfil(dto));
    verify(usuarioRepository, never()).save(any());
  }

  @Test
  void shouldThrowJaCadastradoWhenEmailAlreadyExists() {
    PerfilUpdateDTO dto = new PerfilUpdateDTO("novoNome", "existente@teste.com");
    when(usuarioRepository.findById(USER_ID)).thenReturn(Optional.of(usuario));
    when(usuarioRepository.existsByNomeAndIdNot("novoNome", USER_ID)).thenReturn(false);
    when(usuarioRepository.existsByEmailAndIdNot("existente@teste.com", USER_ID)).thenReturn(true);

    assertThrows(JaCadastradoException.class, () -> perfilService.atualizarPerfil(dto));
    verify(usuarioRepository, never()).save(any());
  }

  @Test
  void shouldAlterarSenhaSuccessfully() {
    SenhaUpdateDTO dto = new SenhaUpdateDTO("senhaAntiga", "novaSenha123");
    when(usuarioRepository.findById(USER_ID)).thenReturn(Optional.of(usuario));
    when(passwordEncoder.matches("senhaAntiga", "senhaCodificada")).thenReturn(true);
    when(passwordEncoder.encode("novaSenha123")).thenReturn("novaSenhaCodificada");

    perfilService.alterarSenha(dto);

    assertEquals("novaSenhaCodificada", usuario.getSenha());
    verify(usuarioRepository).save(usuario);
  }

  @Test
  void shouldThrowWhenSenhaAtualIsIncorrect() {
    SenhaUpdateDTO dto = new SenhaUpdateDTO("errada", "novaSenha123");
    when(usuarioRepository.findById(USER_ID)).thenReturn(Optional.of(usuario));
    when(passwordEncoder.matches("errada", "senhaCodificada")).thenReturn(false);

    assertThrows(IllegalArgumentException.class, () -> perfilService.alterarSenha(dto));
    verify(usuarioRepository, never()).save(any());
  }

  @Test
  void shouldListMeusPosts() {
    PostDTO postDTO = new PostDTO();
    postDTO.setId(post.getId());
    postDTO.setTitulo(post.getTitulo());
    postDTO.setAutor(new UsuarioResponseDTO(USER_ID, "gabriel"));

    when(usuarioRepository.findById(USER_ID)).thenReturn(Optional.of(usuario));
    when(postRepository.findByAutorIdOrderByDataPostagemDesc(USER_ID)).thenReturn(List.of(post));
    when(modelMapper.map(post, PostDTO.class)).thenReturn(postDTO);

    List<PostDTO> result = perfilService.listarMeusPosts();

    assertEquals(1, result.size());
    assertEquals("Título do Post", result.get(0).getTitulo());
    assertNull(result.get(0).getAutor());
  }

  @Test
  void shouldListMeusComentarios() {
    when(usuarioRepository.findById(USER_ID)).thenReturn(Optional.of(usuario));
    when(comentarioRepository.findByAutorComentarioIdOrderByDataComentarioDesc(USER_ID)).thenReturn(List.of(comentario));

    List<MeuComentarioDTO> result = perfilService.listarMeusComentarios();

    assertEquals(1, result.size());
    assertEquals("Ótimo post!", result.get(0).getComentario());
    assertEquals(post.getId(), result.get(0).getPostId());
    assertEquals("Título do Post", result.get(0).getPostTitulo());
  }
}
