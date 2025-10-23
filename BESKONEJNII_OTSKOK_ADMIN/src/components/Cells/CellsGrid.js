import React from 'react';
import CellCard from './CellCard';

const CellsGrid = ({ cells, onOpenCell }) => {
  return (
    <div className="cells-grid">
      {cells.map(cell => (
        <CellCard 
          key={cell.id} 
          cell={cell} 
          onOpenCell={onOpenCell} 
        />
      ))}
    </div>
  );
};

export default CellsGrid;