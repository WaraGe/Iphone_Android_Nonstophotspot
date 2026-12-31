package com.ukbuild.padlink;

/** One press per invocation. Never retry a partial chord automatically. */
final class ShortcutKeys {
    interface Writer { boolean write(byte[] report); }
    interface Pause { void waitMs(int ms); }
    static boolean send(int key,boolean slow,boolean single,Writer out,Pause pause){
        if(key!=30 && key!=31)return false;
        try{
            if(slow){
                if(!out.write(new byte[8]))return false;
                pause.waitMs(650);
            }
            if(single){
                if(!out.write(frame(0,key==30?65:66)))return false;
                pause.waitMs(slow?180:85);
                return out.write(new byte[8]);
            }
            if(slow){
                if(!out.write(frame(1,0)))return false;
                pause.waitMs(80);
            }
            if(!out.write(frame(3,0)))return false;
            pause.waitMs(slow?120:40);
            if(!out.write(frame(3,key)))return false;
            pause.waitMs(slow?180:85);
            if(!out.write(frame(3,0)))return false;
            pause.waitMs(slow?80:35);
            if(slow){
                if(!out.write(frame(1,0)))return false;
                pause.waitMs(60);
            }
            return out.write(new byte[8]);
        }catch(RuntimeException failure){return false;}
        // Both Android callers also release all keys in finally on any failure.
    }
    private static byte[] frame(int modifiers,int key){
        return new byte[]{(byte)modifiers,0,(byte)key,0,0,0,0,0};
    }
}
