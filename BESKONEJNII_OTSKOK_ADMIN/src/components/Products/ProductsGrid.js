import React from 'react';
import ProductCard from './ProductCard';

const ProductsGrid = ({ products, onDeleteProduct }) => {
  return (
    <div className="products-grid">
      {products.map(product => (
        <ProductCard
          key={product.id}
          product={product}
          onDeleteProduct={onDeleteProduct}
        />
      ))}
    </div>
  );
};

export default ProductsGrid;
