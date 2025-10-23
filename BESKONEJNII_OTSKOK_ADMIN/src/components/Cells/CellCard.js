import React, { useState } from 'react';
import ConfirmationModal from './ConfirmationModal';

const CellCard = ({ cell, onOpenCell }) => {
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [isOpening, setIsOpening] = useState(false);

  const handleOpenClick = () => {
    setIsModalOpen(true);
  };

  const handleConfirm = async () => {
    setIsModalOpen(false);
    setIsOpening(true);
    try {
      await onOpenCell(cell.cell_number);
    } catch (error) {
      alert(error.message);
    } finally {
      setIsOpening(false);
    }
  };

  const handleCancel = () => {
    setIsModalOpen(false);
  };

  return (
    <>
      <div className={`cell-card ${cell.is_open ? 'open' : ''} ${cell.is_occupied ? 'occupied' : 'free'}`}>
        <div className="cell-header">
          <h3>Ячейка #{cell.cell_number}</h3>
          <span className={`status-badge ${cell.is_occupied ? 'occupied' : 'free'}`}>
            {cell.is_occupied ? 'Занята' : 'Свободна'}
          </span>
        </div>
        
        <div className="cell-details">
          <div className="cell-info">
            <span className="info-label">Заказ:</span>
            <span className="info-value">{cell.order_id ? ` #${cell.order_id}` : 'Нет данных'}</span>
          </div>
          
          <div className="cell-info">
            <span className="info-label">Цена:</span>
            <span className="info-value">{cell.order?.total_amount ? `${cell.order.total_amount} руб.` : 'Нет данных'}</span>
          </div>
          
          <div className="cell-info">
            <span className="info-label">Последнее открытие:</span>
            <span className="info-value">{new Date(cell.last_opened).toLocaleTimeString()}</span>
          </div>

        </div>
        
        <button 
          className="open-button"
          onClick={handleOpenClick}
          disabled={isOpening}
        >
          {isOpening ? 'Открывается...' : 'Открыть'}
        </button>
      </div>

      <ConfirmationModal
        isOpen={isModalOpen}
        onConfirm={handleConfirm}
        onCancel={handleCancel}
        cellNumber={cell.cell_number}
      />
    </>
  );
};

export default CellCard;