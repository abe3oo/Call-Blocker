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
    Typeface bodyFont, heading, actionFont;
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
        t.setTypeface(bold?heading:bodyFont);
        l.addView(t,l.getOrientation()==0?new LinearLayout.LayoutParams(0,-2,1):new LinearLayout.LayoutParams(-1,-2));
        return t;
    }
    Button button(LinearLayout l,String s,boolean solid,Runnable action){
        Button b=new Button(this);b.setTypeface(actionFont);b.setText(s);b.setTextSize(14);b.setMinHeight(dp(48));b.setMinimumHeight(dp(48));
        b.setTextColor(solid?0xffffffff:accent);b.setBackground(new android.graphics.drawable.RippleDrawable(
            android.content.res.ColorStateList.valueOf(0x408cddcf),
            shape(solid?0xff087569:0x1900b89c,13),null));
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
    Context dialogContext(){
        return new ContextThemeWrapper(this,bg==0xff0c1929?
            R.style.DialogDark:R.style.DialogLight);
    }
    AlertDialog.Builder dialog(){return new AlertDialog.Builder(dialogContext());}
    String digits(int count){return String.format(new Locale("fa"),"%d",count);}
    LinearLayout column(LinearLayout row){
        LinearLayout c=new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        row.addView(c,new LinearLayout.LayoutParams(0,-2,1));
        return c;
    }
    void icon(LinearLayout row,int res,int color,String title,Runnable action){
        ImageButton b=new ImageButton(this);
        b.setImageResource(res);b.setColorFilter(color);
        b.setContentDescription(title);
        b.setBackground(new android.graphics.drawable.RippleDrawable(
            android.content.res.ColorStateList.valueOf(0x304cafa4),null,shape(Color.WHITE,24)));
        b.setOnClickListener(v->action.run());
        row.addView(b,dp(48),dp(48));
    }
    void ruleText(LinearLayout c,String number,String detail,int color){
        TextView t=label(c,number,18,ink,true);
        t.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        t.setTextDirection(View.TEXT_DIRECTION_LTR);
        t.setGravity(Gravity.RIGHT);
        t.setPadding(0,0,0,0);
        label(c,detail,13,color,false).setPadding(0,dp(2),0,0);
    }
    void empty(String title,String hint){
        LinearLayout l=box(body,false,card,22);
        label(l,title,17,ink,true).setGravity(Gravity.CENTER);
        label(l,hint,14,muted,false).setGravity(Gravity.CENTER);
    }
    @Override public void onCreate(Bundle b){
        super.onCreate(b);
        bodyFont=getResources().getFont(R.font.vazirmatn);
        heading=Typeface.create(bodyFont,700,false);
        actionFont=Typeface.create(bodyFont,600,false);
        p=prefs(this);roles=getSystemService(RoleManager.class);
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
        LinearLayout hero=box(body,false,0,18);
        GradientDrawable panel=new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[]{0xff122941,active&&on?0xff095953:0xff354961});
        panel.setCornerRadius(dp(24));hero.setBackground(panel);
        if(active){
            Switch power=new Switch(this);
            power.setText(on?"فیلتر روشن است":"فیلتر خاموش است");
            power.setTextColor(Color.WHITE);power.setTextSize(19);
            power.setTypeface(heading);power.setMinHeight(dp(48));
            power.setChecked(on);power.setSwitchPadding(dp(6));
            power.setThumbTintList(android.content.res.ColorStateList.valueOf(on?0xff75f4cf:0xffd1dde8));
            power.setTrackTintList(android.content.res.ColorStateList.valueOf(on?0xff158775:0xff63748a));
            power.setOnCheckedChangeListener((v,value)->{p.edit().putBoolean("on",value).apply();render();});
            hero.addView(power,-1,-2);
        }else label(hero,"فعال‌سازی تماس‌بان",20,Color.WHITE,true);
        View divider=new View(this);divider.setBackgroundColor(0x36ffffff);
        LinearLayout.LayoutParams line=new LinearLayout.LayoutParams(-1,dp(1));
        line.setMargins(0,dp(8),0,dp(8));hero.addView(divider,line);
        LinearLayout stats=new LinearLayout(this);stats.setOrientation(LinearLayout.HORIZONTAL);hero.addView(stats,-1,-2);
        LinearLayout calls=column(stats), filters=column(stats);
        label(calls,digits(p.getInt("count",0)),23,0xff93f6da,true);
        label(calls,"تماس ردشده",13,0xffdeedf4,false);
        label(filters,digits(rules(p).size()),23,0xff93f6da,true);
        label(filters,"قانون و استثنا",13,0xffdeedf4,false);
        if(!active){
            label(hero,"در پنجرهٔ اندروید، تماس‌بان را برای شناسایی تماس و هرزنامه انتخاب کنید.",14,0xffd5e4ec,false);
            button(hero,"فعال‌سازی در اندروید",true,()->{
                if(roles==null || !roles.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING)){toast("این گوشی نقش غربالگری تماس را ارائه نمی‌کند.");return;}
                try{startActivityForResult(roles.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING),10);}
                catch(ActivityNotFoundException e){toast("در تنظیمات برنامه‌های پیش‌فرض، شناسایی تماس را بررسی کنید.");}
            });
        }
        LinearLayout nav=box(body,true,card,3);
        String[] names={"قوانین","تاریخچه","تنظیمات"};
        for(int i=0;i<3;i++){int k=i;Button choice=button(nav,names[i],tab==i,()->{tab=k;render();scroll.scrollTo(0,0);});
            choice.setSelected(tab==i);
            if(tab!=i){choice.setBackgroundColor(Color.TRANSPARENT);choice.setTextColor(muted);}}
        if(tab==0)rulesPage();else if(tab==1)history();else settings();
    }
    void settings(){
        LinearLayout l=box(body,false,card,16);
        if(!active)toggle(l,"فیلتر تماس‌های ورودی",p.getBoolean("on",true),v->{p.edit().putBoolean("on",v).apply();render();});
        toggle(l,"اعمال قوانین روی مخاطبین",permitted(this)&&p.getBoolean("contacts",false),v->{
            if(v&&!permitted(this)){
                render();
                dialog().setTitle("دسترسی به مخاطبین").setMessage("اندروید برای بررسی شماره‌های ذخیره‌شده به این مجوز نیاز دارد. فقط مخاطبینی که شماره‌شان با قانون مطابقت دارد مسدود می‌شوند. اطلاعات از گوشی خارج نمی‌شود.")
                .setPositiveButton("ادامه",(d,w)->requestPermissions(new String[]{android.Manifest.permission.READ_CONTACTS},11)).setNegativeButton("انصراف",null).show();
            }else{p.edit().putBoolean("contacts",v).apply();render();}
        });
        label(l,"وقتی این گزینه خاموش است، تماس مخاطبین ذخیره‌شده مجاز است. شماره‌های استثنا همیشه مجازند.",14,muted,false);
        toggle(l,"حالت تاریک",bg==0xff0c1929,v->{p.edit().putBoolean("dark",v).apply();render();});
        label(l,"فقط تماس تلفنی ورودی با شمارهٔ قابل مشاهده بررسی می‌شود. قوانین و ۱۰۰ تماس اخیر ردشده فقط روی همین گوشی ذخیره می‌شوند.",14,muted,false);
        TextView version=label(body,"تماس‌بان  •  نسخهٔ ۱٫۱٫۲",13,muted,false);
        version.setGravity(Gravity.CENTER);
        TextView credit=label(body,"created by @Abe3oo",15,accent,true);
        credit.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        credit.setTextDirection(View.TEXT_DIRECTION_LTR);
        credit.setGravity(Gravity.CENTER);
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
        LinearLayout row=box(body,true,0,0);
        button(row,"＋ افزودن قانون",true,()->edit(null,false));
        button(row,"آزمایش شماره",false,()->edit(null,true));
        Set<String> all=rules(p);
        if(all.isEmpty())empty("هنوز قانونی ندارید","با «افزودن قانون» یک پیش‌شماره یا شمارهٔ کامل ثبت کنید.");
        for(String r:all){
            LinearLayout a=box(body,true,card,10);
            View flag=new View(this);
            flag.setBackground(shape(r.startsWith("!")?0xff30b795:0xff7595ee,4));
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(4),dp(34));
            lp.setMargins(dp(10),0,dp(6),0);a.addView(flag,lp);
            LinearLayout text=column(a);
            ruleText(text,plain(r),kind(r),r.startsWith("!")?accent:muted);
            text.setOnClickListener(v->edit(r,false));
            icon(a,R.drawable.edit,accent,"ویرایش "+plain(r),()->edit(r,false));
            icon(a,R.drawable.trash,bg==0xff0c1929?0xffffa69c:0xffad4149,"حذف "+plain(r),
                ()->dialog().setMessage("قانون "+plain(r)+" حذف شود؟")
                .setPositiveButton("حذف",(d,w)->{Set<String>s=rules(p);s.remove(r);save(s);})
                .setNegativeButton("انصراف",null).show());
        }
    }
    void edit(String old,boolean test){
        LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        panel.setPadding(dp(20),dp(10),dp(20),dp(12));
        EditText field=new EditText(dialogContext());field.setSingleLine();field.setHint(test?"09123456789":"0942");
        field.setTextDirection(View.TEXT_DIRECTION_LTR);field.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL);
        field.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        panel.addView(field,-1,-2);
        RadioGroup group=new RadioGroup(this);panel.addView(group);
        CheckBox contact=new CheckBox(dialogContext());
        if(test){contact.setText("شماره در مخاطبین ذخیره شده است");panel.addView(contact);}
        else{
            String[] options={"پیش‌شماره یا الگو","شمارهٔ کامل","استثنا • همیشه مجاز"};
            for(int i=0;i<3;i++){RadioButton rb=new RadioButton(dialogContext());rb.setId(i+1);rb.setText(options[i]);group.addView(rb);}
            group.check(old==null?1:old.startsWith("=")?2:old.startsWith("!")?3:1);
            if(old!=null)field.setText(plain(old));
            label(panel,"برای هر تعداد رقم از * و برای یک رقم از ? استفاده کنید. مثال: ‎0942* یا ‎*1234",14,muted,false);
        }
        AlertDialog d=dialog().setTitle(test?"شبیه‌سازی تماس":old==null?"قانون جدید":"ویرایش قانون")
          .setView(panel).setNegativeButton("انصراف",null).setPositiveButton(test?"بررسی":"ذخیره",null).show();
        d.getButton(-1).setOnClickListener(v->{
            String n=Rules.normalize(field.getText().toString());int id=group.getCheckedRadioButtonId();
            if((test || id!=1) ? !Rules.number(n) : !Rules.valid(n)){field.setError("شماره یا الگوی معتبر وارد کنید");return;}
            Set<String> s=rules(p);
            if(test){
                String hit=Rules.decision(n,s,p.getBoolean("on",true),contact.isChecked(),permitted(this)&&p.getBoolean("contacts",false));
                dialog().setTitle(hit.isEmpty()?"تماس مجاز است":"تماس رد می‌شود")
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
        if(entries.isEmpty()){empty("تاریخچه خالی است","شماره، زمان و دلیل رد تماس در این بخش نمایش داده می‌شود.");return;}
        button(body,"پاک کردن تاریخچه و شمارنده",false,()->dialog().setMessage("همهٔ سوابق حذف شوند؟")
          .setPositiveButton("پاک کردن",(d,w)->{p.edit().remove("log").remove("count").apply();render();}).setNegativeButton("انصراف",null).show());
        SimpleDateFormat fmt=new SimpleDateFormat("yyyy/MM/dd  HH:mm",Locale.US);
        for(String line:entries.split("\n")){
            String[] f=line.split("\\|");if(f.length!=3)continue;
            LinearLayout a=box(body,false,card,14);
            ruleText(a,f[1],kind(f[2])+"  ‎"+plain(f[2]),accent);
            label(a,fmt.format(new Date(Long.parseLong(f[0]))),13,muted,false).setTextDirection(View.TEXT_DIRECTION_LTR);
        }
    }
}

