package ir.callshield;
import android.app.*;
import android.app.role.RoleManager;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.util.*;
import java.text.SimpleDateFormat;
import static ir.callshield.FilterService.*;

public class MainActivity extends Activity {
    SharedPreferences p;
    RoleManager roles;
    LinearLayout body;
    ScrollView scroll;
    int tab,ink,muted,card,bg,accent;
    boolean active;
    int dp(int x){return Math.round(x*getResources().getDisplayMetrics().density);}
    GradientDrawable shape(int color,int radius){
        GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(dp(radius));return g;
    }
    LinearLayout box(LinearLayout parent,boolean row,int fill,int space){
        LinearLayout l=new LinearLayout(this);
        l.setOrientation(row?0:1); l.setGravity(Gravity.CENTER_VERTICAL);
        if(fill!=0) l.setBackground(shape(fill,20));
        int d=dp(space); l.setPadding(d,d,d,d);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(10);
        parent.addView(l,lp);return l;
    }
    TextView label(LinearLayout l,String text,int size,int color,boolean bold){
        TextView t=new TextView(this);t.setText(text);t.setTextSize(size);t.setTextColor(color);
        t.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);t.setPadding(0,dp(4),0,dp(5));
        if(bold)t.setTypeface(Typeface.DEFAULT_BOLD);
        l.addView(t,l.getOrientation()==0?new LinearLayout.LayoutParams(0,-2,1):new LinearLayout.LayoutParams(-1,-2));
        return t;
    }
    Button button(LinearLayout l,String s,boolean solid,Runnable action){
        Button b=new Button(this);b.setText(s);b.setTextSize(14);b.setMinHeight(dp(48));b.setMinimumHeight(dp(48));
        b.setTextColor(solid?0xffffffff:accent);b.setBackground(shape(solid?0xff087769:0x1600b89c,14));
        b.setPadding(dp(6),dp(6),dp(6),dp(6));b.setOnClickListener(v->action.run());
        LinearLayout.LayoutParams lp=l.getOrientation()==0?new LinearLayout.LayoutParams(0,-2,1):new LinearLayout.LayoutParams(-1,-2);
        lp.setMargins(dp(2),dp(4),dp(2),dp(4));l.addView(b,lp);return b;
    }
    void toggle(LinearLayout l,String name,boolean value,java.util.function.Consumer<Boolean> action){
        Switch sw=new Switch(this);sw.setText(name);sw.setTextColor(ink);sw.setTextSize(15);
        sw.setMinHeight(dp(54));sw.setChecked(value);sw.setSwitchPadding(dp(10));
        sw.setOnCheckedChangeListener((v,on)->action.accept(on));l.addView(sw,-1,-2);
    }
    void toast(String msg){Toast.makeText(this,msg,Toast.LENGTH_LONG).show();}
    @Override public void onCreate(Bundle b){
        super.onCreate(b);p=prefs(this);roles=getSystemService(RoleManager.class);
        tab=b==null?0:b.getInt("tab");
        scroll=new ScrollView(this);scroll.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        scroll.setFitsSystemWindows(true);scroll.setClipToPadding(false);
        body=new LinearLayout(this);body.setOrientation(1);body.setPadding(dp(16),dp(18),dp(16),dp(32));
        scroll.addView(body);setContentView(scroll);
    }
    @Override protected void onSaveInstanceState(Bundle b){super.onSaveInstanceState(b);b.putInt("tab",tab);}
    private final SharedPreferences.OnSharedPreferenceChangeListener listener=(prefs,key)->{if("log".equals(key))scroll.post(this::render);};
    @Override protected void onResume(){super.onResume();p.registerOnSharedPreferenceChangeListener(listener);render();}
    @Override protected void onPause(){p.unregisterOnSharedPreferenceChangeListener(listener);super.onPause();}
    void render(){
        boolean dark=p.getBoolean("dark",(getResources().getConfiguration().uiMode&48)==32);
        bg=dark?0xff0c1929:0xffedf3f5; card=dark?0xff192c40:0xffffffff;
        ink=dark?0xfff0f7ff:0xff132c42; muted=dark?0xffaec2d4:0xff526879;
        accent=dark?0xff64e2c6:0xff006857;
        scroll.setBackgroundColor(bg);
        scroll.setSystemUiVisibility(dark?0:View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        getWindow().setStatusBarColor(bg);getWindow().setNavigationBarColor(bg);
        body.removeAllViews();
        LinearLayout head=box(body,true,0,0);
        ImageView icon=new ImageView(this);icon.setImageResource(R.drawable.shield);head.addView(icon,dp(42),dp(42));
        label(head,"  تماس‌بان",24,ink,true);
        active=roles!=null && roles.isRoleHeld(RoleManager.ROLE_CALL_SCREENING);
        boolean on=p.getBoolean("on",true);
        LinearLayout hero=box(body,false,0xff10354a,18);
        label(hero,!active?"نیاز به فعال‌سازی":on?"فیلتر تماس روشن است":"فیلتر تماس خاموش است",20,0xff76ebd1,true);
        label(hero,"تماس‌های ردشده  •  "+p.getInt("count",0),15,Color.WHITE,false);
        if(!active){
            label(hero,"در پنجرهٔ اندروید، تماس‌بان را برای شناسایی تماس و هرزنامه انتخاب کنید.",14,0xffd5e4ec,false);
            button(hero,"فعال‌سازی در اندروید",true,()->{
                if(roles==null || !roles.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING)){toast("این گوشی نقش غربالگری تماس را ارائه نمی‌کند.");return;}
                try{startActivityForResult(roles.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING),10);}
                catch(ActivityNotFoundException e){toast("در تنظیمات برنامه‌های پیش‌فرض، شناسایی تماس را بررسی کنید.");}
            });
        }
        LinearLayout nav=box(body,true,0,0);
        String[] names={"قوانین","تاریخچه","تنظیمات"};
        for(int i=0;i<3;i++){int k=i;button(nav,names[i],tab==i,()->{tab=k;render();scroll.scrollTo(0,0);});}
        if(tab==0)rulesPage();else if(tab==1)history();else settings();
    }
    void settings(){
        LinearLayout l=box(body,false,card,16);
        toggle(l,"فیلتر تماس‌های ورودی",p.getBoolean("on",true),v->{p.edit().putBoolean("on",v).apply();render();});
        toggle(l,"اعمال قوانین روی مخاطبین",permitted(this)&&p.getBoolean("contacts",false),v->{
            if(v&&!permitted(this)){
                render();
                new AlertDialog.Builder(this).setTitle("دسترسی به مخاطبین").setMessage("اندروید برای بررسی شماره‌های ذخیره‌شده به این مجوز نیاز دارد. فقط مخاطبینی که شماره‌شان با قانون مطابقت دارد مسدود می‌شوند. اطلاعات از گوشی خارج نمی‌شود.")
                .setPositiveButton("ادامه",(d,w)->requestPermissions(new String[]{android.Manifest.permission.READ_CONTACTS},11)).setNegativeButton("انصراف",null).show();
            }else{p.edit().putBoolean("contacts",v).apply();render();}
        });
        label(l,"وقتی این گزینه خاموش است، تماس مخاطبین ذخیره‌شده مجاز است. شماره‌های استثنا همیشه مجازند.",14,muted,false);
        toggle(l,"حالت تاریک",bg==0xff0c1929,v->{p.edit().putBoolean("dark",v).apply();render();});
        label(l,"فقط تماس تلفنی ورودی با شمارهٔ قابل مشاهده بررسی می‌شود. قوانین و ۱۰۰ تماس اخیر ردشده فقط روی همین گوشی ذخیره می‌شوند.",14,muted,false);
    }
    @Override public void onRequestPermissionsResult(int code,String[] names,int[] results){
        super.onRequestPermissionsResult(code,names,results);
        if(code==11){boolean ok=permitted(this);p.edit().putBoolean("contacts",ok).apply();
          if(!ok)toast("مجوز داده نشد. در تنظیمات گوشی، مجوز مخاطبین تماس‌بان را بررسی کنید.");render();}
    }
    String kind(String r){return r.startsWith("!")?"استثنا":r.startsWith("=")?"شماره کامل":r.contains("*")||r.contains("?")?"الگو":"پیش‌شماره";}
    String plain(String r){return r.replaceFirst("^[!=]","");}
    void save(Set<String> s){p.edit().putStringSet("rules",s).apply();render();}
    void rulesPage(){
        LinearLayout l=box(body,false,card,14);
        label(l,"قوانین تماس",19,ink,true);
        label(l,"برای رد تماس، پیش‌شماره یا شمارهٔ کامل را اضافه کنید. استثناها همیشه مجازند.",14,muted,false);
        LinearLayout row=box(l,true,0,0);
        button(row,"＋ افزودن قانون",true,()->edit(null,false));button(row,"آزمایش شماره",false,()->edit(null,true));
        Set<String> all=rules(p);
        if(all.isEmpty())label(body,"هنوز قانونی ثبت نشده است.",15,muted,false);
        for(String r:all){
            LinearLayout a=box(body,false,card,14);
            LinearLayout h=box(a,true,0,0);
            label(h,kind(r),14,accent,true);
            TextView t=label(h,plain(r),19,ink,true);t.setTextDirection(View.TEXT_DIRECTION_LTR);t.setGravity(Gravity.LEFT);
            LinearLayout b=box(a,true,0,0);
            button(b,"ویرایش",false,()->edit(r,false));
            button(b,"حذف",false,()->new AlertDialog.Builder(this).setMessage("قانون "+plain(r)+" حذف شود؟")
              .setPositiveButton("حذف",(d,w)->{Set<String>s=rules(p);s.remove(r);save(s);}).setNegativeButton("انصراف",null).show()).setTextColor(bg==0xff0c1929?0xffffa69c:0xffae302b);
        }
    }
    void edit(String old,boolean test){
        LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        panel.setPadding(dp(20),dp(10),dp(20),dp(12));
        EditText field=new EditText(this);field.setSingleLine();field.setHint(test?"09123456789":"0942");
        field.setTextDirection(View.TEXT_DIRECTION_LTR);field.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL);
        field.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        panel.addView(field,-1,-2);
        RadioGroup group=new RadioGroup(this);panel.addView(group);
        CheckBox contact=new CheckBox(this);
        if(test){contact.setText("شماره در مخاطبین ذخیره شده است");panel.addView(contact);}
        else{
            String[] options={"پیش‌شماره یا الگو","شمارهٔ کامل","استثنا • همیشه مجاز"};
            for(int i=0;i<3;i++){RadioButton rb=new RadioButton(this);rb.setId(i+1);rb.setText(options[i]);group.addView(rb);}
            group.check(old==null?1:old.startsWith("=")?2:old.startsWith("!")?3:1);
            if(old!=null)field.setText(plain(old));
            label(panel,"برای هر تعداد رقم از * و برای یک رقم از ? استفاده کنید. مثال: ‎0942* یا ‎*1234",14,0xffb7d5da,false);
        }
        AlertDialog d=new AlertDialog.Builder(this).setTitle(test?"شبیه‌سازی تماس":old==null?"قانون جدید":"ویرایش قانون")
          .setView(panel).setNegativeButton("انصراف",null).setPositiveButton(test?"بررسی":"ذخیره",null).show();
        d.getButton(-1).setOnClickListener(v->{
            String n=Rules.normalize(field.getText().toString());int id=group.getCheckedRadioButtonId();
            if((test || id!=1) ? !Rules.number(n) : !Rules.valid(n)){field.setError("شماره یا الگوی معتبر وارد کنید");return;}
            Set<String> s=rules(p);
            if(test){
                String hit=Rules.decision(n,s,p.getBoolean("on",true),contact.isChecked(),permitted(this)&&p.getBoolean("contacts",false));
                new AlertDialog.Builder(this).setTitle(hit.isEmpty()?"تماس مجاز است":"تماس رد می‌شود")
                  .setMessage((hit.isEmpty()?"":kind(hit)+"  "+plain(hit)+"\n")+(active?"نتیجه بر اساس تنظیمات فعلی است.":"این فقط شبیه‌سازی است. ابتدا تماس‌بان را در اندروید فعال کنید.")).setPositiveButton("باشه",null).show();return;
            }
            String r=(id==2?"=":id==3?"!":"")+n;
            if(old!=null)s.remove(old);
            if(!s.add(r)){field.setError("این قانون قبلاً ثبت شده");return;}
            save(s);d.dismiss();
        });
    }
    void history(){
        String entries=p.getString("log","");
        if(entries.isEmpty()){label(body,"هنوز تماسی رد نشده است.",16,muted,false);return;}
        button(body,"پاک کردن تاریخچه و شمارنده",false,()->new AlertDialog.Builder(this).setMessage("همهٔ سوابق حذف شوند؟")
          .setPositiveButton("پاک کردن",(d,w)->{p.edit().remove("log").remove("count").apply();render();}).setNegativeButton("انصراف",null).show());
        SimpleDateFormat fmt=new SimpleDateFormat("yyyy/MM/dd  HH:mm",Locale.US);
        for(String line:entries.split("\n")){
            String[] f=line.split("\\|");if(f.length!=3)continue;
            LinearLayout a=box(body,false,card,14);
            label(a,f[1],19,ink,true).setTextDirection(View.TEXT_DIRECTION_LTR);
            label(a,fmt.format(new Date(Long.parseLong(f[0])))+"   •   "+kind(f[2])+"  "+plain(f[2]),14,muted,false);
        }
    }
}

