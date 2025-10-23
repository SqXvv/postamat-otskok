import React from 'react';

const Header = () => {
  return (
    <header className="header">
      <div className="header-content">
        <h1>Админ-панель постамата</h1>
        <div className="header-actions">
          <span>Администратор</span>
          <button className="logout-btn">Выйти</button>
        </div>
      </div>
    </header>
  );
};

export default Header;