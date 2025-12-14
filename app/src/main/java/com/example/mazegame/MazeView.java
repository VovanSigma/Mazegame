package com.example.mazegame;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

public class MazeView extends View {

    private static final int CELLS = 20;          // 20x20
    private static final int GRID = CELLS * 2 + 1;   // 41x41

    // 0=прохід, 1=стіна
    private final int[][] maze = new int[GRID][GRID];

    // гравець
    private int playerR = 1, playerC = 1;

    // вихід
    private int exitR = 0, exitC = 1;

    // ключ
    private boolean hasKey = false;
    private boolean keyPlaced = false;
    private int keyR = 1, keyC = 1;

    // чи завершено
    private boolean won = false;

    private final Random rnd = new Random();

    // Paint-и
    private final Paint wallPaint = new Paint();
    private final Paint floorPaint = new Paint();
    private final Paint playerPaint = new Paint();
    private final Paint exitOpenPaint = new Paint();
    private final Paint exitClosedPaint = new Paint();
    private final Paint textPaint = new Paint();

    public MazeView(Context context) { super(context); init(); }
    public MazeView(Context context, @Nullable AttributeSet attrs) { super(context, attrs); init(); }
    public MazeView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) { super(context, attrs, defStyleAttr); init(); }

    private void init() {
        wallPaint.setColor(Color.BLACK);
        floorPaint.setColor(Color.LTGRAY);

        playerPaint.setColor(Color.BLUE);

        exitOpenPaint.setColor(Color.rgb(60, 200, 90));   // зелений
        exitClosedPaint.setColor(Color.rgb(220, 60, 60)); // червоний

        textPaint.setAntiAlias(true);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setColor(Color.BLACK);

        generateNewMaze();
    }

    private void toast(String msg) {
        Toast.makeText(getContext(), msg, Toast.LENGTH_SHORT).show();
    }

    // Генерація лабіринту
    public void resetAndGenerate() {
        generateNewMaze();
        invalidate();
    }

    private void generateNewMaze() {
        won = false;
        hasKey = false;
        keyPlaced = false;

        // усе стіни
        for (int r = 0; r < GRID; r++) {
            for (int c = 0; c < GRID; c++) maze[r][c] = 1;
        }

        // кімнати
        for (int r = 1; r < GRID; r += 2) {
            for (int c = 1; c < GRID; c += 2) maze[r][c] = 0;
        }

        boolean[][] visited = new boolean[CELLS][CELLS];
        carveFrom(0, 0, visited);

        // старт
        playerR = 1;
        playerC = 1;

        // вихід далеко від старту
        placeExitFarFromStart();

        // ключ не біля старту і не біля виходу
        placeKeyNotNearStartOrExit();
    }

    private void carveFrom(int cellR, int cellC, boolean[][] visited) {
        visited[cellR][cellC] = true;

        ArrayList<int[]> dirs = new ArrayList<>();
        dirs.add(new int[]{-1, 0});
        dirs.add(new int[]{1, 0});
        dirs.add(new int[]{0, -1});
        dirs.add(new int[]{0, 1});
        Collections.shuffle(dirs, rnd);

        for (int[] d : dirs) {
            int nr = cellR + d[0];
            int nc = cellC + d[1];
            if (nr < 0 || nr >= CELLS || nc < 0 || nc >= CELLS) continue;
            if (visited[nr][nc]) continue;

            int r1 = cellR * 2 + 1;
            int c1 = cellC * 2 + 1;
            int r2 = nr * 2 + 1;
            int c2 = nc * 2 + 1;

            int wallR = (r1 + r2) / 2;
            int wallC = (c1 + c2) / 2;
            maze[wallR][wallC] = 0;

            carveFrom(nr, nc, visited);
        }
    }

    private int randomOddIndex() {
        int k = rnd.nextInt(CELLS);
        return 1 + k * 2;
    }

    private void placeExitFarFromStart() {
        int startR = 1, startC = 1;
        int minDist = 28;

        for (int tries = 0; tries < 200; tries++) {
            int side = rnd.nextInt(4);
            int r, c;

            if (side == 0) { r = 0; c = randomOddIndex(); }
            else if (side == 1) { r = GRID - 1; c = randomOddIndex(); }
            else if (side == 2) { c = 0; r = randomOddIndex(); }
            else { c = GRID - 1; r = randomOddIndex(); }

            int dist = Math.abs(r - startR) + Math.abs(c - startC);
            if (dist < minDist) continue;

            exitR = r; exitC = c;
            maze[exitR][exitC] = 0;

            // з'єднати з лабіринтом
            if (exitR == 0) maze[exitR + 1][exitC] = 0;
            else if (exitR == GRID - 1) maze[exitR - 1][exitC] = 0;
            else if (exitC == 0) maze[exitR][exitC + 1] = 0;
            else maze[exitR][exitC - 1] = 0;

            return;
        }

        // fallback
        exitR = GRID - 1;
        exitC = GRID - 2;
        if (exitC % 2 == 0) exitC--;
        maze[exitR][exitC] = 0;
        maze[exitR - 1][exitC] = 0;
    }

    private void placeKeyNotNearStartOrExit() {
        int startR = 1, startC = 1;
        int minDistFromStart = 10;
        int minDistFromExit = 10;

        for (int tries = 0; tries < 500; tries++) {
            int r = randomOddIndex();
            int c = randomOddIndex();
            if (maze[r][c] == 1) continue;

            if (r == startR && c == startC) continue;
            if (r == exitR && c == exitC) continue;

            int dStart = Math.abs(r - startR) + Math.abs(c - startC);
            int dExit = Math.abs(r - exitR) + Math.abs(c - exitC);

            if (dStart < minDistFromStart) continue;
            if (dExit < minDistFromExit) continue;

            keyR = r; keyC = c;
            keyPlaced = true;
            return;
        }

        keyR = GRID - 2;
        keyC = 1;
        if (keyR % 2 == 0) keyR--;
        keyPlaced = true;
    }

    //  Рух
    public void move(int dx, int dy) {
        if (won) return;

        // якщо стоїмо на ключі беремо
        if (!hasKey && keyPlaced && playerR == keyR && playerC == keyC) {
            hasKey = true;
        }

        int nr = playerR + dy;
        int nc = playerC + dx;

        // якщо пробуємо вийти за межі
        if (nr < 0 || nr >= GRID || nc < 0 || nc >= GRID) {
            // це дозволено тільки якщо стоїмо на виході
            if (playerR == exitR && playerC == exitC) {
                if (!hasKey) {
                    toast("You need to find the key first!");
                    return;
                }
                won = true;
                toast("Level completed!");
                invalidate();
            }
            return;
        }

        // не можна в стіну
        if (maze[nr][nc] == 1) return;

        playerR = nr;
        playerC = nc;

        // якщо зайшли на ключ беремо
        if (!hasKey && keyPlaced && playerR == keyR && playerC == keyC) {
            hasKey = true;
        }

        // якщо зайшли на вихід перевіряємо ключ
        if (playerR == exitR && playerC == exitC) {
            if (!hasKey) {
                toast("You need to find the key first!");
            }
        }

        invalidate();
    }

    // Малювання
    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int size = Math.min(getWidth(), getHeight());
        float cellSize = (float) size / GRID;

        canvas.drawColor(Color.WHITE);

        // поле
        for (int r = 0; r < GRID; r++) {
            for (int c = 0; c < GRID; c++) {
                float l = c * cellSize;
                float t = r * cellSize;
                float rr = l + cellSize;
                float bb = t + cellSize;

                canvas.drawRect(l, t, rr, bb, maze[r][c] == 1 ? wallPaint : floorPaint);
            }
        }

        // вихід (закритий/відкритий)
        float el = exitC * cellSize;
        float et = exitR * cellSize;
        canvas.drawRect(el, et, el + cellSize, et + cellSize, hasKey ? exitOpenPaint : exitClosedPaint);

        textPaint.setTextSize(cellSize * 0.32f);
        canvas.drawText(hasKey ? "EXIT" : "LOCK", el + cellSize / 2f, et + cellSize * 0.68f, textPaint);

        // ключ
        if (keyPlaced && !hasKey) {
            float cx = (keyC + 0.5f) * cellSize;
            float cy = (keyR + 0.5f) * cellSize;

            float pulse = (float) (Math.sin(System.currentTimeMillis() / 200.0) * 0.08 + 0.45);

            Paint glow = new Paint();
            glow.setAntiAlias(true);
            glow.setColor(Color.argb(120, 255, 215, 0));
            canvas.drawCircle(cx, cy, cellSize * pulse * 1.8f, glow);
            glow.setColor(Color.argb(180, 255, 230, 100));
            canvas.drawCircle(cx, cy, cellSize * pulse * 1.2f, glow);

            Paint head = new Paint();
            head.setAntiAlias(true);
            head.setColor(Color.rgb(255, 215, 0));
            canvas.drawCircle(cx, cy, cellSize * 0.32f, head);

            Paint hole = new Paint();
            hole.setAntiAlias(true);
            hole.setColor(Color.rgb(120, 90, 0));
            canvas.drawCircle(cx, cy, cellSize * 0.10f, hole);

            Paint shaft = new Paint();
            shaft.setColor(Color.rgb(255, 215, 0));
            shaft.setStrokeWidth(cellSize * 0.14f);
            shaft.setStrokeCap(Paint.Cap.ROUND);

            canvas.drawLine(cx + cellSize * 0.32f, cy, cx + cellSize * 0.75f, cy, shaft);

            shaft.setStrokeWidth(cellSize * 0.10f);
            canvas.drawLine(cx + cellSize * 0.62f, cy, cx + cellSize * 0.62f, cy + cellSize * 0.18f, shaft);
            canvas.drawLine(cx + cellSize * 0.72f, cy, cx + cellSize * 0.72f, cy + cellSize * 0.12f, shaft);
        }

        // гравець
        float pl = playerC * cellSize;
        float pt = playerR * cellSize;
        float pad = cellSize * 0.15f;
        canvas.drawRect(pl + pad, pt + pad, pl + cellSize - pad, pt + cellSize - pad, playerPaint);


    }
}






