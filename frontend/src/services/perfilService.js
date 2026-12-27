import API from '../axios/config';

export const perfilService = {
  getPerfil: async () => {
    const response = await API.get('/perfil');
    return response.data;
  },

  atualizarPerfil: async (dados) => {
    const response = await API.put('/perfil', dados);
    return response.data;
  },

  alterarSenha: async (dados) => {
    const response = await API.put('/perfil/senha', dados);
    return response.data;
  },

  getMeusPosts: async () => {
    const response = await API.get('/perfil/posts');
    return response.data;
  },

  getMeusComentarios: async () => {
    const response = await API.get('/perfil/comentarios');
    return response.data;
  }
};
