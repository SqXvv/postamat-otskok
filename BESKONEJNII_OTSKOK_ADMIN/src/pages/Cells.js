import React, { useState, useEffect } from 'react';
import CellsGrid from '../components/Cells/CellsGrid';
import LoadingSpinner from '../components/Common/LoadingSpinner';
import { cellsAPI } from '../services/api';

const Cells = () => {
  const [cells, setCells] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    fetchCells();
  }, []);

  const fetchCells = async () => {
    try {
      setLoading(true);
      const response = await cellsAPI.getAll();
      setCells(response.data);
    } catch (err) {
      setError('Ошибка загрузки данных о ячейках');
      console.error('Error fetching cells:', err);
    } finally {
      setLoading(false);
    }
  };

  const handleOpenCell = async (cellNumber) => {
    try {
      await cellsAPI.openCell(cellNumber);
      setCells(prev => prev.map(cell => 
        cell.cell_number === cellNumber 
          ? { ...cell, is_open: true, last_opened: new Date().toISOString() } 
          : cell
      ));
    } catch (err) {
      console.error('Error opening cell:', err);
      throw new Error('Не удалось открыть ячейку');
    }
  };

  if (loading) return <LoadingSpinner />;
  if (error) return <div className="error-message">{error}</div>;

  return (
    <div className="page-container">
      <h1>Управление ячейками</h1>
      <CellsGrid cells={cells} onOpenCell={handleOpenCell} />
    </div>
  );
};

export default Cells;