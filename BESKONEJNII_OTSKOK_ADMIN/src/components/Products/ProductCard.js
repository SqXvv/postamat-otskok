import React, { useState } from 'react';
import ConfirmationModal from '../Cells/ConfirmationModal';

const ProductCard = ({ product, onDeleteProduct }) => {
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [isDeleting, setIsDeleting] = useState(false);

  const handleDeleteClick = () => {
    setIsModalOpen(true);
  };

  const handleConfirm = async () => {
    setIsModalOpen(false);
    setIsDeleting(true);
    try {
      await onDeleteProduct(product.id);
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
      <div className={`product-card ${product.is_active ? 'active' : 'inactive'}`}>
        <div className="product-header">
          <h3>{product.name}</h3>
          <span className={`status-badge ${product.is_active ? 'active' : 'inactive'}`}>
            {product.is_active ? 'Активен' : 'Неактивен'}
          </span>
        </div>

        <div className="product-details">
          <div className="product-info">
            <span className="info-label">Описание:</span>
            <span className="info-value">{product.description}</span>
          </div>

          <div className="product-info">
            <span className="info-label">Цена:</span>
            <span className="info-value">{product.price} руб.</span>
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
        cellNumber={product.id}
        title="Удалить товар?"
        message={`Вы уверены, что хотите удалить товар "${product.name}"?`}
        confirmText="Удалить"
      />
    </>
  );
};

export default ProductCard;
