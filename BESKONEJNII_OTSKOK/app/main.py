from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
from app.routers import items, orders, postamat, hardware
from app.database import engine
from app import models
models.Base.metadata.create_all(bind=engine)
app = FastAPI(title='Постамат система')
app.add_middleware(CORSMiddleware, allow_credentials=True, allow_methods=['*'], allow_headers=['*'])
app.include_router(items.router, prefix='/api', tags=['items'])
app.include_router(orders.router, prefix='/api', tags=['orders'])
app.include_router(postamat.router, prefix='/api', tags=['postamat'])
app.include_router(hardware.router, prefix='/api', tags=['hardware'])

@app.get('/')
def read_root():
    return {'message': 'Postamat System API'}

@app.get('/info')
def get_system_info():
    return {'system': 'Постамат система', 'version': '1.0', 'cors_enabled': True}