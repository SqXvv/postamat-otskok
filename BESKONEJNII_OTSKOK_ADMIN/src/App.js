import React, { useState } from 'react';
import Sidebar from './components/Layout/Sidebar';
import Header from './components/Layout/Header';
import Dashboard from './pages/Dashboard';
import Cells from './pages/Cells';
import Products from './pages/Products';
import Orders from './pages/Orders';
import './styles/main.css';

function App() {
  const [activeTab, setActiveTab] = useState('cells');
  
  const renderContent = () => {
    switch(activeTab) {
      case 'dashboard': return <Dashboard />;
      case 'cells': return <Cells />;
      case 'products': return <Products />;
      case 'orders': return <Orders />;
      default: return <Cells />;
    }
  };

  return (
    <div className="app">
      <Header />
      <div className="app-body">
        <Sidebar activeTab={activeTab} setActiveTab={setActiveTab} />
        <main className="main-content">
          {renderContent()}
        </main>
      </div>
    </div>
  );
}

export default App;