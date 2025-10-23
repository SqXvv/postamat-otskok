package com.otskok.cellmanager;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

public class CellManagerActivity extends BaseActivity {

    private RecyclerView recyclerView;
    private CellAdapter cellAdapter;
    private SerialCommunication serialComm;
    private List<Cell> cells;
    private KioskModeManager kioskModeManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cell_manager);

        serialComm = SerialCommunication.getInstance(this);



        Button backButton = findViewById(R.id.backButton);
        backButton.setOnClickListener(v -> finish());

        recyclerView = findViewById(R.id.recyclerViewCells);
        recyclerView.setLayoutManager(new GridLayoutManager(this, 3)); 

        cells = new ArrayList<>();
        for (int i = 1; i <= 12; i++) {
            cells.add(new Cell(i, false)); 
        }


        String locksStatus = serialComm.getLocksStatus();
        if (locksStatus != null && locksStatus.contains("Статус дверей:")) {
            String[] parts = locksStatus.split("Статус дверей: ")[1].split("Выходы:")[0].split(", ");
            for (String part : parts) {
                String[] door = part.split(": ");
                if (door.length == 2) {
                    int doorId = Integer.parseInt(door[0].replace("Дверь ", ""));
                    boolean isOpen = "открыта".equals(door[1]);
                    if (doorId >= 1 && doorId <= 12) {
                        cells.get(doorId - 1).setOpen(isOpen);
                    }
                }
            }
        }

        cellAdapter = new CellAdapter(cells, new CellAdapter.OnCellClickListener() {
            @Override
            public void onOpenCell(int cellId) {
                boolean success = serialComm.openCell(cellId);
                if (success) {
                    cells.get(cellId - 1).setOpen(true);
                    cellAdapter.notifyItemChanged(cellId - 1);
                    Toast.makeText(CellManagerActivity.this, "Ячейка " + cellId + " открыта", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(CellManagerActivity.this, "Ошибка открытия ячейки " + cellId, Toast.LENGTH_SHORT).show();
                }
            }
        });

        recyclerView.setAdapter(cellAdapter);
    }


}
