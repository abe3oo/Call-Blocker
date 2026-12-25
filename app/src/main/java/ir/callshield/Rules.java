package ir.callshield;

public final class Rules {
    static String normalize(String s) {
        if(s==null) return "";
        StringBuilder out=new StringBuilder();
        for(char c:s.toCharArray()){
            int d=Character.digit(c,10);
            if(d>=0) out.append(d);
            else if("*?".indexOf(c)>=0 || c=='+' && out.length()==0) out.append(c);
            else if(" -().".indexOf(c)<0 && !Character.isSpaceChar(c)) return "";
        }
        String v=out.toString();
        if(v.startsWith("0098")) v=v.substring(4);
        else if(v.startsWith("+98")) v=v.substring(3);
        else if(v.startsWith("98") && v.length()==12) v=v.substring(2);
        else return v;
        return v.startsWith("0")?v:"0"+v;
    }
    static boolean number(String n){return n.matches("[+]?[0-9]{3,15}");}
    static boolean valid(String p){
        return p.matches("[+]?[0-9*?]{2,20}") && p.replaceAll("[^0-9]","").length()>=2;
    }
    // A plain rule matches a prefix. '=' requires a complete number.
    static boolean match(String n,String rule){
        if(rule.startsWith("=")) return n.equals(rule.substring(1));
        if(!rule.contains("*") && !rule.contains("?")) return n.startsWith(rule);
        int i=0,j=0,star=-1,mark=0;
        while(i<n.length()){
            if(j<rule.length() && (rule.charAt(j)=='?' || rule.charAt(j)==n.charAt(i))){i++;j++;}
            else if(j<rule.length() && rule.charAt(j)=='*'){star=j++;mark=i;}
            else if(star>=0){j=star+1;i=++mark;}
            else return false;
        }
        while(j<rule.length() && rule.charAt(j)=='*')j++;
        return j==rule.length();
    }
    static String decision(String n,Iterable<String> rules,boolean on,boolean contact,boolean include){
        if(!on || !number(n) || contact && !include) return "";
        String hit="";
        for(String r:rules){
            if(r.equals("!"+n)) return "";
            if(!r.startsWith("!") && match(n,r) && r.length()>hit.length()) hit=r;
        }
        return hit;
    }
}
