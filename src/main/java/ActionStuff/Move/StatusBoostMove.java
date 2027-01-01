package ActionStuff.Move;

import ActionStuff.ActionResult;
import MonsterStuff.Monster;


import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class StatusBoostMove extends MoveBase {
    Map<String, Integer> statsMap;
    boolean targetOpp;
    String statMoveName;


    public StatusBoostMove(final String str) {
        statsMap = new HashMap<>();
        final Scanner in = new Scanner(str);
        in.useDelimiter(",");
        this.statMoveName = in.next();
        targetOpp = in.next().equals("true");
        currentPP = in.nextInt();
        in.useDelimiter("`");
        while (in.hasNext()) {
            final Scanner out = new Scanner(in.next());
            out.useDelimiter(",");
            statsMap.put(out.next(), out.nextInt());
        }
        maxPP = currentPP;

    }

    @Override
    public ActionResult execute(final Monster user, final Monster defender) {
        if (!canUse() || user.fainted) {
            return ActionResult.failed();
        }
        System.out.println(user.getNAME() + " used " + statMoveName);
        Monster target;
        if (targetOpp) {
            target = defender;
        } else {
            target = user;
        }
        if (statsMap.containsKey("speed")) {
            target.setSpdMod(target.getSpdMod() + statsMap.get("speed"));
            if (target.getSpdMod() + statsMap.get("speed") > 6) {
                System.out.println("Speed is maxed!");
                target.setSpdMod(6);
            }
            if (target.getSpdMod() <= -6) {
                System.out.println("speed is min!");
                target.setSpdMod(-6);
            }
        }
        if (statsMap.containsKey("attack")) {
            target.setAtkMod(target.getAtkMod() + (statsMap.get("attack")));
            if (target.getAtkMod() >= 6) {
                System.out.println("attack is maxed!");
                target.setAtkMod(6);
            }
            if (target.getAtkMod() <= -6) {
                System.out.println("attack is min!");
                target.setAtkMod(-6);
            }
        }
        if (statsMap.containsKey("defense")) {
            target.setDefMod(target.getDefMod() + (statsMap.get("defense")));
            if (target.getDefMod() >= 6) {
                System.out.println("defense is maxed!");
                target.setDefMod(6);
            }
            if (target.getDefMod() <= -6) {
                System.out.println("defense is min!");
                target.setDefMod(-6);
            }
        }
        if (statsMap.containsKey("special-attack")) {
            target.setSpcMod(target.getSpcMod() + (statsMap.get("special-attack")));
            if (target.getSpcMod() >= 6) {
                System.out.println("Special is maxed!");
                target.setSpcMod(6);
            }
            if (target.getSpcMod() <= -6) {
                System.out.println("Special is min!");
                target.setSpcMod(-6);
            }
        }
        usePP();
        return ActionResult.success();
    }

    @Override
    public int getPriority() {
        return priority;
    }

    public String printMove() {
        final StringBuilder toPrint = new StringBuilder("2\n" + statMoveName + "," + targetOpp + "," + currentPP + ",");
        for (final String str : statsMap.keySet()) {
            toPrint.append(str).append(",").append(statsMap.get(str)).append("`");
        }
        toPrint.append("\n");
        return toPrint.toString();
    }


    @Override
    public String toString() {
        return this.statMoveName;
    }


    @Override
    public double estimateEffect(Monster user, Monster defender){
        return 0;
    }

    @Override
    public int getCurrentPP() {
        return currentPP;
    }


    @Override
     void usePP() {
        super.usePP();
    }
}

