import React, { useEffect, useRef, useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import {
  Plus,
  ChevronDown,
  ChevronUp,
  Menu,
  X,
  User,
  Bookmark,
  Shield,
  LogOut,
} from 'lucide-react';
import { useAuth } from '../../context/AuthContext';
import { ThemeToggle } from '../ThemeToggle/ThemeToggle';
import './Header.css';

export const Header = () => {
  const { user, hasPermission, logout, isAuthenticated, loading } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [userMenuOpen, setUserMenuOpen] = useState(false);
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);
  const headerRef = useRef(null);

  useEffect(() => {
    if (!loading && !isAuthenticated) {
      navigate('/login');
    }
  }, [loading, isAuthenticated, navigate]);

  // Fecha os menus ao trocar de rota
  useEffect(() => {
    setUserMenuOpen(false);
    setMobileMenuOpen(false);
  }, [location.pathname]);

  // Fecha ao clicar fora ou pressionar Escape
  useEffect(() => {
    const handleClickOutside = (e) => {
      if (headerRef.current && !headerRef.current.contains(e.target)) {
        setUserMenuOpen(false);
        setMobileMenuOpen(false);
      }
    };
    const handleKeyDown = (e) => {
      if (e.key === 'Escape') {
        setUserMenuOpen(false);
        setMobileMenuOpen(false);
      }
    };
    document.addEventListener('mousedown', handleClickOutside);
    document.addEventListener('keydown', handleKeyDown);
    return () => {
      document.removeEventListener('mousedown', handleClickOutside);
      document.removeEventListener('keydown', handleKeyDown);
    };
  }, []);

  if (loading || !isAuthenticated) {
    return null;
  }

  const canCreatePost = hasPermission('POST_CREATE');
  const canReadUsers = hasPermission('USER_READ');

  const handleLogout = (e) => {
    e.preventDefault();
    setUserMenuOpen(false);
    setMobileMenuOpen(false);
    logout();
  };

  return (
    <div className="site-header-wrapper" ref={headerRef}>
      <header className="site-header">
        <Link to="/" className="header-logo">
          Blog
        </Link>

        {/* Ações Desktop */}
        <nav className="header-desktop-nav" aria-label="Navegação principal">
          <ThemeToggle variant="header" />

          {canCreatePost && (
            <Link to="/adm/criar-post" className="header-btn-create">
              <Plus size={15} />
              <span>Criar post</span>
            </Link>
          )}

          <div className="header-user-menu-anchor">
            <button
              type="button"
              className={`header-user-trigger ${userMenuOpen ? 'open' : ''}`}
              onClick={() => setUserMenuOpen((prev) => !prev)}
              aria-expanded={userMenuOpen}
              aria-haspopup="menu"
              aria-label="Abrir menu do usuário"
            >
              <span className="header-user-name">{user?.nome}</span>
              {userMenuOpen ? <ChevronUp size={15} /> : <ChevronDown size={15} />}
            </button>

            {userMenuOpen && (
              <div className="header-dropdown" role="menu">
                <div className="header-dropdown-info">
                  <strong>{user?.nome}</strong>
                  {user?.email && <span>{user.email}</span>}
                </div>

                <div className="header-dropdown-items">
                  <Link to="/perfil" className="header-dropdown-item" role="menuitem">
                    <User size={16} />
                    <span>Perfil</span>
                  </Link>
                  <Link to="/salvos" className="header-dropdown-item" role="menuitem">
                    <Bookmark size={16} />
                    <span>Salvos</span>
                  </Link>
                  {canReadUsers && (
                    <Link to="/adm/usuarios" className="header-dropdown-item" role="menuitem">
                      <Shield size={16} />
                      <span>Gerenciar Usuários &amp; IAM</span>
                    </Link>
                  )}
                </div>

                <div className="header-dropdown-divider" />

                <button
                  type="button"
                  className="header-dropdown-item header-dropdown-logout"
                  onClick={handleLogout}
                  role="menuitem"
                >
                  <LogOut size={16} />
                  <span>Sair</span>
                </button>
              </div>
            )}
          </div>
        </nav>

        {/* Controles Mobile */}
        <div className="header-mobile-controls">
          <ThemeToggle variant="header" />
          <button
            type="button"
            className={`header-mobile-toggle ${mobileMenuOpen ? 'open' : ''}`}
            onClick={() => setMobileMenuOpen((prev) => !prev)}
            aria-expanded={mobileMenuOpen}
            aria-label={mobileMenuOpen ? 'Fechar menu' : 'Abrir menu'}
          >
            {mobileMenuOpen ? <X size={22} /> : <Menu size={22} />}
          </button>
        </div>
      </header>

      {/* Dropdown vertical Mobile */}
      {mobileMenuOpen && (
        <nav className="header-mobile-menu" aria-label="Menu mobile">
          <div className="header-mobile-user">
            <strong>{user?.nome}</strong>
            {user?.email && <span>{user.email}</span>}
          </div>

          {canCreatePost && (
            <div className="header-mobile-create-wrap">
              <Link to="/adm/criar-post" className="header-mobile-create-btn">
                <Plus size={16} />
                <span>Criar post</span>
              </Link>
            </div>
          )}

          <Link to="/perfil" className="header-mobile-item">
            <User size={18} />
            <span>Perfil</span>
          </Link>
          <Link to="/salvos" className="header-mobile-item">
            <Bookmark size={18} />
            <span>Salvos</span>
          </Link>
          {canReadUsers && (
            <Link to="/adm/usuarios" className="header-mobile-item">
              <Shield size={18} />
              <span>Gerenciar Usuários &amp; IAM</span>
            </Link>
          )}

          <button
            type="button"
            className="header-mobile-item header-mobile-logout"
            onClick={handleLogout}
          >
            <LogOut size={18} />
            <span>Sair</span>
          </button>
        </nav>
      )}
    </div>
  );
};
