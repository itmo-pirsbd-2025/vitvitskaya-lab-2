package org.example;

//in memory BTree
public class Bt {
    int t;
    BtNode root;

    public Bt(int t){
        this.t = t;
        this.root = new BtNode(t);
    }

    public void btinsert(int key)  {
        BtNode r = this.root;
        if (r.n == this.t * 2 - 1){
            BtNode s = new BtNode(this.t);
            this.root = s;
            s.leaf = false;
            s.n = 0;
            s.children[0] = r;
            btsplitchild(s, this.t, 0);
            btinsertnonfull(s, key, this.t);
        }
        else {
           btinsertnonfull(r, key, this.t);
        }
    }

    private void btsplitchild(BtNode x, int t, int i) {
        BtNode z = new BtNode(t);
        BtNode y = x.children[i];
        z.leaf = y.leaf;
        z.n = t-1;
        for (int j = 0; j < t-1; j++){
            z.key[j] = y.key[j+t];
        }
        if(!y.leaf){
            for(int j = 0; j < t; j++){
                z.children[j] = y.children[j+t];
            }
        }
        y.n = t-1;
        for (int j = x.n; j >= i+1; j--){
            x.children[j+1] = x.children[j];
        }
        x.children[i+1] = z;
        for (int j = x.n-1; j >= i; j--){
            x.key[j+1] = x.key[j];
        }
        x.key[i] = y.key[t-1];
        x.n = x.n+1;
    }

   private void btinsertnonfull(BtNode x, int k, int t) {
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
        }
        else{
            while (i >= 0){
                if(k >= x.key[i]){
                    break;
                }
                i--;
            }
            i = i+1;
            BtNode ch = x.children[i];
            if (ch == null){
                ch = x.children[i-1];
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
                ch = x.children[i];
            }
            btinsertnonfull(ch, k, t);
        }
   }

   public boolean btsearch(int key) {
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
   private boolean btsearch(BtNode x, int k, int t) {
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
            BtNode ch = x.children[i];
            if (ch == null){
                return false;
            }
            return btsearch(ch, k, t);
        }
   }


//   void btdeletenode(BtNode x, int k, int t){
//        int i = x.n-1;
//        while(i >= 0){
//            if(k > x.key[i]){
//                break;
//            }
//            i--;
//       }
//        i = i+1;
//        BtNode ch = x.children[i];
//        boolean flg = false;
//        for(int j = 0; j < ch.n; j++){
//            if (k == ch.key[i]){
//                flg = true;
//                break;
//            }
//        }
//        if(flg){
//            delete(x, k, i);
//        } else {
//            btdeletenode(x, k, t);
//        }
//   }

//    private void delete(BtNode x, int k, int i){
//        BtNode z = x.children[i];
//        if (z.leaf){
//            //if(z.n-1 < )
//            while (i >= 0){
//                if(k > x.key[i]){
//                    return;
//                }
//                else if(k == x.key[i]){
//                    break;
//                }
//                i--;
//            }
//            for (int j = i; j < x.n-1; j++){
//                x.key[j] = x.key[j+1];
//            }
//            x.n--;
//        }
//        else{
//            while (i >= 0){
//                if(k > x.key[i]){
//                    break;
//                }
//                i--;
//            }
//            i = i+1;
//            BtNode ch = x.children[i];
//            //while()
//            if (ch == null){
//                ch = x.children[i-1];
//                int k_n = x.key[i-1];
//                x.key[i-1] = k;
//                k = k_n;
//                i = i-1;
//            }
//            if (ch.n == 2*t-1){
//                btsplitchild(x, t, i);
//                x.leaf = false;
//                if(k > x.key[i]){
//                    i++;
//                }
//                ch = x.children[i];
//            }
//            btinsertnonfull(ch, k, t);
//        }
//    }
}
