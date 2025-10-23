from fastapi import APIRouter, Depends, HTTPException
from sqlalchemy.orm import Session
from typing import List
from app import crud, schemas
from app.database import SessionLocal
router = APIRouter()

def get_db():
    db = SessionLocal()
    try:
        yield db
    finally:
        db.close()

@router.get('/orders', response_model=List[schemas.Order])
def read_orders(skip: int=0, limit: int=100, db: Session=Depends(get_db)):
    orders = crud.get_orders(db, skip=skip, limit=limit)
    return orders

@router.get('/orders/{order_id}', response_model=schemas.Order)
def read_order(order_id: int, db: Session=Depends(get_db)):
    order = crud.get_order(db, order_id=order_id)
    if order is None:
        raise HTTPException(status_code=404, detail='Order not found')
    return order

@router.post('/orders', response_model=schemas.Order)
def create_order(order: schemas.OrderCreate, db: Session=Depends(get_db)):
    return crud.create_order(db=db, order=order)

@router.delete('/orders/{order_id}')
def delete_order(order_id: int, db: Session=Depends(get_db)):
    order = crud.get_order(db, order_id=order_id)
    if order is None:
        raise HTTPException(status_code=404, detail='Order not found')
    crud.delete_order(db, order_id=order_id)
    return {'status': 'success', 'message': f'Order {order_id} deleted'}