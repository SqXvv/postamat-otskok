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

@router.get('/products', response_model=List[schemas.Product])
def read_products(skip: int=0, limit: int=100, db: Session=Depends(get_db)):
    products = crud.get_products(db, skip=skip, limit=limit)
    return products

@router.post('/products', response_model=schemas.Product)
def create_product(product: schemas.ProductCreate, db: Session=Depends(get_db)):
    return crud.create_product(db=db, product=product)