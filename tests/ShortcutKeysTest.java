package com.ukbuild.padlink;
import java.util.*;
public class ShortcutKeysTest {
    static int n;
    static void check(boolean yes){if(!yes)throw new AssertionError(n);n++;}
    public static void main(String[] args){
        for(int key:new int[]{30,31})for(boolean slow:new boolean[]{false,true}){
            List<Integer> frames=new ArrayList<>(),timing=new ArrayList<>();
            check(ShortcutKeys.send(key,slow,false,b->{
                if(b.length!=8||b[1]!=0)throw new AssertionError();
                for(int i=3;i<8;i++)if(b[i]!=0)throw new AssertionError();
                frames.add(b[0]*100+(int)b[2]);return true;
            },timing::add));
            check(frames.equals(slow?Arrays.asList(0,100,300,300+key,300,100,0):Arrays.asList(300,300+key,300,0)));
            check(timing.equals(slow?Arrays.asList(650,80,120,180,80,60):Arrays.asList(40,85,35)));
        }
        check(!ShortcutKeys.send(32,true,false,b->{throw new AssertionError();},i->{}));
        check(!ShortcutKeys.send(30,true,false,b->b[0]!=1,i->{}));
        check(!ShortcutKeys.send(31,true,false,b->{throw new SecurityException();},i->{}));
        for(int key:new int[]{30,31})for(boolean slow:new boolean[]{false,true}){
            List<Integer> f=new ArrayList<>();
            check(ShortcutKeys.send(key,slow,true,b->{f.add(b[0]*100+(int)b[2]);return true;},i->{}));
            check(f.equals(slow?Arrays.asList(0,key+35,0):Arrays.asList(key+35,0)));
        }
        System.out.println("ShortcutKeysTest: "+n+" checks passed");
    }
}
