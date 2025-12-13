package benchmark;
import org.example.Btree;
import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.Blackhole;
import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.RunnerException;
import org.openjdk.jmh.runner.options.Options;
import org.openjdk.jmh.runner.options.OptionsBuilder;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;
import java.util.concurrent.TimeUnit;

@State(Scope.Benchmark)
public class BtreeNonOptBenchmark {
    @Param({"50"})
    int t;
    @Param({"1000"})
    int n;
    int[] keys;
    int[] mKeysIns;
    Btree tree;
    private Random random;
    int key;
    int skey;
    int dkey;

    @Setup(Level.Iteration)
    public void setUp() throws IOException {
        random = new Random(42); // Фиксированный seed для воспроизводимости
        keys = random.ints(n, 0, n * 3).distinct().toArray();
        mKeysIns = random.ints(n, n*3, n * 4).distinct().toArray();
        key = random.nextInt(n*5); /*ключ, которого точно нет в дереве*/
        skey = random.nextInt(n*2); /*ключ, который точно есть в дереве*/
        dkey = random.nextInt(n); /*ключ, который точно есть в дереве*/
        Files.deleteIfExists(Path.of("btree.dat"));
        Files.deleteIfExists(Path.of("btree_meta.dat"));
        this.tree = new Btree(t);
        for (int i : keys){
            tree.btinsert(i);
        }
    }

    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.NANOSECONDS)
    @Warmup(iterations = 5)
    @Measurement(iterations = 5)
    @Fork(1)
    @Benchmark
    public void insert() throws IOException {
        tree.btinsert(key);
    }

    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.NANOSECONDS)
    @Warmup(iterations = 5)
    @Measurement(iterations = 5)
    @Fork(1)
    @Benchmark
    public void search(Blackhole bh) throws IOException {
        bh.consume(tree.btsearch(skey));
    }

    public static void main(String[] args) throws RunnerException {
        Options options = new OptionsBuilder()
                .include(BtreeNonOptBenchmark.class.getSimpleName())
                .forks(1)
                .build();

        new Runner(options).run();
    }
}

