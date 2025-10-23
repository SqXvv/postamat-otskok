from sqlalchemy import Boolean, Column, ForeignKey, Integer, String, Float, DateTime
from sqlalchemy.orm import relationship
from datetime import datetime
from app.database import Base

class Product(Base):
    __tablename__ = 'products'
    id = Column(Integer, primary_key=True, index=True)
    name = Column(String, index=True)
    description = Column(String, index=True)
    price = Column(Float)
    image_url = Column(String)
    is_active = Column(Boolean, default=True)

class Order(Base):
    __tablename__ = 'orders'
    id = Column(Integer, primary_key=True, index=True)
    customer_phone = Column(String, index=True)
    total_amount = Column(Float)
    status = Column(String, default='created')
    created_at = Column(DateTime, default=datetime.utcnow)
    item = relationship('OrderItem', back_populates='order', uselist=False)
    postamat_code = relationship('PostamatCode', back_populates='order', uselist=False)

class OrderItem(Base):
    __tablename__ = 'order_items'
    id = Column(Integer, primary_key=True, index=True)
    order_id = Column(Integer, ForeignKey('orders.id'))
    product_id = Column(Integer, ForeignKey('products.id'))
    price = Column(Float)
    order = relationship('Order', back_populates='item')

class PostamatCode(Base):
    __tablename__ = 'postamat_codes'
    id = Column(Integer, primary_key=True, index=True)
    order_id = Column(Integer, ForeignKey('orders.id'))
    code = Column(String, unique=True, index=True)
    is_used = Column(Boolean, default=False)
    order = relationship('Order', back_populates='postamat_code')

class PostamatCell(Base):
    __tablename__ = 'postamat_cells'
    id = Column(Integer, primary_key=True, index=True)
    cell_number = Column(Integer, unique=True, index=True)
    is_open = Column(Boolean, default=False)
    is_occupied = Column(Boolean, default=False)
    order_id = Column(Integer, ForeignKey('orders.id'), nullable=True)
    last_opened = Column(DateTime, nullable=True)

class CellOpenLog(Base):
    __tablename__ = 'cell_open_logs'
    id = Column(Integer, primary_key=True, index=True)
    cell_id = Column(Integer, ForeignKey('postamat_cells.id'))
    opened_by = Column(String)
    opened_at = Column(DateTime, default=datetime.utcnow)
    success = Column(Boolean, default=True)