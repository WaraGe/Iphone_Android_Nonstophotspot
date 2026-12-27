package com.ukbuild.padlink;

public final class AutomationTest {
    static int count;
    static void check(boolean valid){
        if(!valid)throw new AssertionError("Case "+count);
        count++;
    }
    public static void main(String[] args){
        check(Rules.blockPower(true,20,false,true));
        check(!Rules.blockPower(true,21,false,false));
        check(!Rules.blockPower(true,-1,false,false));
        check(Rules.blockPower(false,85,true,false));
        check(!Rules.blockPower(false,1,true,true));
        check(!Rules.blockPower(false,10,false,false));
        check(Usage.slot(19).equals(Usage.slot(26)));
        check(!Usage.slot(19).equals(Usage.slot(25)));
        check(!Usage.newWindow(false,1,30000,2,3,4,5));
        check(Usage.newWindow(true,1,30000,2,3,4,5));
        check(Usage.newWindow(false,1,96000,2,3,4,5));
        check(Usage.newWindow(false,1,-1,2,3,4,5));
        check(Usage.newWindow(false,1,1000,10,3,4,5));
        check(Usage.newWindow(false,1,1000,2,13,4,5));
        check(Planner.ints.length==Planner.lo.length&&Planner.ints.length==Planner.hi.length);
        System.out.println("AutomationTest: "+count+" checks passed");
    }
}
