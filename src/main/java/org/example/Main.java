package org.example;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;
import java.util.Random;

public class Main {
    public static void main(String[] args) throws IOException {
//        Btr btr = new Btr(3);
//        System.out.println(new File("btree.dat").length());
//    }
        int size = 10000;
        int maxBound = 10000;

        int[] keys = //new int[size];//{1,2,3,4,5};//,6,7,8,9,11,12};//,13,14};
//        try (FileChannel fileChannel = FileChannel.open(Paths.get("keys.txt"))) {
//            ByteBuffer buffer = ByteBuffer.allocate(4*size);
//            while (fileChannel.read(buffer) > 0) {
//                buffer.flip(); // Переключаемся на режим чтения
//                for(int i = 0; i < size; i++) {
//                    keys[i] = buffer.getInt();
//                }
//                buffer.clear(); // Очищаем буфер для следующей записи
//            }
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
                new Random()
                .ints(size, 0, maxBound)
                .toArray();

////////        for (int i : keys){
////////            System.out.print(i + ",");
////////        }
////        //int[] keys = {4895,323,488,306,322,64,418,201,782,464,764,103,672,628,456,316,690,192,106,135,998,846,674,572,744,7,529,545,753,633,368,228,736,8,803,629,867,754,461,771,915,692,405,454,109,850,974,313,229,679,957,2,541,985,51,575,748,999,650,142,514,147,301,737,918,638,88,500,266,140,526,828,79,789,57,566,794,709,267,65,224,249,227,874,654,958,564,778,304,920,864,974,283,691,354,970,631,178,633,362};
////        //System.out.println(keys.length);
        Btr tree = new Btr(3);
        for (int i =0; i < keys.length; i++){
            if(i%1000==0){
                System.out.println(i+" keys inserted");
            }
            //System.out.println(i);
            tree.btinsert(keys[i]);
        }
////        Arrays.sort(keys);
////        System.out.println(keys[keys.length-1]);
////        //Btree tree2 = new Btree(3);
////        //tree.btinsert(6);
////        //Btree tree1 = new Btree(3);
        for (int i = 0; i < keys.length; i++){
            if(i%1000==0){
                System.out.println(i+" keys searched");
            }
            if(!tree.btsearch(keys[i])){
                System.out.println("lost:" + keys[i]);
            }
        }
//        try (FileChannel fileChannel = FileChannel.open(Paths.get("keys.txt"), StandardOpenOption.CREATE, StandardOpenOption.WRITE)) {
//            ByteBuffer buffer = ByteBuffer.allocate(4*size);
//            for(int i : keys) {
//                buffer.putInt(i);
//            }
//            buffer.flip();
//            fileChannel.write(buffer);
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
    }
}