from app.database import SessionLocal, engine
from app import models

def init_db():
    models.Base.metadata.create_all(bind=engine)
    db = SessionLocal()
    try:
        existing_products = db.query(models.Product).count()
        if existing_products == 0:
            products = [models.Product(name='Телефон', description='Смартфон', price=29999.99, image_url='/images/phone.jpg'), models.Product(name='Ноутбук', description='Игровой ноутбук', price=79999.99, image_url='/images/laptop.jpg'), models.Product(name='Наушники', description='Беспроводные наушники', price=4999.99, image_url='/images/headphones.jpg')]
            for product in products:
                db.add(product)
        existing_cells = db.query(models.PostamatCell).count()
        if existing_cells == 0:
            for i in range(1, 13):
                cell = models.PostamatCell(cell_number=i)
                db.add(cell)
        existing_orders = db.query(models.Order).count()
        if existing_orders == 0:
            phone = db.query(models.Product).filter(models.Product.name == 'Телефон').first()
            laptop = db.query(models.Product).filter(models.Product.name == 'Ноутбук').first()
            headphones = db.query(models.Product).filter(models.Product.name == 'Наушники').first()
            if phone and laptop and headphones:
                order1 = models.Order(customer_phone='string', total_amount=0, status='string')
                db.add(order1)
                db.commit()
                db.refresh(order1)
                item1 = models.OrderItem(order_id=order1.id, product_id=phone.id, price=0)
                db.add(item1)
                order2 = models.Order(customer_phone='1234567890', total_amount=laptop.price, status='created')
                db.add(order2)
                db.commit()
                db.refresh(order2)
                item2 = models.OrderItem(order_id=order2.id, product_id=laptop.id, price=laptop.price)
                db.add(item2)
                order3 = models.Order(customer_phone='0987654321', total_amount=headphones.price, status='paid')
                db.add(order3)
                db.commit()
                db.refresh(order3)
                item3 = models.OrderItem(order_id=order3.id, product_id=headphones.id, price=headphones.price)
                db.add(item3)
        db.commit()
        print('Database initialized successfully!')
    except Exception as e:
        db.rollback()
        print(f'Error initializing database: {e}')
    finally:
        db.close()
if __name__ == '__main__':
    init_db()