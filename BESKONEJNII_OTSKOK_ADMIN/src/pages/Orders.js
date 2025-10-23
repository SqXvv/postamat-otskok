import React, { useState, useEffect } from 'react';
import OrdersGrid from '../components/Orders/OrdersGrid';
import LoadingSpinner from '../components/Common/LoadingSpinner';
import { ordersAPI } from '../services/api';

const Orders = () => {
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [newOrderPhone, setNewOrderPhone] = useState('');
  const [newOrderPrice, setNewOrderPrice] = useState('');
  const [adding, setAdding] = useState(false);

  useEffect(() => {
    fetchOrders();
  }, []);

  const fetchOrders = async () => {
    try {
      setLoading(true);
      const response = await ordersAPI.getAll();
      setOrders(response.data);
    } catch (err) {
      setError('Ошибка загрузки заказов');
      console.error('Error fetching orders:', err);
    } finally {
      setLoading(false);
    }
  };

  const handleDeleteOrder = async (id) => {
    try {
      await ordersAPI.delete(id);
      setOrders(orders.filter(order => order.id !== id));
    } catch (err) {
      alert('Ошибка при удалении заказа');
      console.error('Error deleting order:', err);
    }
  };

  const handleAddOrder = async () => {
    if (!newOrderPhone || !newOrderPrice) {
      alert('Пожалуйста, заполните все поля');
      return;
    }
    const priceNumber = Number(newOrderPrice);
    if (isNaN(priceNumber) || priceNumber < 0) {
      alert('Цена должна быть положительным числом');
      return;
    }
    setAdding(true);
    try {
      const newOrder = {
        customer_phone: newOrderPhone,
        item: {
          price: priceNumber,
        },
      };
      const response = await ordersAPI.create(newOrder);
      setOrders([...orders, response.data]);
      setNewOrderPhone('');
      setNewOrderPrice('');
    } catch (err) {
      alert('Ошибка при добавлении заказа');
      console.error('Error adding order:', err);
    } finally {
      setAdding(false);
    }
  };

  if (loading) return <LoadingSpinner />;
  if (error) return <div className="error-message">{error}</div>;

  return (
    <div className="page-container">
      <h1>Управление заказами</h1>

      <div className="add-order-form">
        <input
          type="text"
          placeholder="Телефон клиента"
          value={newOrderPhone}
          onChange={(e) => setNewOrderPhone(e.target.value)}
        />
        <input
          type="number"
          placeholder="Цена"
          value={newOrderPrice}
          onChange={(e) => setNewOrderPrice(e.target.value)}
        />
        <button onClick={handleAddOrder} disabled={adding}>
          {adding ? 'Добавляется...' : 'Добавить новый заказ'}
        </button>
      </div>

      <OrdersGrid orders={orders} onDeleteOrder={handleDeleteOrder} />
    </div>
  );
};

export default Orders;
