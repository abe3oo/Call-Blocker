package ir.callshield;

import android.content.*;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.*;
import android.provider.ContactsContract.PhoneLookup;
import android.telecom.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

public class FilterService extends CallScreeningService {
    static SharedPreferences prefs(Context c){ return c.getSharedPreferences("local",0); }
    static boolean permitted(Context c){
        return c.checkSelfPermission(android.Manifest.permission.READ_CONTACTS)==PackageManager.PERMISSION_GRANTED;
    }
    static Set<String> rules(SharedPreferences p){
        return new TreeSet<>(p.getStringSet("rules",Collections.singleton("0942")));
    }
    static synchronized void log(SharedPreferences p,String n,String r){
        String[] old=p.getString("log","").split("\n");
        StringBuilder s=new StringBuilder(System.currentTimeMillis()+"|"+n+"|"+r);
        for(int i=0;i<Math.min(99,old.length);i++) if(!old[i].isEmpty()) s.append("\n").append(old[i]);
        p.edit().putString("log",s.toString()).putInt("count",p.getInt("count",0)+1).apply();
    }
    private boolean saved(String number,CancellationSignal signal){
        Uri u=Uri.withAppendedPath(PhoneLookup.CONTENT_FILTER_URI,Uri.encode(number));
        try(Cursor c=getContentResolver().query(u,new String[]{PhoneLookup._ID},null,null,null,signal)){
            return c==null || c.moveToFirst();
        }
    }
    private void answer(Call.Details d,boolean reject){
        respondToCall(d,new CallResponse.Builder().setDisallowCall(reject).setRejectCall(reject)
            .setSkipNotification(reject).build());
    }
    @Override public void onScreenCall(Call.Details d){
        if(d.getCallDirection()!=Call.Details.DIRECTION_INCOMING) return;
        Uri uri=d.getHandle();
        if(uri==null || !"tel".equals(uri.getScheme())){answer(d,false);return;}
        String raw=uri.getSchemeSpecificPart(), n=Rules.normalize(raw);
        SharedPreferences p=prefs(this);
        String rule=Rules.decision(n,rules(p),p.getBoolean("on",true),false,false);
        if(rule.isEmpty()){answer(d,false);return;}
        // Without READ_CONTACTS Android sends only callers outside the address book.
        if(!permitted(this) || p.getBoolean("contacts",false)){
            answer(d,true);log(p,n,rule);return;
        }
        Handler main=new Handler(Looper.getMainLooper());
        AtomicBoolean done=new AtomicBoolean();
        CancellationSignal signal=new CancellationSignal();
        Runnable timeout=()->{if(done.compareAndSet(false,true)){answer(d,false);signal.cancel();}};
        main.postDelayed(timeout,2500);
        new Thread(()->{
            boolean known=true;
            try {known=saved(raw,signal) || (!n.equals(raw) && saved(n,signal));}
            catch(RuntimeException ignored){known=true;}
            boolean block=!known;
            main.post(()->{
                if(!done.compareAndSet(false,true)) return;
                main.removeCallbacks(timeout);
                answer(d,block);
                if(block) log(p,n,rule);
            });
        }).start();
    }
}
