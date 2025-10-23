import React from 'react';
import OrderCard from './OrderCard';

const OrdersGrid = ({ orders, onDeleteOrder }) => {
  return (
    <div className="orders-grid">
      {orders.map(order => (
        <OrderCard
          key={order.id}
          order={order}
          onDeleteOrder={onDeleteOrder}
        />
      ))}
    </div>
  );
};

export default OrdersGrid;
