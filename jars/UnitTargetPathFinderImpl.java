package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;

import java.util.*;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {

    private static final int W = 27;
    private static final int H = 21;

    @Override
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList) {
        if (attackUnit == null || targetUnit == null) return new ArrayList<>();

        int sx = attackUnit.getxCoordinate();
        int sy = attackUnit.getyCoordinate();
        int tx = targetUnit.getxCoordinate();
        int ty = targetUnit.getyCoordinate();

        if (!inside(sx, sy) || !inside(tx, ty)) return new ArrayList<>();

        boolean[][] block = new boolean[W][H];
        if (existingUnitList != null) {
            for (Unit u : existingUnitList) {
                if (u == null) continue;
                if (!u.isAlive()) continue;
                if (u == attackUnit || u == targetUnit) continue;
                int x = u.getxCoordinate();
                int y = u.getyCoordinate();
                if (inside(x, y)) block[x][y] = true;
            }
        }

        boolean[][] vis = new boolean[W][H];
        int[][] px = new int[W][H];
        int[][] py = new int[W][H];

        for (int i = 0; i < W; i++) {
            Arrays.fill(px[i], -1);
            Arrays.fill(py[i], -1);
        }

        ArrayDeque<int[]> q = new ArrayDeque<>();
        q.add(new int[]{sx, sy});
        vis[sx][sy] = true;

        int[] dx = {-1,-1,-1, 0,0, 1,1,1};
        int[] dy = {-1, 0, 1,-1,1,-1,0,1};

        while (!q.isEmpty()) {
            int[] cur = q.poll();
            int cx = cur[0];
            int cy = cur[1];

            if (cx == tx && cy == ty) break;

            for (int i = 0; i < 8; i++) {
                int nx = cx + dx[i];
                int ny = cy + dy[i];

                if (!inside(nx, ny)) continue;
                if (vis[nx][ny]) continue;
                if (block[nx][ny]) continue;

                vis[nx][ny] = true;
                px[nx][ny] = cx;
                py[nx][ny] = cy;
                q.add(new int[]{nx, ny});
            }
        }

        if (!vis[tx][ty]) return new ArrayList<>();

        List<Edge> path = new ArrayList<>();
        int cx = tx;
        int cy = ty;

        path.add(new Edge(cx, cy));
        while (!(cx == sx && cy == sy)) {
            int pcx = px[cx][cy];
            int pcy = py[cx][cy];
            if (pcx == -1 && pcy == -1) return new ArrayList<>();
            cx = pcx;
            cy = pcy;
            path.add(new Edge(cx, cy));
        }

        Collections.reverse(path);
        return path;
    }

    private static boolean inside(int x, int y) {
        return x >= 0 && x < W && y >= 0 && y < H;
    }
}