package org.example;
import java.io.IOException;
import java.io.RandomAccessFile;

//File manager для управления I/O
class BtFileManager {
    int t;
    RandomAccessFile file;
    long lastOffset;
    int maxSize;
    BtFileManager(String path, int t) throws IOException {
        this.file = new RandomAccessFile(path, "rw");
        this.t = t;
        this.maxSize = 1 + 4 + (4 * (2 * this.t - 1)) + 8 * 2 * this.t;
        this.lastOffset = file.getFilePointer();
    }

    long checkLength() throws IOException {
        return this.file.length();
    }

    BtNode allocateNode(boolean leaf) throws IOException {
        BtNode node = new BtNode(this.t);
        node.currOffset = this.lastOffset;
        this.lastOffset = this.lastOffset + this.maxSize;
        if(leaf){
            this.lastOffset -= 8*2*this.t;
        }
        return node;
    }

    void diskWrite(BtNode node) throws IOException {
        long offset = node.currOffset;
        serializeNode(node, this.file, offset);
    }

    private void serializeNode(BtNode node, RandomAccessFile file, long offset) throws IOException {
        file.seek(offset);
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
    }

    BtNode diskRead(long offset) throws IOException {
        return deserializeNode(this.file, offset, this.t);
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

    void close() throws IOException {
        if (file != null) {
            file.close();
        }
    }
}
