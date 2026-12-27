import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { perfilService } from '../../services/perfilService';
import {
  User,
  Shield,
  Key,
  FileText,
  MessageSquare,
  ThumbsUp,
  Edit2,
  ExternalLink,
  CheckCircle,
  AlertCircle,
  Lock
} from 'lucide-react';
import './Perfil.css';

const formatDate = (dateValue) => {
  if (!dateValue) return '';
  const date = new Date(dateValue);
  if (Number.isNaN(date.getTime())) return String(dateValue);
  return date.toLocaleDateString('pt-BR', {
    day: '2-digit',
    month: '2-digit',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit'
  });
};

export const Perfil = () => {
  const [perfil, setPerfil] = useState(null);
  const [posts, setPosts] = useState([]);
  const [comentarios, setComentarios] = useState([]);
  const [activeTab, setActiveTab] = useState('posts');
  const [loading, setLoading] = useState(true);
  const [loadError, setLoadError] = useState('');

  // Formulário de dados da conta
  const [nome, setNome] = useState('');
  const [email, setEmail] = useState('');
  const [savingPerfil, setSavingPerfil] = useState(false);
  const [perfilFeedback, setPerfilFeedback] = useState(null);

  // Formulário de alteração de senha
  const [senhaAtual, setSenhaAtual] = useState('');
  const [novaSenha, setNovaSenha] = useState('');
  const [confirmarNovaSenha, setConfirmarNovaSenha] = useState('');
  const [savingSenha, setSavingSenha] = useState(false);
  const [senhaFeedback, setSenhaFeedback] = useState(null);

  const loadAll = async () => {
    setLoading(true);
    setLoadError('');
    try {
      const [perfilData, postsData, comentariosData] = await Promise.all([
        perfilService.getPerfil(),
        perfilService.getMeusPosts(),
        perfilService.getMeusComentarios()
      ]);
      setPerfil(perfilData);
      setNome(perfilData.nome || '');
      setEmail(perfilData.email || '');
      setPosts(postsData || []);
      setComentarios(comentariosData || []);
    } catch (err) {
      console.error('Erro ao carregar perfil:', err);
      setLoadError(
        err.response?.data?.msg ||
          err.response?.data?.message ||
          'Não foi possível carregar os dados do seu perfil.'
      );
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadAll();
  }, []);

  const handleSalvarPerfil = async (e) => {
    e.preventDefault();
    setPerfilFeedback(null);

    if (!nome.trim() || !email.trim()) {
      setPerfilFeedback({ type: 'error', message: 'Preencha nome e e-mail.' });
      return;
    }

    setSavingPerfil(true);
    try {
      const updated = await perfilService.atualizarPerfil({
        nome: nome.trim(),
        email: email.trim()
      });
      setPerfil((prev) => (prev ? { ...prev, ...updated } : updated));
      setNome(updated.nome || '');
      setEmail(updated.email || '');
      setPerfilFeedback({
        type: 'success',
        message: 'Perfil atualizado com sucesso.'
      });
    } catch (err) {
      console.error('Erro ao atualizar perfil:', err);
      setPerfilFeedback({
        type: 'error',
        message:
          err.response?.data?.msg ||
          err.response?.data?.message ||
          'Erro ao atualizar perfil.'
      });
    } finally {
      setSavingPerfil(false);
    }
  };

  const handleAlterarSenha = async (e) => {
    e.preventDefault();
    setSenhaFeedback(null);

    if (!senhaAtual.trim() || !novaSenha.trim() || !confirmarNovaSenha.trim()) {
      setSenhaFeedback({ type: 'error', message: 'Preencha todos os campos de senha.' });
      return;
    }

    if (novaSenha.length < 6) {
      setSenhaFeedback({
        type: 'error',
        message: 'A nova senha deve ter pelo menos 6 caracteres.'
      });
      return;
    }

    if (novaSenha !== confirmarNovaSenha) {
      setSenhaFeedback({
        type: 'error',
        message: 'A confirmação da nova senha não coincide.'
      });
      return;
    }

    setSavingSenha(true);
    try {
      await perfilService.alterarSenha({ senhaAtual, novaSenha });
      setSenhaAtual('');
      setNovaSenha('');
      setConfirmarNovaSenha('');
      setSenhaFeedback({ type: 'success', message: 'Senha alterada com sucesso.' });
    } catch (err) {
      console.error('Erro ao alterar senha:', err);
      setSenhaFeedback({
        type: 'error',
        message:
          err.response?.data?.msg ||
          err.response?.data?.message ||
          'Erro ao alterar senha.'
      });
    } finally {
      setSavingSenha(false);
    }
  };

  if (loading) {
    return (
      <div className="perfil-container">
        <div className="perfil-loading">Carregando seu perfil...</div>
      </div>
    );
  }

  if (loadError) {
    return (
      <div className="perfil-container">
        <div className="perfil-alert perfil-alert-error">
          <AlertCircle size={18} />
          <span>{loadError}</span>
        </div>
      </div>
    );
  }

  const roles = perfil?.roles || [];
  const permissions = perfil?.permissions || [];

  return (
    <div className="perfil-container">
      {/* Cabeçalho / Resumo */}
      <section className="perfil-summary-card">
        <div className="perfil-identity">
          <div className="perfil-avatar">
            {perfil?.nome?.substring(0, 2).toUpperCase() || <User size={28} />}
          </div>
          <div>
            <h2>{perfil?.nome}</h2>
            <p className="perfil-email">{perfil?.email}</p>
          </div>
        </div>

        <div className="perfil-stats">
          <div className="perfil-stat-item">
            <FileText size={18} />
            <div>
              <strong>{perfil?.totalPosts ?? posts.length}</strong>
              <span>Posts</span>
            </div>
          </div>
          <div className="perfil-stat-item">
            <MessageSquare size={18} />
            <div>
              <strong>{perfil?.totalComentarios ?? comentarios.length}</strong>
              <span>Comentários</span>
            </div>
          </div>
        </div>

        <div className="perfil-authorities">
          <div className="perfil-authority-group">
            <span className="perfil-authority-label">
              <Shield size={14} /> Cargos (Roles)
            </span>
            <div className="perfil-badges">
              {roles.length === 0 ? (
                <span className="perfil-muted">Nenhum cargo atribuído</span>
              ) : (
                roles.map((r) => (
                  <span
                    key={r}
                    className={`perfil-role-badge ${
                      r === 'ROLE_ADMIN' ? 'admin' : r === 'ROLE_COMUM' ? 'comum' : 'custom'
                    }`}
                  >
                    {r}
                  </span>
                ))
              )}
            </div>
          </div>

          <div className="perfil-authority-group">
            <span className="perfil-authority-label">
              <Key size={14} /> Permissões
            </span>
            <div className="perfil-badges">
              {permissions.length === 0 ? (
                <span className="perfil-muted">Nenhuma permissão granular</span>
              ) : (
                permissions.map((p) => (
                  <span key={p} className="perfil-perm-chip">
                    {p}
                  </span>
                ))
              )}
            </div>
          </div>
        </div>
      </section>

      {/* Formulários */}
      <section className="perfil-forms-grid">
        <form className="perfil-card" onSubmit={handleSalvarPerfil}>
          <h3>
            <User size={18} /> Dados da Conta
          </h3>

          {perfilFeedback && (
            <div className={`perfil-alert perfil-alert-${perfilFeedback.type}`}>
              {perfilFeedback.type === 'success' ? (
                <CheckCircle size={16} />
              ) : (
                <AlertCircle size={16} />
              )}
              <span>{perfilFeedback.message}</span>
            </div>
          )}

          <div className="perfil-form-group">
            <label htmlFor="perfil-nome">Nome de usuário</label>
            <input
              id="perfil-nome"
              type="text"
              value={nome}
              onChange={(e) => setNome(e.target.value)}
              disabled={savingPerfil}
            />
          </div>

          <div className="perfil-form-group">
            <label htmlFor="perfil-email">E-mail</label>
            <input
              id="perfil-email"
              type="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              disabled={savingPerfil}
            />
          </div>

          <button type="submit" className="perfil-btn-primary" disabled={savingPerfil}>
            {savingPerfil ? 'Salvando...' : 'Salvar alterações'}
          </button>
        </form>

        <form className="perfil-card" onSubmit={handleAlterarSenha}>
          <h3>
            <Lock size={18} /> Alterar Senha
          </h3>

          {senhaFeedback && (
            <div className={`perfil-alert perfil-alert-${senhaFeedback.type}`}>
              {senhaFeedback.type === 'success' ? (
                <CheckCircle size={16} />
              ) : (
                <AlertCircle size={16} />
              )}
              <span>{senhaFeedback.message}</span>
            </div>
          )}

          <div className="perfil-form-group">
            <label htmlFor="senha-atual">Senha atual</label>
            <input
              id="senha-atual"
              type="password"
              value={senhaAtual}
              onChange={(e) => setSenhaAtual(e.target.value)}
              disabled={savingSenha}
            />
          </div>

          <div className="perfil-form-group">
            <label htmlFor="nova-senha">Nova senha</label>
            <input
              id="nova-senha"
              type="password"
              value={novaSenha}
              onChange={(e) => setNovaSenha(e.target.value)}
              disabled={savingSenha}
            />
          </div>

          <div className="perfil-form-group">
            <label htmlFor="confirmar-nova-senha">Confirmar nova senha</label>
            <input
              id="confirmar-nova-senha"
              type="password"
              value={confirmarNovaSenha}
              onChange={(e) => setConfirmarNovaSenha(e.target.value)}
              disabled={savingSenha}
            />
          </div>

          <button type="submit" className="perfil-btn-primary" disabled={savingSenha}>
            {savingSenha ? 'Alterando...' : 'Atualizar senha'}
          </button>
        </form>
      </section>

      {/* Abas de Atividade */}
      <section className="perfil-activity">
        <div className="perfil-tabs">
          <button
            type="button"
            className={`perfil-tab-btn ${activeTab === 'posts' ? 'active' : ''}`}
            onClick={() => setActiveTab('posts')}
          >
            <FileText size={16} />
            <span>Meus Posts</span>
            <span className="perfil-tab-count">{posts.length}</span>
          </button>

          <button
            type="button"
            className={`perfil-tab-btn ${activeTab === 'comentarios' ? 'active' : ''}`}
            onClick={() => setActiveTab('comentarios')}
          >
            <MessageSquare size={16} />
            <span>Meus Comentários</span>
            <span className="perfil-tab-count">{comentarios.length}</span>
          </button>
        </div>

        {activeTab === 'posts' && (
          <div className="perfil-list">
            {posts.length === 0 ? (
              <div className="perfil-empty">Você ainda não publicou nenhum post.</div>
            ) : (
              posts.map((post) => (
                <article key={post.id} className="perfil-item-card">
                  <div className="perfil-item-content">
                    <h4>{post.titulo}</h4>
                    <div className="perfil-item-meta">
                      <span>{formatDate(post.dataPostagem)}</span>
                      <span className="perfil-upvotes">
                        <ThumbsUp size={13} /> {post.upCount ?? 0}
                      </span>
                    </div>
                  </div>
                  <div className="perfil-item-actions">
                    <Link to={`/post?id=${post.id}`} className="perfil-btn-secondary">
                      <ExternalLink size={14} /> Ver
                    </Link>
                    <Link to={`/post/editar?id=${post.id}`} className="perfil-btn-secondary">
                      <Edit2 size={14} /> Editar
                    </Link>
                  </div>
                </article>
              ))
            )}
          </div>
        )}

        {activeTab === 'comentarios' && (
          <div className="perfil-list">
            {comentarios.length === 0 ? (
              <div className="perfil-empty">Você ainda não fez nenhum comentário.</div>
            ) : (
              comentarios.map((item) => (
                <article key={item.id} className="perfil-item-card">
                  <div className="perfil-item-content">
                    <p className="perfil-comment-text">{item.comentario}</p>
                    <div className="perfil-item-meta">
                      <span>{formatDate(item.dataComentario)}</span>
                      <span className="perfil-upvotes">
                        <ThumbsUp size={13} /> {item.upCount ?? 0}
                      </span>
                      {item.postTitulo && (
                        <span className="perfil-post-ref">em: {item.postTitulo}</span>
                      )}
                    </div>
                  </div>
                  {item.postId && (
                    <div className="perfil-item-actions">
                      <Link to={`/post?id=${item.postId}`} className="perfil-btn-secondary">
                        <ExternalLink size={14} /> Ver post
                      </Link>
                    </div>
                  )}
                </article>
              ))
            )}
          </div>
        )}
      </section>
    </div>
  );
};
