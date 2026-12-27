import API from '../axios/config';

export async function getFavoritos() {
  const response = await API.get('/favoritos');
  return response.data;
}

export async function getFavoritoIds() {
  const response = await API.get('/favoritos/ids');
  return response.data;
}

export async function toggleFavorito(postId) {
  const response = await API.post(`/favoritos/${postId}`);
  return response.data;
}
