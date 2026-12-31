import Utils.Types;
import org.junit.jupiter.api.Test;

class TypesTest {

    @Test
    void getType() {
        int fire = Types.getType("FIRE");
        assert (fire == Types.FIRE);
    }

    @Test
    void typeName() {
        String type = Types.typeName(1);
        assert (type.equals("FIRE"));
    }

    @Test
    void values() {
        assert (Types.FIRE == 1);
    }

    @Test
    void valueOf() {

    }
}