package ActionStuff.Item;

import ActionStuff.ActionResult;
import BattleStuff.Team;
import MonsterStuff.Monster;

public class HealingItem extends Item {
    private final int healAmount;
    private final Team ownerTeam;

    public HealingItem(Team ownerTeam, String itemName, int healAmount) {
        super(itemName);
        this.ownerTeam = ownerTeam;
        this.healAmount = healAmount;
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
        return ActionResult.success();
    }
}
