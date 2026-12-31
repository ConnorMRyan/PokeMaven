package BattleStuff;

public class BattleState {
    private Team teamOne;
    private Team teamTwo;
    private boolean versusAi;
    private int activeId;
    private int teamOneActiveIndex;
    private int teamTwoActiveIndex;

    public static BattleState fromBattle(Battle battle) {
        BattleState battleState = new BattleState();
        battleState.teamOne = battle.teamOne;
        battleState.teamTwo = battle.teamTwo;
        battleState.versusAi = battle.isVersusAi();
        battleState.activeId = battle.activeID;
        battleState.teamOneActiveIndex = battle.teamOne.getActiveMonsterIndex();
        battleState.teamTwoActiveIndex = battle.teamTwo.getActiveMonsterIndex();
        return battleState;
    }

    public Team getTeamOne() {
        return teamOne;
    }

    public Team getTeamTwo() {
        return teamTwo;
    }

    public boolean isVersusAi() {
        return versusAi;
    }

    public int getActiveId() {
        return activeId;
    }

    public int getTeamOneActiveIndex() {
        return teamOneActiveIndex;
    }

    public int getTeamTwoActiveIndex() {
        return teamTwoActiveIndex;
    }
}