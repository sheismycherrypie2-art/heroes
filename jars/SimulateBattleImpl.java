package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class SimulateBattleImpl implements SimulateBattle {

    private PrintBattleLog printBattleLog;

    private static final int MAX_ROUNDS = 5000;

    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
        if (playerArmy == null || computerArmy == null) return;

        int rounds = 0;

        while (hasAlive(playerArmy) && hasAlive(computerArmy)) {
            rounds++;
            if (rounds > MAX_ROUNDS) return;

            List<Unit> all = new ArrayList<>();
            addAlive(all, playerArmy);
            addAlive(all, computerArmy);

            if (all.isEmpty()) return;

            Collections.sort(all, new Comparator<Unit>() {
                @Override
                public int compare(Unit a, Unit b) {
                    return Integer.compare(b.getBaseAttack(), a.getBaseAttack());
                }
            });

            List<Unit> order = new ArrayList<>();
            int i = 0;

            while (i < all.size()) {
                int atk = all.get(i).getBaseAttack();

                List<Unit> same = new ArrayList<>();
                while (i < all.size() && all.get(i).getBaseAttack() == atk) {
                    same.add(all.get(i));
                    i++;
                }

                List<Unit> my = new ArrayList<>();
                List<Unit> enemy = new ArrayList<>();

                for (Unit u : same) {
                    if (playerArmy.getUnits() != null && playerArmy.getUnits().contains(u)) {
                        my.add(u);
                    } else {
                        enemy.add(u);
                    }
                }

                Collections.shuffle(my);
                Collections.shuffle(enemy);

                int a = 0;
                int b = 0;
                while (a < my.size() || b < enemy.size()) {
                    if (a < my.size()) order.add(my.get(a++));
                    if (b < enemy.size()) order.add(enemy.get(b++));
                }
            }

            boolean anyAttack = false;

            for (Unit u : order) {
                if (u == null) continue;
                if (!u.isAlive()) continue;
                if (u.getProgram() == null) continue;

                if (!hasAlive(playerArmy) || !hasAlive(computerArmy)) return;

                Unit target = u.getProgram().attack();

                if (printBattleLog != null) {
                    printBattleLog.printBattleLog(u, target);
                }

                if (target != null) anyAttack = true;
            }

            if (!anyAttack) return;
        }
    }

    private void addAlive(List<Unit> dst, Army army) {
        if (army == null || army.getUnits() == null) return;
        for (Unit u : army.getUnits()) {
            if (u != null && u.isAlive()) dst.add(u);
        }
    }

    private boolean hasAlive(Army army) {
        if (army == null || army.getUnits() == null) return false;
        for (Unit u : army.getUnits()) {
            if (u != null && u.isAlive()) return true;
        }
        return false;
    }
}