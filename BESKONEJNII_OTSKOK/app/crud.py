from datetime import datetime
from sqlalchemy.orm import Session
from app import models, schemas

def get_products(db: Session, skip: int=0, limit: int=100):
    return db.query(models.Product).filter(models.Product.is_active == True).offset(skip).limit(limit).all()

def create_product(db: Session, product: schemas.ProductCreate):
    db_product = models.Product(**product.dict())
    db.add(db_product)
    db.commit()
    db.refresh(db_product)
    return db_product

def get_orders(db: Session, skip: int=0, limit: int=100):
    return db.query(models.Order).offset(skip).limit(limit).all()

def create_order(db: Session, order: schemas.OrderCreate):
    total_amount = order.item.price
    db_order = models.Order(customer_phone=order.customer_phone, total_amount=total_amount, status='created')
    db.add(db_order)
    db.commit()
    db.refresh(db_order)
    db_item = models.OrderItem(order_id=db_order.id, product_id=order.item.product_id, price=order.item.price)
    db.add(db_item)
    db.commit()
    db.refresh(db_order)
    return db_order

def get_order(db: Session, order_id: int):
    return db.query(models.Order).filter(models.Order.id == order_id).first()

def delete_order(db: Session, order_id: int):
    order = db.query(models.Order).filter(models.Order.id == order_id).first()
    if order:
        db.query(models.OrderItem).filter(models.OrderItem.order_id == order_id).delete()
        db.query(models.PostamatCode).filter(models.PostamatCode.order_id == order_id).delete()
        db.delete(order)
        db.commit()
    return order

def get_cells(db: Session, skip: int=0, limit: int=100):
    return db.query(models.PostamatCell).offset(skip).limit(limit).all()

def open_cell(db: Session, cell_number: int, opened_by: str='admin'):
    cell = db.query(models.PostamatCell).filter(models.PostamatCell.cell_number == cell_number).first()
    if not cell:
        return (None, 'Cell not found')
    try:
        cell.is_open = True
        cell.last_opened = datetime.utcnow()
        log_entry = models.CellOpenLog(cell_id=cell.id, opened_by=opened_by, success=True)
        db.add(log_entry)
        db.commit()
        db.refresh(cell)
        print(f'COMMAND SENT: Open cell {cell_number}')
        return (cell, None)
    except Exception as e:
        db.rollback()
        return (None, str(e))

def get_cell_by_number(db: Session, cell_number: int):
    return db.query(models.PostamatCell).filter(models.PostamatCell.cell_number == cell_number).first()

def update_cell_status(db: Session, cell_number: int, is_open: bool, is_occupied: bool=None):
    cell = get_cell_by_number(db, cell_number)
    if not cell:
        return (None, 'Cell not found')
    try:
        cell.is_open = is_open
        if is_occupied is not None:
            cell.is_occupied = is_occupied
        cell.last_opened = datetime.utcnow()
        db.commit()
        db.refresh(cell)
        return (cell, None)
    except Exception as e:
        db.rollback()
        return (None, str(e))