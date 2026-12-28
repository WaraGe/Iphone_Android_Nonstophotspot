package com.ukbuild.padlink;

import android.app.AlertDialog;
import android.net.*;
import android.os.*;
import android.view.WindowManager;
import android.widget.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.Arrays;
import org.json.JSONObject;

/** Opt-in, foreground-only status input. No command handling. */
final class PhoneReply {
    private final Home h;
    private volatile ServerSocket listener;
    private volatile int generation;
    private String address="",result="",binding="";
    private long received;
    private TextView label;
    PhoneReply(Home h){this.h=h;}
    static String[] endpoint(Home h){
        if(h.savedHotspot().isEmpty()||!h.savedHotspot().equals(h.currentWifi()))return null;
        ConnectivityManager cm=h.getSystemService(ConnectivityManager.class);
        for(Network net:cm.getAllNetworks()){
            NetworkCapabilities caps=cm.getNetworkCapabilities(net);
            if(caps==null||!caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)||caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN))continue;
            LinkProperties lp=cm.getLinkProperties(net);
            if(lp==null)continue;
            for(LinkAddress l:lp.getLinkAddresses()){
                InetAddress a=l.getAddress();
                if(!(a instanceof Inet4Address)||!a.isSiteLocalAddress())continue;
                for(RouteInfo r:lp.getRoutes()){
                    InetAddress g=r.getGateway();
                    if(r.isDefaultRoute()&&g instanceof Inet4Address&&g.isSiteLocalAddress())return new String[]{a.getHostAddress(),g.getHostAddress(),Long.toString(net.getNetworkHandle())};
                }
            }
        }
        return null;
    }
    void clear(){result="";received=0;}
    void detachLabel(){label=null;}
    void stop(){
        generation++;address="";binding="";clear();
        ServerSocket old=listener;listener=null;
        if(old!=null)try{old.close();}catch(IOException ignored){}
    }
    void refresh(){
        String key=Smart.p(h).getString("replyKey","");
        String[] pair=null;
        try{if(h.resumed&&!key.isEmpty())pair=endpoint(h);}catch(RuntimeException ignored){}
        String next=pair==null?"":Arrays.toString(pair);
        if(!binding.equals(next)){stop();if(pair!=null){binding=next;start(pair,key);}}
        if(label!=null){
            boolean fresh=received!=0&&SystemClock.elapsedRealtime()-received<300000;
            label.setText("iPhone · "+(fresh?result:Lang.t(h,"응답 대기"))+"\n"+(address.isEmpty()?"—":address+":8765"));
        }
    }
    void start(String[] pair,String key){
        int id=++generation;address=pair[0];
        new Thread(()->{
            try(ServerSocket server=new ServerSocket()){
                server.setReuseAddress(true);
                server.bind(new InetSocketAddress(InetAddress.getByName(pair[0]),8765),2);
                server.setSoTimeout(3000);
                if(generation!=id)return;
                listener=server;
                while(id==generation){
                    try(Socket peer=server.accept()){
                        if(!peer.getInetAddress().getHostAddress().equals(pair[1]))continue;
                        peer.setSoTimeout(1700);
                        String report=receive(peer.getInputStream(),key);
                        if(id!=generation)break;
                        h.runOnUiThread(()->{
                            if(id==generation&&h.resumed){
                                refresh();if(id!=generation)return;
                                result=report;received=SystemClock.elapsedRealtime();refresh();
                                h.toast("iPhone · "+report);
                            }
                        });
                        peer.getOutputStream().write("HTTP/1.1 200 OK\r\nContent-Length: 2\r\nConnection: close\r\n\r\nOK".getBytes(StandardCharsets.US_ASCII));
                    }catch(SocketTimeoutException ignored){}catch(Exception bad){if(server.isClosed())break;}
                }
            }catch(Exception ignored){}finally{h.runOnUiThread(()->{if(generation==id)stop();});}
        },"PadLink-status").start();
    }
    static String receive(InputStream in,String key)throws Exception{
        StringBuilder header=new StringBuilder();
        long until=System.nanoTime()+4000000000L;
        int end=0;
        while(end!=0x0d0a0d0a){
            int b=in.read();if(b<0||header.length()>4096||System.nanoTime()>until)throw new IOException();
            header.append((char)b);end=(end<<8)|b;
        }
        String[] lines=header.toString().split("\r\n");
        if(key.length()<32||!lines[0].equals("POST /"+key+" HTTP/1.1"))throw new IOException();
        int length=-1;
        for(int i=1;i<lines.length;i++){
            String line=lines[i];int colon=line.indexOf(':');
            if(colon<1)throw new IOException();
            String name=line.substring(0,colon);
            if(!name.equals(name.trim())||name.equalsIgnoreCase("Transfer-Encoding"))throw new IOException();
            if(name.equalsIgnoreCase("Content-Length")){
                String value=line.substring(colon+1).trim();
                if(length!=-1||!value.matches("[0-9]{1,4}"))throw new IOException();
                length=Integer.parseInt(value);
            }
        }
        if(length<=0||length>1024)throw new IOException();
        byte[] raw=new byte[length];
        for(int i=0;i<length;i++){
            int b=in.read();if(b<0||System.nanoTime()>until)throw new IOException();raw[i]=(byte)b;
        }
        JSONObject o=new JSONObject(new String(raw,StandardCharsets.UTF_8));
        if(!(o.get("battery") instanceof Number))throw new IOException();
        double battery=o.getDouble("battery");
        if(battery!=Math.rint(battery))throw new IOException();
        for(String field:new String[]{"charging","low"})
            if(o.has(field)&&!(o.get(field) instanceof Boolean))throw new IOException();
        if(o.has("result")&&!(o.get("result") instanceof String))throw new IOException();
        int level=o.getInt("battery");
        if(level<0||level>100)throw new IOException();
        String status=o.optString("result","ok");
        if(!status.matches("ok|on|off|error"))throw new IOException();
        return level+"% · "+status+(o.has("charging")?" · ⚡ "+o.getBoolean("charging"):"")+(o.has("low")?" · Low Power "+o.getBoolean("low"):"");
    }
    void panel(){
        LinearLayout c=h.card();
        label=h.text(c,"",16,h.INK,true,0);
        String k=Smart.p(h).getString("replyKey","");
        h.text(c,Lang.t(h,"아이폰 응답은 등록한 핫스팟에서 앱을 열어 둔 동안만 받습니다. 로컬 HTTP 실험 기능입니다."),13,h.MUTED,false,6);
        h.add(c,h.button(Lang.t(h,k.isEmpty()?"응답 수신 켜기":"응답 수신 끄기"),h.INK,0xffe6ecf2,()->{
            stop();received=0;Smart.p(h).edit().putString("replyKey",k.isEmpty()?UUID.randomUUID().toString():"").apply();h.refreshPage();
        }),8);
        if(!k.isEmpty())h.add(c,h.button(Lang.t(h,"단축어 설정"),h.INK,0xffe6ecf2,()->{
            refresh();
            TextView v=new TextView(h);v.setPadding(40,36,40,36);v.setTextIsSelectable(true);
            v.setText("POST  http://"+(address.isEmpty()?"<PadLink IP>":address)+":8765/"+k+"\n\nJSON\n{\"battery\": 75, \"charging\": true, \"low\": false, \"result\": \"ok\"}\n\n"+Lang.t(h,"URL 내용 가져오기에서 예시 숫자를 배터리 잔량 변수로 바꾸세요. 상세 설정은 사용법을 확인하세요."));
            AlertDialog d=new AlertDialog.Builder(h).setView(v).setPositiveButton(android.R.string.ok,null).create();
            d.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);d.show();
        }),8);
        refresh();
    }
}