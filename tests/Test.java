package ir.callshield;
import java.util.*;
public class Test {
 static int count;
 static void check(boolean ok){count++;if(!ok)throw new AssertionError("case "+count);}
 public static void main(String[] args){
  for(String raw:new String[]{"09421234567","+98 942 123 4567","00989421234567","۰۹۴۲۱۲۳۴۵۶۷","٠٩٤٢١٢٣٤٥٦٧","989421234567"})
   check(Rules.normalize(raw).equals("09421234567"));
  String n="09421234567";
  List<String>s=Arrays.asList("0942");
  check(!Rules.decision(n,s,true,false,false).isEmpty());
  check(Rules.decision(n,s,true,true,false).isEmpty());
  check(!Rules.decision(n,s,true,true,true).isEmpty());
  check(Rules.decision(n,s,false,false,false).isEmpty());
  check(Rules.decision(n,Arrays.asList("0942","!"+n),true,false,false).isEmpty());
  check(Rules.decision("09121234567",s,true,false,false).isEmpty());
  check(Rules.match(n,"0942*"));check(Rules.match(n,"*567"));check(Rules.match(n,"*123*"));
  check(Rules.match(n,"0942????567"));check(!Rules.match(n,"0942???567"));
  check(Rules.match(n,"="+n));check(!Rules.match(n,"=0942"));
  check(!Rules.valid("*"));check(!Rules.number(""));check(!Rules.number(Rules.normalize("private")));
  System.out.println(count+" checks passed");
 }
}
