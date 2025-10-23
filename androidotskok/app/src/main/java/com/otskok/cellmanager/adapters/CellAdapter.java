package com.otskok.cellmanager;

import android.app.AlertDialog;
import android.os.Build;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class CellAdapter extends RecyclerView.Adapter<CellAdapter.CellViewHolder> {

    private List<Cell> cells;
    private OnCellClickListener listener;

    public interface OnCellClickListener {
        void onOpenCell(int cellId);
    }

    public CellAdapter(List<Cell> cells, OnCellClickListener listener) {
        this.cells = cells;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CellViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cell, parent, false);
        return new CellViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CellViewHolder holder, int position) {
        Cell cell = cells.get(position);
        holder.cellHeader.setText("Ячейка #" + cell.getId());
        holder.statusBadge.setText(cell.isOccupied() ? "Занята" : "Свободна");
        holder.statusBadge.setBackgroundResource(cell.isOccupied() ? R.drawable.status_badge_occupied : R.drawable.status_badge_free);
        holder.orderId.setText(cell.getOrderId());
        holder.totalAmount.setText(cell.getTotalAmount());
        holder.lastOpened.setText(cell.getLastOpened());
        holder.openButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onOpenCell(cell.getId());
            }
        });
    }

    @Override
    public int getItemCount() {
        return cells.size();
    }

    static class CellViewHolder extends RecyclerView.ViewHolder {
        TextView cellHeader;
        TextView statusBadge;
        TextView orderId;
        TextView totalAmount;
        TextView lastOpened;
        Button openButton;

        public CellViewHolder(@NonNull View itemView) {
            super(itemView);
            cellHeader = itemView.findViewById(R.id.cellHeader);
            statusBadge = itemView.findViewById(R.id.statusBadge);
            orderId = itemView.findViewById(R.id.orderId);
            totalAmount = itemView.findViewById(R.id.totalAmount);
            lastOpened = itemView.findViewById(R.id.lastOpened);
            openButton = itemView.findViewById(R.id.openButton);
        }
    }
}
