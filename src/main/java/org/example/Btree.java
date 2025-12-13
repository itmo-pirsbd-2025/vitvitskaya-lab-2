package org.example;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

//неоптимизированный класс реализации Btree без file manager
public class Btree {
    int t;
    BtNode root;
    final String path = "btree.dat";
    long rootOffset;
    final String metaPath = "btree_meta.dat";

    public Btree(int t) throws IOException {
        if(Files.exists(Path.of(metaPath))){
            readMeta();
        } else {
            this.t = t;
            this.rootOffset = 0;
        }
        if(Files.exists(Path.of(path))){
            root = diskRead(this.rootOffset);
        } else {
            this.root = new BtNode(t);
        }
        this.root.currOffset = this.rootOffset;
    }

    public void btinsert(int key) throws IOException {
        BtNode r = this.root;
        if (r.n == this.t * 2 - 1){
            BtNode s = new BtNode(this.t);
            this.root = s;
            s.leaf = false;
            s.n = 0;
            //s.children[0] = r;
            s.childs[0] = this.rootOffset;
            this.rootOffset = btsplitchild(s, this.t, 0);
            s.currOffset = this.rootOffset;
            btinsertnonfull(s, key, this.t);
        }
        else {
            btinsertnonfull(r, key, this.t);
        }
        writeMeta();
    }

    private long btsplitchild(BtNode x, int t, int i) throws IOException {
        BtNode z = new BtNode(t);
        BtNode y = diskRead(x.childs[i]);
        z.leaf = y.leaf;
        z.n = t-1;
        for (int j = 0; j < t-1; j++){
            z.key[j] = y.key[j+t];
        }
        if(!y.leaf){
            for(int j = 0; j < t; j++){
                z.childs[j] = y.childs[j+t];
            }
        }
        y.n = t-1;
        for (int j = x.n; j >= i+1; j--){
            x.childs[j+1] = x.childs[j];
        }
        x.childs[i+1] = diskWrite(z);
        for (int j = x.n-1; j >= i; j--){
            x.key[j+1] = x.key[j];
        }
        x.key[i] = y.key[t-1];
        x.n = x.n+1;
        diskWrite(y);
        return diskWrite(x);
    }

    private long btinsertnonfull(BtNode x, int k, int t) throws IOException {
        int i = x.n-1;
        if (x.leaf){
            while (i >= 0){
                if(k >= x.key[i]){
                    break;
                }
                x.key[i+1] = x.key[i];
                i--;
            }
            x.key[i+1] = k;
            x.n++;
            return diskWrite(x);
        }
        else{
            while (i >= 0){
                if(k >= x.key[i]){
                    break;
                }
                i--;
            }
            i = i+1;
            BtNode ch = diskRead(x.childs[i]);
            if (ch.n == 0){
                ch = diskRead(x.childs[i-1]);
                int k_n = x.key[i-1];
                x.key[i-1] = k;
                k = k_n;
                i = i-1;
            }
            if (ch.n == 2*t-1){
                btsplitchild(x, t, i);
                x.leaf = false;
                if(k > x.key[i]){
                    i++;
                }
                ch = diskRead(x.childs[i]);
            }
            return btinsertnonfull(ch, k, t);
        }
    }

    public boolean btsearch(int key) throws IOException {
        BtNode x = this.root;
        if(x == null){
            return false;
        }
        else if(x.n == 0){
            return  false;
        }
        else{
            return btsearch(x, key, this.t);
        }
    }
    private boolean btsearch(BtNode x, int k, int t) throws IOException {
        int i = x.n-1;
        if (x.leaf){
            while (i >= 0){
                if(k > x.key[i]){
                    break;
                }
                else if(k == x.key[i]){
                    return true;
                }
                i--;
            }
            return false;
        }
        else{
            while (i >= 0){
                if(k > x.key[i]){
                    break;
                }
                else if(k == x.key[i]){
                    return true;
                }
                i--;
            }
            i = i+1;
            BtNode ch = diskRead(x.childs[i]); //x.children[i];
            if (ch == null){
                return false;
            }
            return btsearch(ch, k, t);
        }
    }

    long diskWrite(BtNode node) throws IOException {
        try(RandomAccessFile file = new RandomAccessFile(this.path, "rw")) {
            long offset = node.currOffset;
            if (offset == -1) {
                offset = file.length();
            }
            return serializeNode(node, file, offset);
        }
    }

    BtNode diskRead(long offset) throws IOException {
        try(RandomAccessFile file = new RandomAccessFile(this.path, "rw")){
            return deserializeNode(file, offset, this.t);
        }
    }

    private long serializeNode(BtNode node, RandomAccessFile file, long offset) throws IOException {
        file.seek(offset);
        long currOffset = file.getFilePointer();
        file.writeBoolean(node.leaf);
        file.writeInt(node.n); // Сохраняем количество ключей
        for (int i = 0; i < this.t*2-1; i++) {
            file.writeInt(node.key[i]); // Сохраняем ключи
        }

        if (!node.leaf) {
            for (int i = 0; i < this.t*2; i++) {
                file.writeLong(node.childs[i]); // Сохраняем офсет дочернего узла
            }
        }
        return currOffset;
    }

    private BtNode deserializeNode(RandomAccessFile file, long offset, int t) throws IOException {
        file.seek(offset);
        BtNode node = new BtNode(t);
        node.leaf = file.readBoolean();
        int numKeys = file.readInt(); // Читаем количество ключей
        node.currOffset = offset;
        node.n = numKeys;

        for (int i = 0; i < this.t*2-1; i++) {
            node.key[i] = file.readInt(); // Читаем ключи
        }

        if (!node.leaf) {
            for (int i = 0; i < this.t*2; i++) {
                node.childs[i] = file.readLong();
            }
        }
        return node;
    }

    private void readMeta(){
        try (FileChannel fileChannel = FileChannel.open(Paths.get(this.metaPath))) {
            ByteBuffer buffer = ByteBuffer.allocate(12);
            while (fileChannel.read(buffer) > 0) {
                buffer.flip(); // Переключаемся на режим чтения
                // Чтение int
                this.t = buffer.getInt();
                // Чтение long
                this.rootOffset = buffer.getLong();
                buffer.clear(); // Очищаем буфер для следующей записи
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void writeMeta(){
        try (FileChannel fileChannel = FileChannel.open(Paths.get(this.metaPath), StandardOpenOption.CREATE, StandardOpenOption.WRITE)) {
            ByteBuffer buffer = ByteBuffer.allocate(12);
            // Запись int
            buffer.putInt(this.t);
            // Запись long
            buffer.putLong(this.rootOffset);
            buffer.flip(); // Переключаемся на режим записи
            // Записываем данные в файл
            fileChannel.write(buffer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
