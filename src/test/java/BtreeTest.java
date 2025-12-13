import org.example.Bt;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Random;

public class BtreeTest {
    final int t = 3;
    Bt tree;
    int[] keys;
    int outbk;
    final Random random = new Random();

    @BeforeEach
    void setUp() {
        int size = 1000000;
        int maxBound = 1000000;
        this.keys = random
                .ints(size, 0, maxBound)
                .toArray();
        this.outbk = random.nextInt(maxBound+1, maxBound*2);
        this.tree = new Bt(this.t);
    }

    @Test()
    void insert(){
        for (int k : keys){
            tree.btinsert(k);
        }
        for (int k : keys){
            assert tree.btsearch(k);
        }
    }

    @Test
    void search(){
        for (int k : keys){
            tree.btinsert(k);
        }
        boolean s = true;
        if(tree.btsearch(outbk)){
            s = false;
        }
        assert s;
    }
}
