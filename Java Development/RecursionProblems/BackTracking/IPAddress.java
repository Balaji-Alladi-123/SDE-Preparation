package RecursionProblems.BackTracking;

import java.util.ArrayList;
import java.util.List;

public class IPAddress {
    public static void main(String[] args) {
        restoreIpAddresses("25525511135");
    }

    public static List<String> restoreIpAddresses(String s) {
        List<String> ans = new ArrayList<>();
        backTrack(0,ans,new ArrayList<>(),s);
        return ans;
    }
    public  static void backTrack(int idx, List<String> ans, List<String> curr,String s){
        if(curr.size() == 4){
            if(idx == s.length()){
                ans.add(String.join(".",curr));
            }
            return;
        }
        for(int len=1;len<=3;len++){
            if(idx + len > s.length()) break;
            String part = s.substring(idx,idx+len);
            if(part.length() > 1 && part.charAt(0) == '0') continue;
            if(Integer.parseInt(part) > 255) continue;

            curr.add(part);
            backTrack(idx+len,ans,curr,s);
            curr.remove(curr.size()-1);
        }
    }
}
