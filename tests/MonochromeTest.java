package com.ukbuild.padlink;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.charset.StandardCharsets;
import java.util.regex.*;

/** Keep opaque and translucent UI tints neutral, including the shader fallback. */
public final class MonochromeTest {
    public static void main(String[] args) throws Exception {
        Pattern literal=Pattern.compile("(?i)\\b0x[0-9a-f]{2}([0-9a-f]{2})([0-9a-f]{2})([0-9a-f]{2})\\b");
        for(String name:new String[]{"Home.java","GlassBar.java","Dashboard.java"}){
            for(String line:Files.readAllLines(Paths.get(args[0],name),StandardCharsets.UTF_8)){
                Matcher color=literal.matcher(line);
                while(color.find()){
                    // TrueType, OpenType and Apple TrueType file signatures are not colors.
                    if(line.contains("header!=") && color.group().matches("0x(00010000|4f54544f|74727565)"))continue;
                    if(!color.group(1).equalsIgnoreCase(color.group(2))||!color.group(2).equalsIgnoreCase(color.group(3)))
                        throw new AssertionError(name+" contains a non-neutral tint: "+color.group());
                }
            }
        }
        System.out.println("MonochromeTest: checked dashboard, navigation and home colors");
    }
}
