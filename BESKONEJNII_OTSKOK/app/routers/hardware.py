from fastapi import APIRouter, Depends, HTTPException, BackgroundTasks
from sqlalchemy.orm import Session
from app import crud, models
from app.database import SessionLocal
import logging
import time
import threading
from typing import Dict, List
router = APIRouter()
logger = logging.getLogger(__name__)
android_devices = {}
command_queue = {}
heartbeat_timeout = 30
safe_mode = False

def get_db():
    db = SessionLocal()
    try:
        yield db
    finally:
        db.close()

def check_devices_status():
    global safe_mode, android_devices
    current_time = time.time()
    active_devices = 0
    for device_id, last_heartbeat in android_devices.items():
        if current_time - last_heartbeat < heartbeat_timeout:
            active_devices += 1
    new_safe_mode = active_devices == 0
    if new_safe_mode != safe_mode:
        safe_mode = new_safe_mode
        status = 'АКТИВИРОВАН' if safe_mode else 'ДЕАКТИВИРОВАН'
        logger.warning(f'ЗАЩИТНЫЙ РЕЖИМ {status}: {active_devices} активных устройств')
    android_devices = {k: v for k, v in android_devices.items() if current_time - v < heartbeat_timeout * 2}

def start_device_monitoring():

    def monitor():
        while True:
            check_devices_status()
            time.sleep(10)
    thread = threading.Thread(target=monitor, daemon=True)
    thread.start()
start_device_monitoring()

@router.post('/hardware/heartbeat')
async def receive_heartbeat(device_id: str='android_device_1'):
    """
    Получение heartbeat от Android-устройства и отправка команд из очереди
    """
    global android_devices, command_queue
    android_devices[device_id] = time.time()
    logger.debug(f'Heartbeat received from device: {device_id}')
    commands = command_queue.get(device_id, [])
    command_queue[device_id] = []
    return {'status': 'ok', 'timestamp': int(time.time()), 'safe_mode': safe_mode, 'commands': commands}

@router.get('/hardware/status')
async def get_system_status():
    """
    Получение статуса системы
    """
    current_time = time.time()
    active_devices = [device_id for device_id, timestamp in android_devices.items() if current_time - timestamp < heartbeat_timeout]
    return {'safe_mode': safe_mode, 'active_devices': active_devices, 'total_devices': len(android_devices), 'heartbeat_timeout': heartbeat_timeout}

@router.post('/hardware/cells/{cell_number}/open')
async def open_cell_hardware(cell_number: int, db: Session=Depends(get_db)):
    """
    Добавление команды открытия ячейки в очередь для Android-устройства
    """
    if safe_mode:
        raise HTTPException(status_code=503, detail='Система в защитном режиме. Доступ заблокирован.')
    cell = crud.get_cell_by_number(db, cell_number)
    if not cell:
        raise HTTPException(status_code=404, detail='Ячейка не найдена')
    device_id = 'android_device_1'
    if device_id not in command_queue:
        command_queue[device_id] = []
    command = {'type': 'open_cell', 'cell_number': cell_number, 'timestamp': int(time.time())}
    command_queue[device_id].append(command)
    logger.info(f'Команда открытия ячейки {cell_number} добавлена в очередь для устройства {device_id}')
    return {'status': 'queued', 'message': f'Команда открытия ячейки {cell_number} добавлена в очередь', 'device_id': device_id}

@router.post('/hardware/cells/{cell_number}/opened')
async def cell_opened_confirmation(cell_number: int, success: bool, timestamp: int=None, db: Session=Depends(get_db)):
    """
    Подтверждение открытия ячейки от Android-приложения
    """
    cell = crud.get_cell_by_number(db, cell_number)
    if not cell:
        raise HTTPException(status_code=404, detail='Ячейка не найдена')
    cell, error = crud.update_cell_status(db, cell_number, is_open=success, is_occupied=False)
    if error:
        logger.error(f'Ошибка при обновлении статуса ячейки: {error}')
    log_entry = models.CellOpenLog(cell_id=cell.id, opened_by='android_device', success=success)
    db.add(log_entry)
    db.commit()
    logger.info(f'Ячейка {cell_number} {('успешно открыта' if success else 'ошибка открытия')} через Android')
    return {'status': 'confirmed', 'message': f'Открытие ячейки {cell_number} подтверждено', 'success': success}