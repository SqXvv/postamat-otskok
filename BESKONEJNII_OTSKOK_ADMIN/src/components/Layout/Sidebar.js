import React from 'react';

const Sidebar = ({ activeTab, setActiveTab }) => {
  const menuItems = [
    { id: 'cells', label: 'Ячейки', icon: '📦' },
    { id: 'products', label: 'Товары', icon: '🛒' },
    { id: 'orders', label: 'Заказы', icon: '📋' },
  ];

  return (
    <div className="sidebar">
      {menuItems.map(item => (
        <button
          key={item.id}
          className={`sidebar-item ${activeTab === item.id ? 'active' : ''}`}
          onClick={() => setActiveTab(item.id)}
        >
          {/* <span className="sidebar-icon">{item.icon}</span> */}
          <span className="sidebar-label">{item.label}</span>
        </button>
      ))}
    </div>
  );
};

export default Sidebar;