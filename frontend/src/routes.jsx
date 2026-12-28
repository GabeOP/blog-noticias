import { BrowserRouter, Route, Routes, useLocation } from 'react-router-dom';
import { Home } from './pages/Home/Home.jsx';
import { Header } from './components/Header/Header.jsx';
import { PaginaCadastro } from './pages/Cadastro/Cadastro.jsx';
import PaginaLogin from './pages/Login/Login.jsx';
import { DetalhesPost } from './pages/DetalhesPost/DetalhesPost.jsx';
import { CriarPost } from './pages/CriarPost/CriarPost.jsx';
import { EditarPost } from './pages/EditarPost/EditarPost.jsx';
import { GerenciarUsuarios } from './pages/GerenciarUsuarios/GerenciarUsuarios.jsx';
import { Salvos } from './pages/Salvos/Salvos.jsx';
import { Perfil } from './pages/Perfil/Perfil.jsx';
import { AuthProvider } from './context/AuthContext.jsx';
import { ThemeProvider } from './context/ThemeContext.jsx';
import { ThemeToggle } from './components/ThemeToggle/ThemeToggle.jsx';
import { ProtectedRoute } from './components/ProtectedRoute/ProtectedRoute.jsx';

function AppLayout() {
  const location = useLocation();
  const hideHeaderRoutes = ['/login', '/cadastro'];
  const showHeader = !hideHeaderRoutes.includes(location.pathname);

  return (
    <>
      {showHeader ? <Header /> : <ThemeToggle variant="floating" />}
      <Routes>
        <Route path="/" element={<Home />} />
        <Route path="/page/:pageNumber" element={<Home />} />
        <Route path="/login" element={<PaginaLogin />} />
        <Route path="/cadastro" element={<PaginaCadastro />} />
        <Route path="/post" element={<DetalhesPost />} />
        <Route
          path="/salvos"
          element={
            <ProtectedRoute>
              <Salvos />
            </ProtectedRoute>
          }
        />
        <Route
          path="/post/editar"
          element={
            <ProtectedRoute>
              <EditarPost />
            </ProtectedRoute>
          }
        />
        <Route
          path="/adm/criar-post"
          element={
            <ProtectedRoute requiredPermission="POST_CREATE">
              <CriarPost />
            </ProtectedRoute>
          }
        />
        <Route
          path="/adm/usuarios"
          element={
            <ProtectedRoute requiredPermission="USER_READ">
              <GerenciarUsuarios />
            </ProtectedRoute>
          }
        />
        <Route
          path="/perfil"
          element={
            <ProtectedRoute>
              <Perfil />
            </ProtectedRoute>
          }
        />
      </Routes>
    </>
  );
}

function AppRoutes() {
  return (
    <ThemeProvider>
      <AuthProvider>
        <BrowserRouter>
          <AppLayout />
        </BrowserRouter>
      </AuthProvider>
    </ThemeProvider>
  );
}

export default AppRoutes;
