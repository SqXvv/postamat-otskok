import React, { useState } from 'react';
import ConfirmationModal from '../Cells/ConfirmationModal';

const OrderCard = ({ order, onDeleteOrder }) => {
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [isDeleting, setIsDeleting] = useState(false);

  const handleDeleteClick = () => {
    setIsModalOpen(true);
  };

  const handleConfirm = async () => {
    setIsModalOpen(false);
    setIsDeleting(true);
    try {
      await onDeleteOrder(order.id);
    } catch (error) {
      alert(error.message);
    } finally {
      setIsDeleting(false);
    }
  };

  const handleCancel = () => {
    setIsModalOpen(false);
  };

  return (
    <>
      <div className="order-card">
        <div className="order-header">
          <h3>Заказ #{order.id}</h3>
        </div>

        <div className="order-details">
          <div className="order-info">
            <span className="info-label">Телефон клиента:</span>
            <span className="info-value">{order.customer_phone}</span>
          </div>

          <div className="order-info">
            <span className="info-label">Цена:</span>
            <span className="info-value">{order.item.price} руб.</span>
          </div>
        </div>

        <button
          className="delete-button"
          onClick={handleDeleteClick}
          disabled={isDeleting}
        >
          {isDeleting ? 'Удаляется...' : 'Удалить'}
        </button>
      </div>

      <ConfirmationModal
        isOpen={isModalOpen}
        onConfirm={handleConfirm}
        onCancel={handleCancel}
        cellNumber={order.id}
        title="Удалить заказ?"
        message={`Вы уверены, что хотите удалить заказ #${order.id}?`}
        confirmText="Удалить"
      />
    </>
  );
};

export default OrderCard;
