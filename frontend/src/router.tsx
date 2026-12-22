import { createBrowserRouter } from 'react-router'
import { AuthLayout } from './components/AuthLayout'
import { AccountPage } from './features/account/pages/AccountPage'
import { ChangePasswordPage } from './features/account/pages/ChangePasswordPage'
import { DeleteAccountPage } from './features/account/pages/DeleteAccountPage'
import { EditAccountPage } from './features/account/pages/EditAccountPage'
import { MyReviewsPage } from './features/account/pages/MyReviewsPage'
import { GuestOnly } from './features/auth/components/GuestOnly'
import { RequireAuth } from './features/auth/components/RequireAuth'
import { ForgotPasswordPage } from './features/auth/pages/ForgotPasswordPage'
import { LoginPage } from './features/auth/pages/LoginPage'
import { ResetPasswordPage } from './features/auth/pages/ResetPasswordPage'
import { SignupPage } from './features/auth/pages/SignupPage'
import { ConversationPage } from './features/chat/pages/ConversationPage'
import { ConversationsPage } from './features/chat/pages/ConversationsPage'
import { NewConversationPage } from './features/chat/pages/NewConversationPage'
import { EditPostPage } from './features/post/pages/EditPostPage'
import { NewPostPage } from './features/post/pages/NewPostPage'
import { PostDetailPage } from './features/post/pages/PostDetailPage'
import { MyPublicProfilePage } from './features/provider/pages/MyPublicProfilePage'
import { ProviderProfilePage } from './features/provider/pages/ProviderProfilePage'
import { PublicProfilePage } from './features/provider/pages/PublicProfilePage'
import { ReviewPage } from './features/review/pages/ReviewPage'
import { SearchPage } from './features/search/pages/SearchPage'
import { HomePage } from './pages/HomePage'
import { NotFoundPage } from './pages/NotFoundPage'

export const router = createBrowserRouter([
  { path: '/', element: <HomePage /> },
  { path: '/buscar', element: <SearchPage /> },
  { path: '/p/:slug', element: <PublicProfilePage /> },
  { path: '/publicacao/:id', element: <PostDetailPage /> },
  {
    element: <GuestOnly />,
    children: [
      {
        element: <AuthLayout />,
        children: [
          { path: '/entrar', element: <LoginPage /> },
          { path: '/cadastro', element: <SignupPage /> },
          { path: '/recuperar-senha', element: <ForgotPasswordPage /> },
        ],
      },
    ],
  },
  {
    element: <AuthLayout />,
    children: [{ path: '/redefinir-senha', element: <ResetPasswordPage /> }],
  },
  {
    element: <RequireAuth />,
    children: [
      {
        element: <AuthLayout />,
        children: [
          { path: '/conta', element: <AccountPage /> },
          { path: '/conta/dados', element: <EditAccountPage /> },
          { path: '/conta/senha', element: <ChangePasswordPage /> },
          { path: '/conta/excluir', element: <DeleteAccountPage /> },
          { path: '/conta/avaliacoes', element: <MyReviewsPage /> },
          { path: '/mensagens', element: <ConversationsPage /> },
          { path: '/mensagens/:id', element: <ConversationPage /> },
        ],
      },
    ],
  },
  {
    element: <RequireAuth role="CLIENT" />,
    children: [
      {
        element: <AuthLayout />,
        children: [
          { path: '/p/:slug/avaliar', element: <ReviewPage /> },
          { path: '/mensagens/com/:slug', element: <NewConversationPage /> },
        ],
      },
    ],
  },
  {
    element: <RequireAuth role="PROVIDER" />,
    children: [
      {
        element: <AuthLayout />,
        children: [
          { path: '/perfil-profissional', element: <ProviderProfilePage /> },
          { path: '/publicar', element: <NewPostPage /> },
          { path: '/meu-perfil', element: <MyPublicProfilePage /> },
          { path: '/publicacao/:id/editar', element: <EditPostPage /> },
        ],
      },
    ],
  },
  { path: '*', element: <NotFoundPage /> },
])
