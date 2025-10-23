import React from 'react';

const ConfirmationModal = ({ isOpen, onConfirm, onCancel, cellNumber, title = "Подтверждение открытия", message = `Вы уверены, что хотите открыть ячейку #${cellNumber}?`, confirmText = "Открыть" }) => {
  if (!isOpen) return null;

  return (
    <div className="modal-overlay">
      <div className="modal-content">
        <h2>{title}</h2>
        <p>{message}</p>
        <div className="modal-actions">
          <button className="btn-secondary" onClick={onCancel}>
            Отмена
          </button>
          <button className="btn-primary" onClick={onConfirm}>
            {confirmText}
          </button>
        </div>
      </div>
    </div>
  );
};

export default ConfirmationModal;