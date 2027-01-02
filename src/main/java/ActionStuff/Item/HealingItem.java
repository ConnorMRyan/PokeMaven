package ActionStuff.Item;

import ActionStuff.ActionResult;
import BattleStuff.Team;
import MonsterStuff.Monster;

public class HealingItem extends Item {
    public static final String SUPER_POTION = "Super Potion";
    private static final int SUPER_POTION_HEAL = 50;

    private final int healAmount;
    private final Team ownerTeam;

    public HealingItem(Team ownerTeam, String itemName, int healAmount) {
        super(itemName);
        this.ownerTeam = ownerTeam;
        this.healAmount = healAmount;
    }

    public static HealingItem superPotion(Team ownerTeam) {
        return new HealingItem(ownerTeam, SUPER_POTION, SUPER_POTION_HEAL);
    }

    public boolean canUse(Monster user) {
        return ownerTeam != null
                && ownerTeam.hasItem(itemName)
                && user != null
                && !user.isFainted()
                && user.getCurrentHp() < user.getTOTAL_HP();
    }

    @Override
    public ActionResult execute(Monster user, Monster defender) {
        if (!canUse(user) || !ownerTeam.consumeItem(itemName)) {
            return ActionResult.failed();
        }
        user.heal(healAmount);
        System.out.println(ownerTeam.getTrainerName() + " used a " + itemName + " on " + user.getNAME());
        return ActionResult.success();
    }
}
