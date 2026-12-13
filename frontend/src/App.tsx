import { BrowserRouter, Route, Routes } from 'react-router-dom'
import { AuthProvider } from './contexts/AuthContext'
import { ToastProvider } from './contexts/ToastContext'
import SiteLayout from './layouts/SiteLayout'
import ProtectedRoute from './components/ProtectedRoute'
import HomePage from './pages/HomePage'
import EventsPage from './pages/EventsPage'
import EventDetailPage from './pages/EventDetailPage'
import LoginPage from './pages/LoginPage'
import RegisterPage from './pages/RegisterPage'
import BookingsPage from './pages/BookingsPage'
import AdminPage from './pages/AdminPage'
import NotFoundPage from './pages/NotFoundPage'
export default function App() {
  return <BrowserRouter><AuthProvider><ToastProvider><Routes>
    <Route path="/login" element={<LoginPage />} /><Route path="/register" element={<RegisterPage />} />
    <Route element={<SiteLayout />}><Route index element={<HomePage />} /><Route path="events" element={<EventsPage />} /><Route path="events/:id" element={<EventDetailPage />} /><Route path="*" element={<NotFoundPage />} />
      <Route element={<ProtectedRoute />}><Route path="bookings" element={<BookingsPage />} /></Route>
      <Route element={<ProtectedRoute admin />}><Route path="admin" element={<AdminPage />} /></Route>
    </Route>
  </Routes></ToastProvider></AuthProvider></BrowserRouter>
}
