from pydantic import BaseModel
from typing import List, Optional
from datetime import datetime

class ProductBase(BaseModel):
    name: str
    description: Optional[str] = None
    price: float
    image_url: Optional[str] = None

class ProductCreate(ProductBase):
    pass

class Product(ProductBase):
    id: int
    is_active: bool

    class Config:
        orm_mode = True

class OrderItemBase(BaseModel):
    product_id: int
    price: float
from typing import Optional

class OrderItem(OrderItemBase):
    id: Optional[int] = None

    class Config:
        orm_mode = True

class OrderBase(BaseModel):
    customer_phone: str

class OrderCreate(OrderBase):
    item: OrderItemBase

class Order(OrderBase):
    id: int
    total_amount: float
    status: str
    created_at: datetime
    item: OrderItem

    class Config:
        orm_mode = True

class PostamatCode(BaseModel):
    id: int
    order_id: int
    code: str
    is_used: bool

    class Config:
        orm_mode = True

class PostamatCellBase(BaseModel):
    cell_number: int
    is_occupied: bool = False

class PostamatCell(PostamatCellBase):
    id: int
    is_open: bool
    order_id: Optional[int]
    last_opened: Optional[datetime]

    class Config:
        orm_mode = True

class CellOpenRequest(BaseModel):
    cell_number: int

class CellOpenLog(BaseModel):
    id: int
    cell_id: int
    opened_by: str
    opened_at: datetime
    success: bool

    class Config:
        orm_mode = True