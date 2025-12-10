package org.example;

public class BtNode {
    public boolean leaf;
    public int n;
    long currOffset;
    public int[] key;
    public BtNode[] children;
    public long[] childs;

    BtNode(int t){
        this.key = new int[2*t-1];
        this.children = new BtNode[2*t];
        this.childs = new long[2*t];
        this.leaf = true;
        this.currOffset = -1;
    }
}
