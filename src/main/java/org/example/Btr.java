package org.example;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

//оптимизированный класс реализации BTree с использованием file manager
public class Btr implements AutoCloseable {
    int t;
    public BtNode root;
    long rootOffset;
    final String path = "btree.dat";
    final String metaPath = "btree_meta.dat";
    public BtFileManager fm;

    public Btr(int t) throws IOException {
        if(Files.exists(Path.of(this.metaPath))){
            readMeta();
        } else {
            //System.out.println("Meta was not found or was not created. Btree will be reinitialized");
            this.t = t;
            this.rootOffset = 0;
        }
        this.fm = new BtFileManager(this.path, this.t);
        if (this.fm.checkLength() != 0) {
            this.root = fm.diskRead(this.rootOffset);
        } else {
            this.root = fm.allocateNode(true);
        }
        this.root.currOffset = this.rootOffset;
    }

    public void btinsert(int key) throws IOException {
        BtNode r = this.root;
        if (r.n == this.t * 2 - 1) {
            BtNode s = fm.allocateNode(false);
            this.root = s;
            s.leaf = false;
            s.n = 0;
            s.childs[0] = this.rootOffset;
            this.rootOffset = s.currOffset;
            btsplitchild(s, this.t, 0);
            s.currOffset = this.rootOffset;
            btinsertnonfull(s, key, this.t);
        } else {
            btinsertnonfull(r, key, this.t);
        }
        writeMeta();
    }

    private void btsplitchild(BtNode x, int t, int i) throws IOException {
        BtNode y = fm.diskRead(x.childs[i]);
        BtNode z = fm.allocateNode(y.leaf);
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

        x.childs[i+1] = z.currOffset;
        for (int j = x.n-1; j >= i; j--){
            x.key[j+1] = x.key[j];
        }
        x.key[i] = y.key[t-1];
        x.n = x.n+1;
        fm.diskWrite(y);
        fm.diskWrite(z);
        fm.diskWrite(x);
    }

    private void btinsertnonfull(BtNode x, int k, int t) throws IOException {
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
            fm.diskWrite(x);
        }
        else{
            while (i >= 0){
                if(k >= x.key[i]){
                    break;
                }
                i--;
            }
            i = i+1;
            BtNode ch = fm.diskRead(x.childs[i]);
            if (ch.n == 2*t-1){
                btsplitchild(x, t, i);
                x.leaf = false;
                if(k > x.key[i]){
                    i++;
                }
                ch = fm.diskRead(x.childs[i]);
            }
            btinsertnonfull(ch, k, t);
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
            BtNode ch = fm.diskRead(x.childs[i]); //x.children[i];
            if (ch == null){
                return false;
            }
            return btsearch(ch, k, t);
        }
    }

    public BtNode getNode(long offset) throws IOException {
        return this.fm.diskRead(offset);
    }

    private void readMeta(){
        try (FileChannel fileChannel = FileChannel.open(Paths.get(this.metaPath))) {
            ByteBuffer buffer = ByteBuffer.allocate(12);
            while (fileChannel.read(buffer) > 0) {
                buffer.flip(); // Переключаемся на режим чтения
                this.t = buffer.getInt();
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
            buffer.putInt(this.t);
            buffer.putLong(this.rootOffset);
            buffer.flip();
            fileChannel.write(buffer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void close() throws IOException {
        if (fm != null) {
            fm.close();
            fm = null; // Установите в null, чтобы избежать повторного закрытия
        }
    }
}
