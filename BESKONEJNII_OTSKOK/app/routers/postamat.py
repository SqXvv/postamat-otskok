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

@router.get('/cells', response_model=List[schemas.PostamatCell])
def get_cells(skip: int=0, limit: int=100, db: Session=Depends(get_db)):
    cells = crud.get_cells(db, skip=skip, limit=limit)
    return cells

@router.post('/cells/{cell_number}/open')
def open_cell(cell_number: int, db: Session=Depends(get_db)):
    cell, error = crud.open_cell(db, cell_number)
    if error:
        raise HTTPException(status_code=400, detail=error)
    return {'status': 'success', 'message': f'Cell {cell_number} opened'}