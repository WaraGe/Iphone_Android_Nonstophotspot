package com.ukbuild.padlink;
import android.app.*;
import android.widget.*;
import android.net.Uri;
import java.io.*;
import java.util.*;
import javax.crypto.*;
import javax.crypto.spec.*;
import java.security.SecureRandom;

final class Vault {
    static byte[] crypt(byte[] input,char[] pass,boolean encrypt)throws Exception{
        if(pass==null)throw new IOException();
        try{return process(input,pass,encrypt);}
        finally{Arrays.fill(pass,'\0');}
    }
    private static byte[] process(byte[] input,char[] pass,boolean encrypt)throws Exception{
        if(pass.length<8)throw new IOException();
        byte[] salt=new byte[16];
        if(encrypt)new SecureRandom().nextBytes(salt);
        else{
            if(input.length<48||input[0]!='P'||input[1]!='L'||input[2]!='3'||input[3]!=1)throw new IOException();
            System.arraycopy(input,4,salt,0,16);
        }
        PBEKeySpec spec=new PBEKeySpec(pass,salt,210000,256);
        try{
            byte[] key=SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            SecretKeySpec aes=new SecretKeySpec(key,"AES");Arrays.fill(key,(byte)0);
            Cipher cipher=Cipher.getInstance("AES/GCM/NoPadding");
            if(!encrypt){
                cipher.init(Cipher.DECRYPT_MODE,aes,new GCMParameterSpec(128,input,20,12));
                return cipher.doFinal(input,32,input.length-32);
            }
            cipher.init(Cipher.ENCRYPT_MODE,aes);
            if(cipher.getIV().length!=12)throw new IOException();
            ByteArrayOutputStream out=new ByteArrayOutputStream();
            out.write(new byte[]{'P','L','3',1});out.write(salt);out.write(cipher.getIV());out.write(cipher.doFinal(input));
            return out.toByteArray();
        }finally{spec.clearPassword();}
    }
    static void ask(Home h,int code,Uri uri){
        EditText pass=new EditText(h);pass.setInputType(129);pass.setImportantForAutofill(2);
        AlertDialog d=new AlertDialog.Builder(h).setTitle(Lang.t(h,"암호 8자 이상 · 분실 시 복구 불가")).setView(pass)
            .setPositiveButton(android.R.string.ok,null).setNegativeButton(android.R.string.cancel,null).create();
        d.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);d.setOnDismissListener(dialog->pass.getText().clear());d.show();
        d.getButton(-1).setOnClickListener(v->{
            if(pass.length()<8){pass.setError("8+");return;}
            char[] password=new char[pass.length()];pass.getText().getChars(0,password.length,password,0);pass.setText("");
            d.dismiss();Planner.file(h,code,uri,password);
        });
    }
}