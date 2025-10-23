import React, { useState, useEffect } from 'react';
import ProductsGrid from '../components/Products/ProductsGrid';
import LoadingSpinner from '../components/Common/LoadingSpinner';
import { productsAPI } from '../services/api';

const Products = () => {
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [newProductName, setNewProductName] = useState('');
  const [newProductDescription, setNewProductDescription] = useState('');
  const [newProductPrice, setNewProductPrice] = useState('');
  const [newProductImageUrl, setNewProductImageUrl] = useState('');
  const [adding, setAdding] = useState(false);

  useEffect(() => {
    fetchProducts();
  }, []);

  const fetchProducts = async () => {
    try {
      setLoading(true);
      const response = await productsAPI.getAll();
      setProducts(response.data);
    } catch (err) {
      setError('Ошибка загрузки товаров');
      console.error('Error fetching products:', err);
    } finally {
      setLoading(false);
    }
  };

  const handleDeleteProduct = async (id) => {
    try {
      await productsAPI.delete(id);
      setProducts(products.filter(product => product.id !== id));
    } catch (err) {
      alert('Ошибка при удалении товара');
      console.error('Error deleting product:', err);
    }
  };

  const handleAddProduct = async () => {
    if (!newProductName || !newProductPrice) {
      alert('Пожалуйста, заполните название и цену товара');
      return;
    }
    const priceNumber = Number(newProductPrice);
    if (isNaN(priceNumber) || priceNumber < 0) {
      alert('Цена должна быть положительным числом');
      return;
    }
    setAdding(true);
    try {
      const newProduct = {
        name: newProductName,
        description: newProductDescription,
        price: priceNumber,
        image_url: newProductImageUrl,
        is_active: true,
      };
      const response = await productsAPI.create(newProduct);
      setProducts([...products, response.data]);
      setNewProductName('');
      setNewProductDescription('');
      setNewProductPrice('');
      setNewProductImageUrl('');
    } catch (err) {
      alert('Ошибка при добавлении товара');
      console.error('Error adding product:', err);
    } finally {
      setAdding(false);
    }
  };

  if (loading) return <LoadingSpinner />;
  if (error) return <div className="error-message">{error}</div>;

  return (
    <div className="page-container">
      <h1>Управление товарами</h1>

      <div className="add-product-form">
        <input
          type="text"
          placeholder="Название товара"
          value={newProductName}
          onChange={(e) => setNewProductName(e.target.value)}
        />
        <input
          type="text"
          placeholder="Описание товара"
          value={newProductDescription}
          onChange={(e) => setNewProductDescription(e.target.value)}
        />
        <input
          type="number"
          placeholder="Цена"
          value={newProductPrice}
          onChange={(e) => setNewProductPrice(e.target.value)}
        />

        <button onClick={handleAddProduct} disabled={adding}>
          {adding ? 'Добавляется...' : 'Добавить новый товар'}
        </button>
      </div>

      <ProductsGrid products={products} onDeleteProduct={handleDeleteProduct} />
    </div>
  );
};

export default Products;
