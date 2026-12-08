import { createBrowserRouter } from 'react-router'
import { AuthLayout } from './components/AuthLayout'
import { SignupPage } from './features/auth/pages/SignupPage'
import { HomePage } from './pages/HomePage'

export const router = createBrowserRouter([
  { path: '/', element: <HomePage /> },
  {
    element: <AuthLayout />,
    children: [{ path: '/cadastro', element: <SignupPage /> }],
  },
])
