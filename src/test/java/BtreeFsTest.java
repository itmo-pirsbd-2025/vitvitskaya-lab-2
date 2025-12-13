import org.example.Btree;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;

public class BtreeFsTest {
    final int t = 3;
    Btree tree;
    int[] keys;
    int outbk;
    final Random random = new Random();

    @BeforeEach
    void setUp() throws IOException, InterruptedException {
        int size = 100;
        int maxBound = 100;
        this.keys = random
                .ints(size, 0, maxBound)
                .toArray();
        this.outbk = random.nextInt(maxBound+1, maxBound*2);
        Files.deleteIfExists(Path.of("btree.dat"));
        Files.deleteIfExists(Path.of("btree_meta.dat"));
    }

    @Test()
    void insert() throws IOException {
        this.tree = new Btree(this.t);
        for (int k : keys){
            tree.btinsert(k);
        }
        for (int k : keys){
            assert tree.btsearch(k);
        }
    }

    @Test
    void search() throws IOException {
        this.tree = new Btree(this.t);
        for (int k : keys) {
            tree.btinsert(k);
        }
        boolean s = true;
        if (tree.btsearch(outbk)) {
            s = false;
        }
        assert s;
    }
}
