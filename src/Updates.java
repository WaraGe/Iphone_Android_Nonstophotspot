package com.ukbuild.padlink;

import android.content.*;
import android.content.pm.*;
import android.net.Uri;
import android.provider.Settings;
import org.json.JSONObject;
import java.io.*;
import java.net.*;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.concurrent.*;

final class Updates {
    static final String REPO="WaraGe/Iphone_Android_Nonstophotspot";
    static final String META="https://raw.githubusercontent.com/"+REPO+"/main/update-v2.json";
    static final ExecutorService IO=Executors.newSingleThreadExecutor();
    final Home home;
    final SharedPreferences prefs;
    volatile boolean running,waiting;
    volatile String version,hash;
    long code;
    boolean available,ready;
    String state="새 버전을 확인할 수 있습니다.";
    Updates(Home a){home=a;prefs=a.getSharedPreferences("updates",0);}
    boolean auto(){return prefs.getBoolean("auto",true);}
    void display(String text){
        home.runOnUiThread(()->{
            if(home.isDestroyed())return;
            state=text;
            home.updateStatus();
        });
    }
    static final String RATE_LIMITED="업데이트 서버 응답 제한 · 잠시 후 다시 시도하세요.";
    static final String CHECK_FAILED="업데이트 확인 실패 · 인터넷 연결 후 다시 시도하세요.";
    static final String DOWNLOAD_FAILED="다운로드 실패 · 연결을 확인하고 다시 시도하세요.";
    /** HTTP status that stopped the updater (only thrown for HTTPS responses). */
    static final class HttpStatus extends IOException {
        final int code;
        HttpStatus(int code){super("HTTP "+code);this.code=code;}
    }
    /** GitHub answers 403/429 when the unauthenticated updater is rate-limited; that is temporary, not a dead connection. */
    static boolean rateLimited(int code){return code==403||code==429;}
    HttpURLConnection connection(String path)throws IOException{
        HttpURLConnection c=(HttpURLConnection)new URL(path).openConnection();
        c.setConnectTimeout(8000); c.setReadTimeout(18000); c.setUseCaches(false);
        c.setRequestProperty("User-Agent","PadLink-Android");
        c.setInstanceFollowRedirects(true);
        int status;
        try{status=c.getResponseCode();}
        catch(IOException e){c.disconnect();throw e;}
        boolean https="https".equals(c.getURL().getProtocol());
        if(status!=200 || !https){
            c.disconnect();
            if(status>0&&https)throw new HttpStatus(status);
            throw new IOException("HTTP");
        }
        return c;
    }
    int progress=-1;
    String notes="";
    private HttpURLConnection metadata(boolean manual) throws IOException{
        String url=manual?META+"?check="+System.currentTimeMillis():META;
        try{return connection(url);}
        catch(java.net.UnknownHostException | java.net.ConnectException | java.net.SocketTimeoutException first){
            // Android may still be bringing up the network on cold start.
            android.os.SystemClock.sleep(1200);
            return connection(url);
        }
    }
    void check(){check(false);}
    void check(boolean manual){
        if(running||waiting)return;
        running=true;available=false;ready=false;display("최신 버전 확인 중…");
        IO.execute(()->{
            try{
                HttpURLConnection c=metadata(manual);
                ByteArrayOutputStream bytes=new ByteArrayOutputStream();
                try(InputStream in=c.getInputStream()){
                    byte[] buf=new byte[1024];int n;
                    while((n=in.read(buf))!=-1){
                        if(bytes.size()+n>16384)throw new IOException();
                        bytes.write(buf,0,n);
                    }
                }finally{c.disconnect();}
                JSONObject meta=new JSONObject(bytes.toString("UTF-8"));
                if(!home.getPackageName().equals(meta.getString("package")))throw new IOException();
                if(prefs.getBoolean("beta",false)&&meta.has("beta")&&meta.getJSONObject("beta").getLong("versionCode")>meta.getLong("versionCode"))meta=meta.getJSONObject("beta");
                if(!home.getPackageName().equals(meta.getString("package")))throw new IOException();
                notes=meta.optString(Lang.mode(home)==0?"notesKo":"notes","");if(notes.length()>350)notes=notes.substring(0,350);
                long next=meta.getLong("versionCode");
                String name=meta.getString("version");
                if(!name.matches("[0-9]{1,4}([.][0-9]{1,4}){1,2}"))throw new IOException();
                if(next<=home.getPackageManager().getPackageInfo(home.getPackageName(),0).getLongVersionCode()){
                    finish("최신 버전을 사용 중입니다.",false,false);return;
                }
                String hex=meta.getString("sha256");
                if(!hex.matches("[0-9a-f]{64}"))throw new IOException();
                version=name;code=next;hash=hex;
                boolean saved=ApkProvider.file(home).exists() && valid(ApkProvider.file(home));
                finish(saved?"설치 준비 완료 · v"+version:"새 버전 v"+version+"을 설치할 수 있습니다.",true,saved);
            }catch(HttpStatus e){finish(rateLimited(e.code)?RATE_LIMITED:CHECK_FAILED,false,false);}
            catch(Exception e){finish(CHECK_FAILED,false,false);}
        });
    }
    void finish(String text,boolean found,boolean cached){
        home.runOnUiThread(()->{
            progress=-1;running=false;available=found;ready=cached;
            if(!home.isDestroyed())display(text);
        });
    }
    boolean valid(File apk){
        try{
            MessageDigest digest=MessageDigest.getInstance("SHA-256");
            try(InputStream in=new FileInputStream(apk)){
                byte[] b=new byte[32768];int n;
                while((n=in.read(b))!=-1)digest.update(b,0,n);
            }
            StringBuilder out=new StringBuilder();
            for(byte b:digest.digest())out.append(String.format(java.util.Locale.ROOT,"%02x",b&255));
            if(!hash.equals(out.toString()))return false;
            PackageManager pm=home.getPackageManager();
            PackageInfo next=pm.getPackageArchiveInfo(apk.getPath(),PackageManager.GET_SIGNING_CERTIFICATES);
            PackageInfo old=pm.getPackageInfo(home.getPackageName(),PackageManager.GET_SIGNING_CERTIFICATES);
            return next!=null && old.packageName.equals(next.packageName) &&
                next.getLongVersionCode()==code && code>old.getLongVersionCode() &&
                version.equals(next.versionName) && next.signingInfo!=null && old.signingInfo!=null &&
                Arrays.equals(old.signingInfo.getApkContentsSigners(),next.signingInfo.getApkContentsSigners());
        }catch(Exception e){return false;}
    }
    void download(){
        if(running||!available)return;
        running=true;progress=0;display("설치 파일 확인 중…");
        IO.execute(()->{
            File apk=ApkProvider.file(home),tmp=new File(home.getCacheDir(),"incoming.apk");
            try{
                if(!valid(apk)){
                    String url="https://github.com/"+REPO+"/releases/download/v"+version+"/PadLink-"+version+".apk";
                    HttpURLConnection c=connection(url);
                    long len=c.getContentLengthLong(),total=0;
                    try(InputStream in=c.getInputStream();OutputStream file=new FileOutputStream(tmp)){
                        byte[] b=new byte[32768];int n,last=-1;
                        while((n=in.read(b))!=-1){
                            total+=n;if(total>33554432L)throw new IOException();
                            file.write(b,0,n);
                            int p=len>0?(int)(100*total/len):(int)(total/1024);
                            if(p!=last){progress=len>0?Math.min(100,p):-2;display("다운로드 중 · "+p+(len>0?"%":" KB"));last=p;}
                        }
                    }finally{c.disconnect();}
                    display("파일과 앱 서명 검증 중…");
                    if(len>0&&len!=total)throw new IOException();
                    if(!valid(tmp))throw new SecurityException();
                    if(!tmp.renameTo(apk))throw new IOException();
                }
                home.runOnUiThread(()->{
                    progress=-1;running=false;ready=true;
                    if(home.isDestroyed())return;
                    display("설치 준비 완료 · v"+version);
                    if(home.hasWindowFocus())install();
                });
            }catch(SecurityException e){finish("검증 실패 · 설치를 중단했습니다.",true,false);}
            catch(HttpStatus e){finish(rateLimited(e.code)?RATE_LIMITED:DOWNLOAD_FAILED,true,false);}
            catch(Exception e){finish(DOWNLOAD_FAILED,true,false);}
            finally{tmp.delete();}
        });
    }
    void install(){
        try{
            if(!home.getPackageManager().canRequestPackageInstalls()){
                waiting=true;
                home.startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:"+home.getPackageName())));
                return;
            }
            home.startActivity(new Intent(Intent.ACTION_VIEW).setDataAndType(ApkProvider.URI,ApkProvider.MIME)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION));
        }catch(Exception e){waiting=false;display("설치 화면을 열 수 없습니다. PadLink의 앱 설치 권한을 확인하세요.");}
    }
    void resumed(){
        if(!waiting)return;
        waiting=false;
        if(home.getPackageManager().canRequestPackageInstalls())install();
        else display("설치 권한이 필요합니다. 업데이트 버튼을 눌러 다시 시도하세요.");
    }
}
