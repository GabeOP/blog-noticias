package com.gabriel.blognoticias.controllers;

import com.gabriel.blognoticias.configs.security.TokenService;
import com.gabriel.blognoticias.models.dto.PerfilDTO;
import com.gabriel.blognoticias.models.dto.PerfilUpdateDTO;
import com.gabriel.blognoticias.models.dto.PostDTO;
import com.gabriel.blognoticias.models.entities.Usuario;
import com.gabriel.blognoticias.services.PerfilService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.nullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class PerfilControllerTest {

  private static final UUID USER_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
  private static final UUID POST_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");

  @Mock
  private PerfilService perfilService;

  @Mock
  private TokenService tokenService;

  private MockMvc mockMvc;

  @BeforeEach
  void setUp() {
    PerfilController controller = new PerfilController(perfilService, tokenService);
    mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
  }

  @Test
  void getPerfilShouldReturnPerfilDtoWithoutRolesOrPermissions() throws Exception {
    PerfilDTO perfil = new PerfilDTO(USER_ID, "gabriel", "gabriel@teste.com", 3, 5);
    when(perfilService.getPerfilAtual()).thenReturn(perfil);

    mockMvc.perform(get("/perfil").accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(USER_ID.toString()))
        .andExpect(jsonPath("$.nome").value("gabriel"))
        .andExpect(jsonPath("$.email").value("gabriel@teste.com"))
        .andExpect(jsonPath("$.totalPosts").value(3))
        .andExpect(jsonPath("$.totalComentarios").value(5))
        .andExpect(jsonPath("$.roles").doesNotExist())
        .andExpect(jsonPath("$.permissions").doesNotExist());
  }

  @Test
  void putPerfilShouldReturnUpdatedPerfilDtoWithCookieAndWithoutRolesOrPermissions() throws Exception {
    Usuario usuarioAtualizado = new Usuario(USER_ID, "gabrielNovo", "senhaCodificada", "novo@teste.com");
    PerfilDTO perfilAtualizado = new PerfilDTO(USER_ID, "gabrielNovo", "novo@teste.com", 3, 5);

    when(perfilService.atualizarPerfil(any(PerfilUpdateDTO.class))).thenReturn(usuarioAtualizado);
    when(tokenService.generateToken(usuarioAtualizado)).thenReturn("jwt-token-atualizado");
    when(perfilService.getPerfilAtual()).thenReturn(perfilAtualizado);

    mockMvc.perform(put("/perfil")
            .contentType(MediaType.APPLICATION_JSON)
            .accept(MediaType.APPLICATION_JSON)
            .content("{\"nome\":\"gabrielNovo\",\"email\":\"novo@teste.com\"}"))
        .andExpect(status().isOk())
        .andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("token=jwt-token-atualizado")))
        .andExpect(jsonPath("$.id").value(USER_ID.toString()))
        .andExpect(jsonPath("$.nome").value("gabrielNovo"))
        .andExpect(jsonPath("$.email").value("novo@teste.com"))
        .andExpect(jsonPath("$.totalPosts").value(3))
        .andExpect(jsonPath("$.totalComentarios").value(5))
        .andExpect(jsonPath("$.roles").doesNotExist())
        .andExpect(jsonPath("$.permissions").doesNotExist());
  }

  @Test
  void getPerfilPostsShouldNotSerializeAutorRolesOrPermissions() throws Exception {
    PostDTO post = new PostDTO(
        POST_ID,
        "Título do Post",
        "Conteúdo",
        "https://img.com/a.jpg",
        LocalDateTime.of(2026, 12, 28, 10, 0),
        null);
    when(perfilService.listarMeusPosts()).thenReturn(List.of(post));

    mockMvc.perform(get("/perfil/posts").accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].id").value(POST_ID.toString()))
        .andExpect(jsonPath("$[0].titulo").value("Título do Post"))
        .andExpect(jsonPath("$[0].autor").value(nullValue()))
        .andExpect(jsonPath("$[0].autor.roles").doesNotExist())
        .andExpect(jsonPath("$[0].autor.permissions").doesNotExist());
  }
}
