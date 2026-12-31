package ActionStuff.Item;

import ActionStuff.ActionResult;
import ActionStuff.BattleAction;
import MonsterStuff.Monster;

public class Item extends BattleAction {
    protected final String itemName;

    public Item() {
        this("Item");
    }

    public Item(String itemName) {
        this.itemName = itemName;
    }

    @Override
    public ActionResult execute(Monster user, Monster defender) {
        return ActionResult.failed();
    }

    @Override
    public int getPriority() {
        return 0;
    }
}
