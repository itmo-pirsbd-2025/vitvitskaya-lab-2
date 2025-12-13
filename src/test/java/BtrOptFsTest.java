import org.example.BtNode;
import org.example.Btr;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;

import static org.junit.Assert.*;

public class BtrOptFsTest {
    final int t = 3;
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
        try (Btr tree = new Btr(this.t)){
            for (int k : keys){
                tree.btinsert(k);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        try(Btr tree = new Btr(this.t)){
            for (int k : keys){
                assert tree.btsearch(k);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void testInsertAndSplit() {
        try (Btr tree = new Btr(3)) {
            for (int i = 1; i <= 10; i++) {
                tree.btinsert(i * 10);
            }

            assertEquals(2, tree.root.n); // Корень должен иметь 2 ключа после разделения
            assertEquals(30, tree.root.key[0]);
            assertEquals(60, tree.root.key[1]);

            // Проверяем дочерние узлы
            BtNode fch = tree.getNode(tree.root.childs[0]);
            BtNode sch = tree.getNode(tree.root.childs[1]);
            BtNode tch = tree.getNode(tree.root.childs[2]);

            assertEquals(2, fch.n); // Левый дочерний узел должен иметь 3 ключа
            assertEquals(10, fch.key[0]);
            assertEquals(20, fch.key[1]);

            assertEquals(2, sch.n); // Правый дочерний узел должен иметь 2 ключа
            assertEquals(40, sch.key[0]);
            assertEquals(50, sch.key[1]);

            assertEquals(4, tch.n);
            assertEquals(70, tch.key[0]); // Правый дочерний узел должен иметь 2 ключа
            assertEquals(80, tch.key[1]);
            assertEquals(90, tch.key[2]);
            assertEquals(100, tch.key[3]);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void search() {
        try (Btr tree = new Btr(this.t)){
            for (int k : keys) {
                tree.btinsert(k);
            }
            boolean s = true;
            if (tree.btsearch(outbk)) {
                s = false;
            }
            assert s;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void testInsertMultipleKeys() {
        try(Btr tree = new Btr(3)) {
            for (int i = 1; i <= 6; i++) {
                tree.btinsert(i * 10);
            }

            assertEquals(1, tree.root.n); // Корень должен иметь 3 ключа
            assertEquals(30, tree.root.key[0]);

            assertNotEquals(0, tree.root.childs[1]);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
