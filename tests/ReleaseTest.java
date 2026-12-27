package com.ukbuild.padlink;
import java.time.LocalDate;
import java.util.Arrays;
public class ReleaseTest {
    static int n;
    static void check(boolean b){if(!b)throw new AssertionError(n);n++;}
    public static void main(String[] args)throws Exception{
        check(!Plus.quiet(5,5,5));check(Plus.quiet(23,22,7));check(Plus.quiet(0,22,7));
        check(!Plus.quiet(7,22,7));check(Plus.quiet(10,10,17));check(!Plus.quiet(17,10,17));
        check(Usage.cycle(LocalDate.of(2024,3,1),31)==LocalDate.of(2024,2,29).toEpochDay());
        check(Usage.cycle(LocalDate.of(2025,2,28),31)==LocalDate.of(2025,2,28).toEpochDay());
        byte[] data="backup".getBytes("UTF-8");
        byte[] enc=Vault.crypt(data,"example-test".toCharArray(),true);
        check(Arrays.equals(data,Vault.crypt(enc,"example-test".toCharArray(),false)));
        boolean denied=false;
        try{Vault.crypt(enc,"other-example".toCharArray(),false);}catch(javax.crypto.AEADBadTagException ex){denied=true;}
        check(denied);
        System.out.println("ReleaseTest: "+n+" checks passed");
    }
}