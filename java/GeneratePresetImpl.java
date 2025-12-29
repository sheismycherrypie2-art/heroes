package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.*;

public class GeneratePresetImpl implements GeneratePreset {

    public GeneratePresetImpl() {}

    private static final int MAX_PER_TYPE = 11;
    private static final int WIDTH_LEFT = 3;   // x = 0..2
    private static final int HEIGHT = 21;      // y = 0..20

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        Army army = new Army();
        List<Unit> result = new ArrayList<>();
        Map<String, Integer> countByType = new HashMap<>();
        int points = 0;

        if (unitList == null || unitList.isEmpty() || maxPoints <= 0) {
            army.setUnits(result);
            army.setPoints(0);
            return army;
        }

        List<int[]> freeCells = new ArrayList<>(WIDTH_LEFT * HEIGHT);
        for (int x = 0; x < WIDTH_LEFT; x++) {      // 0,1,2
            for (int y = 0; y < HEIGHT; y++) {      // 0..20
                freeCells.add(new int[]{x, y});
            }
        }
        Collections.shuffle(freeCells, new Random());

        //сортируем шаблоны по эффективности: начнем атака-стоимость, потом здоровье-стоимость
        List<Unit> templates = new ArrayList<>(unitList);
        templates.sort((a, b) -> {
            int c = Double.compare(effAttack(b), effAttack(a));
            if (c != 0) return c;
            return Double.compare(effHealth(b), effHealth(a));
        });

        //набираем армию: крутимся, пока можем что-то добавить
        int cellIndex = 0;
        boolean addedSomething = true;

        while (addedSomething) {
            addedSomething = false;

            for (Unit t : templates) {
                if (cellIndex >= freeCells.size()) break; // места нет

                String type = t.getUnitType();
                int used = countByType.getOrDefault(type, 0);

                if (used >= MAX_PER_TYPE) continue;

                int cost = t.getCost();
                if (points + cost > maxPoints) continue;

                // берём следующую случайную клетку
                int[] cell = freeCells.get(cellIndex++);
                int x = cell[0];
                int y = cell[1];

                String name = type + " " + (used + 1);

                Unit u = new Unit(
                        name,
                        type,
                        t.getHealth(),
                        t.getBaseAttack(),
                        cost,
                        t.getAttackType(),
                        t.getAttackBonuses(),
                        t.getDefenceBonuses(),
                        x,
                        y
                );
                u.setAlive(true);

                result.add(u);
                countByType.put(type, used + 1);
                points += cost;

                addedSomething = true;
            }
        }

        army.setUnits(result);
        army.setPoints(points);
        return army;
    }

    private static double effAttack(Unit u) {
        return u.getCost() == 0 ? 0.0 : (double) u.getBaseAttack() / (double) u.getCost();
    }

    private static double effHealth(Unit u) {
        return u.getCost() == 0 ? 0.0 : (double) u.getHealth() / (double) u.getCost();
    }
}