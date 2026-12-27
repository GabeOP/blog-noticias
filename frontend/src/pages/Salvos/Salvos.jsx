import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Bookmark, Clock, ArrowLeft } from 'lucide-react';
import { PostCard } from '../../components/PostCard/PostCard';
import { getFavoritos, toggleFavorito } from '../../services/favoritoService';
import './Salvos.css';

export function Salvos() {
  const [favoritos, setFavoritos] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    const fetchFavoritos = async () => {
      setLoading(true);
      setError(null);
      try {
        const data = await getFavoritos();
        setFavoritos(Array.isArray(data) ? data : []);
      } catch (err) {
        setError(err.response?.data?.message || 'Erro ao carregar posts salvos.');
      } finally {
        setLoading(false);
      }
    };

    fetchFavoritos();
  }, []);

  const formatarDataSalvo = (dataVal) => {
    if (!dataVal) return '';
    try {
      let date;
      if (Array.isArray(dataVal)) {
        date = new Date(
          dataVal[0],
          dataVal[1] - 1,
          dataVal[2],
          dataVal[3] || 0,
          dataVal[4] || 0
        );
      } else {
        date = new Date(dataVal);
      }
      if (isNaN(date.getTime())) return String(dataVal);
      return new Intl.DateTimeFormat('pt-BR', {
        day: '2-digit',
        month: '2-digit',
        year: 'numeric',
        hour: '2-digit',
        minute: '2-digit',
      }).format(date);
    } catch {
      return String(dataVal);
    }
  };

  const handleToggleSave = async (postId) => {
    const previous = favoritos;
    setFavoritos((prev) => prev.filter((item) => item.postId !== postId));
    try {
      const res = await toggleFavorito(postId);
      if (res?.salvo) {
        setFavoritos(previous);
      }
    } catch (err) {
      console.error('Erro ao atualizar favorito:', err);
      setFavoritos(previous);
    }
  };

  const handleDeletePost = (deletedId) => {
    setFavoritos((prev) => prev.filter((item) => item.postId !== deletedId));
  };

  return (
    <div className="salvos-container">
      <div className="salvos-header">
        <div>
          <Link to="/" className="salvos-back-link">
            <ArrowLeft size={16} /> Voltar para o feed
          </Link>
          <h1 className="salvos-title">
            <Bookmark size={24} /> Posts Salvos
          </h1>
        </div>
        {!loading && favoritos.length > 0 && (
          <span className="salvos-count">
            {favoritos.length} {favoritos.length === 1 ? 'post salvo' : 'posts salvos'}
          </span>
        )}
      </div>

      {loading ? (
        <div className="salvos-state">Carregando seus posts salvos...</div>
      ) : error ? (
        <div className="salvos-state salvos-error">{error}</div>
      ) : favoritos.length === 0 ? (
        <div className="salvos-empty">
          <Bookmark size={40} color="#94a3b8" />
          <h2>Nenhum post salvo ainda</h2>
          <p>
            Clique no ícone de marcador em qualquer publicação para salvá-la aqui e ler mais tarde.
          </p>
          <Link to="/" className="salvos-empty-btn">
            Explorar postagens
          </Link>
        </div>
      ) : (
        <div className="salvos-list">
          {favoritos.map((item) => {
            const post = item.post;
            if (!post) return null;
            return (
              <div key={item.postId} className="salvos-item">
                {item.dataSalvo && (
                  <div className="salvos-item-date">
                    <Clock size={13} />
                    <span>Salvo em {formatarDataSalvo(item.dataSalvo)}</span>
                  </div>
                )}
                <PostCard
                  id={post.id}
                  titulo={post.titulo}
                  conteudo={post.conteudo}
                  autor={post.autor}
                  imagem={post.linkImagem}
                  dataPostagem={post.dataPostagem}
                  upCount={post.upCount}
                  upvotes={post.upvotes}
                  isSaved={true}
                  onToggleSave={handleToggleSave}
                  onDelete={handleDeletePost}
                />
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
}
