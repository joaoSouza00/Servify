import { createBrowserRouter } from 'react-router'
import { AuthLayout } from './components/AuthLayout'
import { GuestOnly } from './features/auth/components/GuestOnly'
import { LoginPage } from './features/auth/pages/LoginPage'
import { SignupPage } from './features/auth/pages/SignupPage'
import { HomePage } from './pages/HomePage'
import { NotFoundPage } from './pages/NotFoundPage'

export const router = createBrowserRouter([
  { path: '/', element: <HomePage /> },
  {
    element: <GuestOnly />,
    children: [
      {
        element: <AuthLayout />,
        children: [
          { path: '/entrar', element: <LoginPage /> },
          { path: '/cadastro', element: <SignupPage /> },
        ],
      },
    ],
  },
  { path: '*', element: <NotFoundPage /> },
])
