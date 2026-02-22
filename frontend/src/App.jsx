import { BrowserRouter, Routes, Route } from 'react-router-dom';
import Navbar from './components/Navbar';
import Dashboard from './pages/Dashboard';
import Trends from './pages/Trends';
import AppDetail from './pages/AppDetail';
import './styles/App.css';

export default function App() {
  return (
    <BrowserRouter>
      <div className="app-layout">
        <Navbar />
        <main className="main-content">
          <Routes>
            <Route path="/" element={<Dashboard />} />
            <Route path="/trends" element={<Trends />} />
            <Route path="/app/:id" element={<AppDetail />} />
          </Routes>
        </main>
      </div>
    </BrowserRouter>
  );
}
