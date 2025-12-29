package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;

import java.util.*;

public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {

    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget) {
        if (unitsByRow == null) return new ArrayList<>();

        Set<String> busy = new HashSet<>();
        List<Unit> all = new ArrayList<>();

        for (List<Unit> row : unitsByRow) {
            if (row == null) continue;
            for (Unit u : row) {
                if (u == null) continue;
                if (!u.isAlive()) continue;

                all.add(u);
                busy.add(u.getxCoordinate() + ":" + u.getyCoordinate());
            }
        }

        List<Unit> res = new ArrayList<>();
        int dy = isLeftArmyTarget ? 1 : -1;

        for (Unit u : all) {
            int nx = u.getxCoordinate();
            int ny = u.getyCoordinate() + dy;

            if (ny < 0 || ny > 20) {
                res.add(u);
            } else {
                String k = nx + ":" + ny;
                if (!busy.contains(k)) res.add(u);
            }
        }

        return res;
    }
}