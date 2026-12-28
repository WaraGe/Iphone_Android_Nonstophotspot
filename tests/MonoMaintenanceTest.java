package com.ukbuild.padlink;
import java.io.*;
import java.util.Arrays;
import java.nio.charset.StandardCharsets;

public final class MonoMaintenanceTest {
    static int count;
    static void check(boolean b){if(!b)throw new AssertionError(count);count++;}
    static void reject(String header)throws Exception{
        String key="01234567890123456789012345678901";
        byte[] request=("POST /"+key+" HTTP/1.1\r\n"+header+"\r\n\r\n{}").getBytes(StandardCharsets.US_ASCII);
        try{PhoneReply.receive(new ByteArrayInputStream(request),key);throw new AssertionError();}
        catch(IOException expected){count++;}
    }
    public static void main(String[] args)throws Exception{
        reject("Content-Length: 2\r\ncontent-length: 2");
        reject("Transfer-Encoding: chunked\r\nContent-Length: 2");
        reject("Content-Length: -2");
        reject("Content-Length: +2");
        reject("Content-Length: 1025");
        for(int i=0;i<Planner.displayInts.length;i++){
            check(Planner.validChoice(i,Planner.defaults[i]));
            check(!Planner.validChoice(i,0));
            check(!Planner.validChoice(i,Integer.MAX_VALUE));
        }
        for(String s:new String[]{"short","test-password"}){
            char[] pass=s.toCharArray();
            try{Vault.crypt(new byte[3],pass,false);throw new AssertionError();}
            catch(IOException expected){check(Arrays.equals(pass,new char[s.length()]));}
        }
        System.out.println("MonoMaintenanceTest: "+count+" checks passed");
    }
}
