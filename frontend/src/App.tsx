import { Routes, Route } from 'react-router-dom'
import Navbar from './components/Navbar'
import Home from './pages/Home'
import CompanyDetail from './pages/CompanyDetail'
import Watchlist from './pages/Watchlist'
import PaperTrading from './pages/PaperTrading'
import NotFound from './pages/NotFound'

function App() {
  return (
    <div className="min-h-screen bg-[#0b0c10]">
      <Navbar />
      <Routes>
        <Route path="/" element={<Home />} />
        <Route path="/company/:ticker" element={<CompanyDetail />} />
        <Route path="/watchlist" element={<Watchlist />} />
        <Route path="/paper-trading" element={<PaperTrading />} />
        <Route path="*" element={<NotFound />} />
      </Routes>
    </div>
  )
}

export default App
