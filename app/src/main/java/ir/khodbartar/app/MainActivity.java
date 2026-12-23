package ir.khodbartar.app;
import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.util.*;

public class MainActivity extends Activity {
 int ink=Color.rgb(28,48,44), green=Color.rgb(28,91,73), gold=Color.rgb(151,105,38), paper=Color.rgb(247,247,241);
 LinearLayout root; SharedPreferences db;
 public void onCreate(Bundle b){super.onCreate(b);db=getSharedPreferences("khodbartar",0);getWindow().setStatusBarColor(green);getWindow().setNavigationBarColor(ink);home();}
 GradientDrawable bg(int c,int r){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(r);return d;}
 TextView txt(String s,int z,int c,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(z);t.setTextColor(c);t.setGravity(Gravity.RIGHT);t.setTextDirection(View.TEXT_DIRECTION_RTL);t.setTypeface(Typeface.create("sans-serif",bold?1:0));t.setLineSpacing(5,1);return t;}
 void base(String title){ScrollView sc=new ScrollView(this);sc.setFillViewport(true);root=new LinearLayout(this);root.setOrientation(1);root.setPadding(22,24,22,28);root.setBackgroundColor(paper);root.setLayoutDirection(1);sc.addView(root);setContentView(sc);TextView h=txt(title,25,ink,true);h.setGravity(17);root.addView(h);}
 void gap(int h){root.addView(new View(this),new LinearLayout.LayoutParams(1,h));}
 void para(String s){root.addView(txt(s,15,ink,false));gap(12);}
 void card(String title,String sub,int color,Runnable click){LinearLayout box=new LinearLayout(this);box.setOrientation(1);box.setPadding(18,18,18,18);box.setBackground(bg(-1,22));box.setElevation(3);box.addView(txt(title,18,color,true));TextView t=txt(sub,14,Color.DKGRAY,false);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=7;box.addView(t,p);p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=13;root.addView(box,p);box.setOnClickListener(v->click.run());}
 void btn(String s,Runnable r){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTextColor(-1);b.setBackground(bg(green,18));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=7;root.addView(b,p);b.setOnClickListener(v->r.run());}
 JSONArray arr(String k){try{return new JSONArray(db.getString(k,"[]"));}catch(Exception e){return new JSONArray();}}
 void save(String k,JSONArray a){db.edit().putString(k,a.toString()).apply();}
 String date(){
 Calendar c=Calendar.getInstance();
 int[] j=gregorianToJalali(c.get(Calendar.YEAR),c.get(Calendar.MONTH)+1,c.get(Calendar.DAY_OF_MONTH));
 return j[0]+"/"+String.format(Locale.US,"%02d",j[1])+"/"+String.format(Locale.US,"%02d",j[2]);
}
 int[] gregorianToJalali(int gy,int gm,int gd){
 int[] gdm={0,31,((gy%4==0&&gy%100!=0)||gy%400==0)?29:28,31,30,31,30,31,31,30,31,30,31};
 int gy2=gm>2?gy+1:gy;
 int days=355666+365*gy+(gy2+3)/4-(gy2+99)/100+(gy2+399)/400+gd;
 for(int i=1;i<gm;i++) days+=gdm[i];
 int jy=-1595;
 jy+=33*(days/12053); days%=12053;
 jy+=4*(days/1461); days%=1461;
 if(days>365){jy+=(days-1)/365;days=(days-1)%365;}
 int jm,jd;
 if(days<186){jm=1+days/31;jd=1+days%31;}
 else{jm=7+(days-186)/30;jd=1+(days-186)%30;}
 return new int[]{jy,jm,jd};
 }
 EditText edit(String hint,String value,int lines){EditText e=new EditText(this);e.setHint(hint);e.setText(value);e.setMinLines(lines);e.setGravity(Gravity.TOP|Gravity.RIGHT);e.setTextDirection(View.TEXT_DIRECTION_RTL);e.setPadding(18,12,18,12);e.setBackground(bg(Color.WHITE,14));return e;}
 void home(){base("خودِ برتر");gap(12);TextView s=txt("از شناخت خویش تا ساختن خویش",17,green,true);s.setGravity(17);root.addView(s);gap(10);para("همراهی برای شناخت بهتر خود، انتخاب آگاهانه و رشد قدم‌به‌قدم.");card("۱. محاسبه نفس و خودسازی","آینه روزانه، شناخت عادت‌ها و تصمیم‌های بهتر",green,()->lessonList("self_accountability"));card("۲. خودشناسی و شکوفایی استعدادها","شناخت علاقه‌ها، توانایی‌ها، تفکر و خلاقیت",gold,()->lessonList("discover_strengths"));card("داستان‌های کوتاه","روایت‌های ساده برای فکرکردن و یادگیری",gold,this::stories);card("چالش هفت‌روزه","تمرین‌های کوتاه برای ساختن عادت‌های خوب",green,this::challenge);card("باشگاه بازی و آزمون","تمرین حافظه، دقت و دانسته‌های کاربردی",gold,this::games);card("مرکز رشد من","دفتر تجربه‌ها، هدف‌ها و پیگیری پیشرفت",ink,this::growth);card("۴. تولید اثر","تبدیل آموخته‌ها و توانایی‌ها به پروژه و دستاورد مفید",gold,this::production);card("شناسنامه و تقدیم اثر","نام تولیدکننده، تاریخ آغاز و تقدیم‌نامه",green,this::dedication);}

 JSONObject assetObject(String name){try{java.io.InputStream in=getAssets().open(name);java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream();byte[] b=new byte[4096];int n;while((n=in.read(b))>0)out.write(b,0,n);in.close();return new JSONObject(out.toString("UTF-8"));}catch(Exception e){return new JSONObject();}}
 JSONArray assetArray(String name){try{java.io.InputStream in=getAssets().open(name);java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream();byte[] b=new byte[4096];int n;while((n=in.read(b))>0)out.write(b,0,n);in.close();return new JSONArray(out.toString("UTF-8"));}catch(Exception e){return new JSONArray();}}
 JSONObject findPath(String id){JSONArray p=assetObject("lessons.json").optJSONArray("paths");if(p!=null)for(int i=0;i<p.length();i++){JSONObject x=p.optJSONObject(i);if(x!=null&&id.equals(x.optString("id")))return x;}return new JSONObject();}
 String lessonPathId(JSONObject lesson){JSONArray paths=assetObject("lessons.json").optJSONArray("paths");if(paths!=null)for(int i=0;i<paths.length();i++){JSONObject path=paths.optJSONObject(i);JSONArray ls=path==null?null:path.optJSONArray("lessons");if(ls==null)continue;for(int j=0;j<ls.length();j++){JSONObject item=ls.optJSONObject(j);if(item!=null&&item.optString("id").equals(lesson.optString("id")))return path.optString("id");}}return "self_accountability";}
 void lessonList(String id){JSONObject path=findPath(id);base(path.optString("title","درس‌ها"));gap(8);para("«"+path.optString("hadith","")+"»");JSONArray ls=path.optJSONArray("lessons");if(ls!=null)for(int i=0;i<ls.length();i++){JSONObject l=ls.optJSONObject(i);if(l==null)continue;final JSONObject lesson=l;boolean completed=db.getBoolean("lesson_done_"+l.optString("id"),false);card((i+1)+". "+l.optString("title"),(completed?"✓ آموخته‌شده • ":"در انتظار مطالعه • ")+l.optString("goal"),completed?gold:green,()->lessonDetail(lesson));}btn("بازگشت",this::home);}
 void lessonDetail(JSONObject l){base(l.optString("title","درس"));gap(8);para("هدف درس: "+l.optString("goal"));para(l.optString("body"));JSONArray steps=l.optJSONArray("steps");if(steps!=null){para("تمرین‌های پیشنهادی:");for(int i=0;i<steps.length();i++)para("• "+steps.optString(i));}para("پرسش برای فکرکردن: "+l.optString("exercise"));boolean lessonDone=db.getBoolean("lesson_done_"+l.optString("id"),false);btn(lessonDone?"✓ این درس در مسیر پیشرفت ثبت شده است":"ثبت آموخته‌شدن این درس",()->{db.edit().putBoolean("lesson_done_"+l.optString("id"),true).apply();Toast.makeText(this,"پیشرفت این درس ثبت شد.",Toast.LENGTH_SHORT).show();lessonList(lessonPathId(l)");});btn("ثبت در دفتر تجربه‌ها",()->{EditText e=edit("پاسخ یا تجربه خود را بنویسید","",4);new AlertDialog.Builder(this).setTitle("تمرین درس").setView(e).setNegativeButton("انصراف",null).setPositiveButton("ذخیره",(d,w)->{JSONArray a=arr("notes");JSONObject n=new JSONObject();try{n.put("title","تمرین: "+l.optString("title"));n.put("body",e.getText().toString());n.put("date",date());a.put(n);save("notes",a);}catch(Exception x){}new AlertDialog.Builder(this).setMessage("تمرین در دفتر تجربه‌ها ذخیره شد.").setPositiveButton("ادامه",(x,y)->growth()).show();}).show();});btn("بازگشت به درس‌ها",()->lessonList(lessonPathId(l)"));}
 void stories(){base("داستان‌های کوتاه");gap(8);JSONArray a=assetArray("stories.json");for(int i=0;i<a.length();i++){JSONObject s=a.optJSONObject(i);if(s==null)continue;final JSONObject story=s;card((i+1)+". "+s.optString("title"),"برای خواندن و اندیشیدن",gold,()->storyDetail(story));}btn("بازگشت",this::home);}
 void storyDetail(JSONObject s){base(s.optString("title","داستان"));gap(8);para(s.optString("text"));para("پیام داستان: "+s.optString("lesson"));para("پرسش: "+s.optString("question"));btn("ثبت برداشت من",()->{EditText e=edit("برداشت خود را بنویسید","",4);new AlertDialog.Builder(this).setTitle("یادداشت داستان").setView(e).setNegativeButton("انصراف",null).setPositiveButton("ذخیره",(d,w)->{JSONArray a=arr("notes");JSONObject n=new JSONObject();try{n.put("title","برداشت از داستان: "+s.optString("title"));n.put("body",e.getText().toString());n.put("date",date());a.put(n);save("notes",a);}catch(Exception x){}growth();}).show();});btn("بازگشت به داستان‌ها",this::stories);}
 void challenge(){JSONObject ch=assetObject("challenge_7_days.json");base(ch.optString("title","چالش هفت‌روزه"));gap(8);para(ch.optString("description",""));JSONArray days=ch.optJSONArray("days");if(days!=null)for(int i=0;i<days.length();i++){JSONObject d=days.optJSONObject(i);if(d==null)continue;final int day=i;boolean done=db.getBoolean("challenge_day_"+i,false);LinearLayout row=new LinearLayout(this);row.setPadding(14,12,14,12);row.setOrientation(1);row.setBackground(bg(Color.WHITE,16));TextView t=txt("روز "+(i+1)+"؛ "+d.optString("title"),17,green,true);row.addView(t);row.addView(txt(d.optString("task"),14,ink,false));CheckBox cb=new CheckBox(this);cb.setText("این تمرین را انجام دادم");cb.setTextColor(ink);cb.setChecked(done);cb.setOnCheckedChangeListener((v,checked)->db.edit().putBoolean("challenge_day_"+day,checked).apply());row.addView(cb);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=12;root.addView(row,p);}btn("بازگشت",this::home);}


 void games(){
  base("باشگاه بازی و آزمون");gap(8);
  para("بازی‌ها برای تمرین ذهن و یادگیری‌اند؛ نتیجه هر مرحله فقط بازخوردی برای تمرین است، نه سنجش ارزش یا توانایی ثابت تو.");
  card("بازی حافظه؛ به‌خاطر بسپار","چند واژه را ببین و سپس آن‌ها را به یاد بیاور.",green,this::memoryGame);
  card("چالش محاسبه ذهنی","چند مسئله ساده را بدون عجله حل کن.",gold,this::mathGame);
  card("آزمون دانسته‌های خودسازی","پرسش‌هایی درباره مسئولیت‌پذیری، هدف‌گذاری و یادگیری.",green,this::knowledgeQuiz);
  btn("بازگشت به صفحه اصلی",this::home);
 }
 void memoryGame(){
  final String[] bank={"باران","کتاب","پنجره","بهار","چراغ","دریا","پرنده","مداد","باغ","ستاره","کوه","آینه"};
  final String[] levels=new String[10];for(int i=0;i<10;i++)levels[i]=(i+3)+" واژه";
  new AlertDialog.Builder(this).setTitle("انتخاب تعداد واژه‌ها").setItems(levels,(dialog,which)->{
   final int wordCount=which+3;
   final String[] times={"۵ ثانیه","۱۰ ثانیه","۱۵ ثانیه"};
   final int[] seconds={5,10,15};
   new AlertDialog.Builder(this).setTitle("مدت نمایش واژه‌ها").setItems(times,(d,t)->{
    java.util.ArrayList<String> pool=new java.util.ArrayList<>();for(String word:bank)pool.add(word);
    java.util.Collections.shuffle(pool,new Random());
    final String[] chosen=new String[wordCount];StringBuilder shown=new StringBuilder();
    for(int i=0;i<wordCount;i++){chosen[i]=pool.get(i);if(i>0)shown.append("   •   ");shown.append(chosen[i]);}
    final TextView display=txt(shown.toString(),20,ink,true);display.setGravity(Gravity.CENTER);display.setPadding(18,24,18,24);
    final AlertDialog memorizing=new AlertDialog.Builder(this).setTitle("به خاطر بسپار").setView(display).setCancelable(false).setNegativeButton("پایان نمایش",null).create();
    memorizing.setOnShowListener(v->{
     memorizing.getButton(AlertDialog.BUTTON_NEGATIVE).setOnClickListener(view->memorizing.dismiss());
     new android.os.CountDownTimer(seconds[t]*1000L,1000L){
      public void onTick(long millis){display.setText(shown.toString()+"\n\nزمان باقی‌مانده: "+((millis+999)/1000)+" ثانیه");}
      public void onFinish(){memorizing.dismiss();}
     }.start();
    });
    memorizing.setOnDismissListener(v->{
     EditText answer=edit("واژه‌ها را با فاصله یا ویرگول جدا کن","",3);
     new AlertDialog.Builder(this).setTitle("یادآوری "+wordCount+" واژه").setMessage("هر تعداد واژه که به یاد داری بنویس؛ ترتیب مهم نیست.").setView(answer).setNegativeButton("انصراف",(x,y)->games()).setPositiveButton("بررسی",(x,y)->{
      String input=answer.getText().toString().trim();int count=0;
      for(String word:chosen)if(input.contains(word))count++;
      StringBuilder all=new StringBuilder();for(int i=0;i<chosen.length;i++){if(i>0)all.append("، ");all.append(chosen[i]);}
      String result="از "+wordCount+" واژه، "+count+" واژه را به یاد آوردی.\nواژه‌ها: "+all+"\nاین تمرین فقط برای تقویت یادآوری است؛ می‌توانی سطح دیگری را انتخاب کنی.";
      db.edit().putString("last_memory_result",result).apply();
      new AlertDialog.Builder(this).setTitle("نتیجه تمرین").setMessage(result).setPositiveButton("تمرین دوباره",(u,v2)->memoryGame()).setNegativeButton("پایان",(u,v2)->games()).show();
     }).show();
    });
    memorizing.show();
   }).setNegativeButton("بازگشت",(d,t)->memoryGame()).show();
  }).setNegativeButton("بازگشت",(d,w)->games()).show();
 }

 void mathGame(){
  Random r=new Random();int a=2+r.nextInt(18),b=2+r.nextInt(18),op=r.nextInt(2);
  final int answer=op==0?a+b:a*b;
  String question=op==0?a+" + "+b+" = ؟":a+" × "+b+" = ؟";
  EditText e=edit("پاسخ عددی","",1);
  new AlertDialog.Builder(this).setTitle("محاسبه ذهنی").setMessage(question+"\nآرام و با دقت فکر کن.").setView(e).setNegativeButton("انصراف",(d,w)->games()).setPositiveButton("بررسی",(d,w)->{
   boolean correct=e.getText().toString().trim().equals(String.valueOf(answer));
   new AlertDialog.Builder(this).setTitle(correct?"آفرین، درست بود":"یک بار دیگر بررسی کن").setMessage(correct?"پاسخ درست است. تمرین کوتاه و پیوسته به یادگیری کمک می‌کند.":"پاسخ درست: "+answer+"\nاشتباه‌کردن بخشی از فرایند یادگیری است.").setPositiveButton("تمرین بعدی",(x,y)->mathGame()).setNegativeButton("پایان",(x,y)->games()).show();
  }).show();
 }
 void knowledgeQuiz(){
  final String[][] questions={
   {"اگر متوجه اشتباه خود شدیم، کدام کار سازنده‌تر است؟","یک هدف کاربردی چه ویژگی‌ای دارد؟","برای یادگیری فعال کدام روش مفیدتر است؟"},
   {"وقتی از کسی بازخورد می‌گیریم، چه واکنشی کمک‌کننده‌تر است؟","برای انجام یک هدف بزرگ، از کجا بهتر است شروع کنیم؟","اگر برنامه‌ای عملی نبود، چه کنیم؟"},
   {"هنگام اختلاف‌نظر، کدام رفتار گفت‌وگو را بهتر می‌کند؟","برای مدیریت زمان، کدام کار مفیدتر است؟","وقتی عصبانی هستیم، چه کاری به تصمیم بهتر کمک می‌کند؟"},
   {"برای تقویت تمرکز هنگام مطالعه چه روشی مناسب‌تر است؟","کدام روش به یادسپاری بهتر کمک می‌کند؟","استراحت کوتاه در برنامه یادگیری چه نقشی دارد؟"},
   {"وقتی دو راه پیش رو داریم، چه روشی برای تصمیم‌گیری بهتر است؟","مسئولیت‌پذیری در کارهای کوچک یعنی چه؟","رشد پایدار معمولاً با کدام رویکرد همراه است؟"}
  };
  final String[][][] options={
   {{"پنهان‌کردن آن","پذیرفتن سهم خود و تلاش برای جبران","سرزنش خود برای همیشه"},{"کاملاً مبهم باشد","فقط به نتیجه دیگران وابسته باشد","روشن، شدنی و زمان‌مند باشد"},{"فقط چند بار نگاه‌کردن","بازگوکردن مطلب با زبان خود","هم‌زمان انجام چند کار"}},
   {{"ردکردن فوری هر نقد","شنیدن، بررسی و انتخاب نکته مفید","پذیرفتن همه حرف‌ها بدون فکر"},{"منتظرماندن تا شرایط کامل شود","تقسیم آن به گام‌های کوچک","انجام همه کارها در یک روز"},{"اصرار بر همان روش","کنارگذاشتن همیشگی هدف","بازبینی و اصلاح برنامه"}},
   {{"قطع‌کردن صحبت طرف مقابل","شنیدن دیدگاه و بیان محترمانه نظر","بلندتر صحبت‌کردن"},{"انجام کارها بدون اولویت","مشخص‌کردن کارهای مهم و زمان آن‌ها","موکول‌کردن همه کارها به آخر روز"},{"پاسخ فوری در اوج عصبانیت","مکث و آرام‌شدن پیش از پاسخ","نادیده‌گرفتن همیشگی مسئله"}},
   {{"حذف همه استراحت‌ها","مطالعه با وقفه‌های کوتاه و هدف روشن","بازکردن چند برنامه هم‌زمان"},{"مرور فعال و یادآوری از حافظه","فقط خواندن سریع و پیوسته","تغییر موضوع در هر دقیقه"},{"استراحت همیشه یادگیری را مختل می‌کند","استراحت مناسب به بازیابی توجه کمک می‌کند","استراحت یعنی کنارگذاشتن هدف"}},
   {{"بررسی پیامدها و اطلاعات و انتخاب آگاهانه","انتخاب فقط بر اساس عجله","سپردن همه تصمیم‌ها به دیگران"},{"انجام فقط کارهای بزرگ","پذیرفتن سهم خود و پیگیری تعهدها","نادیده‌گرفتن قول‌های کوچک"},{"تغییر ناگهانی و بی‌برنامه","تمرین پیوسته و اصلاح تدریجی","مقایسه دائمی خود با دیگران"}}
  };
  final int[][] correct={{1,2,1},{1,1,2},{1,1,1},{1,0,1},{0,1,1}};
  final String[] titles={"پایه‌های خودسازی","هدف‌گذاری و بازخورد","اخلاق و مدیریت رفتار","یادگیری و تمرکز","تصمیم‌گیری و رشد پایدار"};
  final int unlocked=Math.max(0,Math.min(4,db.getInt("knowledge_unlocked_stage",0)));
  base("آزمون چندمرحله‌ای خودسازی");gap(8);
  para("آزمون در پنج مرحله طراحی شده است. هر مرحله سه پرسش دارد؛ با پاسخ‌دادن به پرسش‌ها، مرحله بعدی باز می‌شود. هدف، یادگیری است نه رقابت.");
  for(int i=0;i<5;i++){final int stage=i;boolean open=i<=unlocked;card("مرحله "+(i+1)+": "+titles[i],open?"۳ پرسش آموزشی • آماده شروع": "پس از تکمیل مرحله قبلی باز می‌شود",open?green:gold,()->{if(stage<=db.getInt("knowledge_unlocked_stage",0))quizQuestion(0,stage,new int[]{0},questions,options,correct,titles);});}
  btn("بازگشت به بازی‌ها",this::games);
 }
 void quizQuestion(int index,int stage,int[] score,String[][] questions,String[][][] options,int[][] correct,String[] titles){
  if(index>=questions[stage].length){
   int earned=score[0];int unlocked=db.getInt("knowledge_unlocked_stage",0);
   if(earned>=2&&stage<4){db.edit().putInt("knowledge_unlocked_stage",Math.max(unlocked,stage+1)).apply();}
   String msg="نتیجه مرحله "+(stage+1)+": "+earned+" از ۳ پاسخ درست.";
   if(earned>=2&&stage<4)msg+="\nمرحله بعدی باز شد.";
   else if(stage==4&&earned>=2)msg+="\nآفرین! همه مراحل را به پایان رساندی.";
   else msg+="\nبرای بازشدن مرحله بعد، این مرحله را دوباره تمرین کن و دست‌کم ۲ پاسخ درست بده.";
   new AlertDialog.Builder(this).setTitle("پایان "+titles[stage]).setMessage(msg).setPositiveButton(stage<4?"ادامه":"پایان",(d,w)->knowledgeQuiz()).setNegativeButton("تکرار مرحله",(d,w)->quizQuestion(0,stage,new int[]{0},questions,options,correct,titles)).show();return;
  }
  final int[] selected={-1};RadioGroup g=new RadioGroup(this);g.setOrientation(1);
  for(int i=0;i<options[stage][index].length;i++){RadioButton b=new RadioButton(this);b.setText(options[stage][index][i]);b.setTextColor(ink);b.setId(View.generateViewId());g.addView(b);}
  new AlertDialog.Builder(this).setTitle("مرحله "+(stage+1)+" • پرسش "+(index+1)+" از ۳").setMessage(questions[stage][index]).setView(g).setNegativeButton("خروج",(d,w)->knowledgeQuiz()).setPositiveButton("ثبت پاسخ",(d,w)->{int id=g.getCheckedRadioButtonId();for(int i=0;i<g.getChildCount();i++)if(g.getChildAt(i).getId()==id)selected[0]=i;if(selected[0]<0){new AlertDialog.Builder(this).setMessage("لطفاً یک گزینه را انتخاب کن.").setPositiveButton("باشه",(x,y)->quizQuestion(index,stage,score,questions,options,correct,titles)).show();return;}boolean right=selected[0]==correct[stage][index];if(right)score[0]++;new AlertDialog.Builder(this).setTitle(right?"پاسخ درست":"پاسخ را دوباره بررسی کن").setMessage(right?"آفرین؛ این انتخاب با مهارت موردنظر سازگار است.":"پاسخ مناسب: "+options[stage][index][correct[stage][index]]).setPositiveButton("پرسش بعدی",(x,y)->quizQuestion(index+1,stage,score,questions,options,correct,titles)).show();}).show();
 }


 void dedication(){
  base("شناسنامه و تقدیم اثر");gap(10);
  TextView name=txt("خودِ برتر",27,green,true);name.setGravity(Gravity.CENTER);root.addView(name);
  TextView slogan=txt("از شناخت خویش تا ساختن خویش",16,gold,true);slogan.setGravity(Gravity.CENTER);root.addView(slogan);gap(12);
  para("نام اثر: خودِ برتر");
  para("شعار: از شناخت خویش تا ساختن خویش");
  para("تولیدکننده: جواد مرادی طیولا");
  para("تاریخ آغاز: ۱۳ رجب ۱۴۴۸ هجری قمری، برابر با ۲ دی ۱۴۰۵ هجری شمسی.");
  para("بسم الله الرحمن الرحیم\n\nسپاس و ستایش خدای منان را که توفیق آغاز این اثر را در روز مبارک ۱۳ رجب، سالروز میلاد باسعادت مولای متقیان، امیرالمؤمنین علی علیه‌السلام، به این بنده عطا فرمود. خداوند را شاکرم که فرصت آغاز این گام فرهنگی و تربیتی را نصیبم کرد.");
  para("تقدیم به روح بلند رهبر شهیدم، ارواح پاک همه شهدای جنگ تحمیلی، روح پدر عزیزم، مادر عزیزم، همسر عزیزم، خواهر عزیزم و همه درگذشتگانی که در نظر دارم.");
  para("از درگاه خداوند مهربان مسئلت دارم که همه آنان را مشمول رحمت و مغفرت خویش قرار دهد و بر سر سفره کرامت مولای موحدان، حضرت امیرالمؤمنین علی علیه‌السلام، مهمان فرماید.");
  para("اللهم اغفر لهم وارحمهم، وأسكنهم فسيح جناتك.");
  para("خدایا این اثر را خالصانه، مفید و ماندگار قرار بده و آن را وسیله‌ای برای رشد انسان‌ها و خدمت به بندگانت بگردان.");
  btn("بازگشت به صفحه اصلی",this::home);
 }
 void production(){
  base("تولید اثر");gap(8);
  para("در این بخش، آموخته‌ها و توانایی‌ها به ایده، پروژه و دستاورد تبدیل می‌شوند. هدف، اثرگذاری مفید و رشد تدریجی است؛ نه رقابت با دیگران.");
  card("۱. ایده‌پردازی","یک نیاز یا مسئله را ببین و برای آن راه‌حل پیشنهاد کن.",green,()->newWork("ایده و پیشنهاد"));
  card("۲. اثر علمی و نوشتاری","مقاله، داستان، یادداشت پژوهشی یا محتوای آموزشی تولید کن.",gold,()->newWork("اثر علمی و نوشتاری"));
  card("۳. اثر هنری و خلاق","طرح، تصویر، اثر هنری یا ایده خلاقانه ثبت کن.",green,()->newWork("اثر هنری و خلاق"));
  card("۴. پروژه و ابزار کاربردی","یک ابزار، برنامه یا پروژه کوچک و مفید بساز.",gold,()->newWork("پروژه و ابزار کاربردی"));
  card("۵. خدمت و اثر اجتماعی","برای بهبود یک موقعیت یا کمک به دیگران، اقدام عملی طراحی کن.",green,()->newWork("خدمت و اثر اجتماعی"));
  card("راهنمای هفت‌گام تولید اثر","از دیدن مسئله تا ارائه دستاورد، همراه با تمرین عملی",ink,this::productionGuide);
  gap(4);para("کارنامه دستاوردهای من");
  JSONArray works=arr("works");
  if(works.length()==0)para("هنوز اثری ثبت نکرده‌ای. می‌توانی با یک ایده کوچک شروع کنی.");
  for(int i=works.length()-1;i>=0;i--){
   JSONObject w=works.optJSONObject(i);if(w==null)continue;final int ix=i;
   String state=w.optBoolean("done")?"✓ تکمیل‌شده":"در حال پیگیری";
   card(w.optString("title","اثر بدون عنوان"),w.optString("category","")+" • "+w.optString("date","")+" • "+state,green,()->workMenu(ix));
  }
  btn("بازگشت به مرکز رشد",this::growth);
 }

 void productionGuide(){
  base("راهنمای گام‌به‌گام تولید اثر");gap(8);
  para("تولید اثر از یک کار بزرگ و پیچیده شروع نمی‌شود؛ از دیدن یک نیاز، انتخاب یک ایده کوچک و برداشتن نخستین گام آغاز می‌شود.");
  guideStep("گام ۱: دیدن مسئله","به اطراف خود با دقت نگاه کن. چه چیزی در خانه، مدرسه یا جامعه می‌تواند بهتر شود؟ مسئله را روشن و بدون قضاوت درباره افراد توصیف کن.","یک نیاز واقعی را در یک یا دو جمله بنویس.");
  guideStep("گام ۲: ایده‌پردازی","برای مسئله چند راه‌حل ممکن پیشنهاد کن. در این مرحله ایده‌ها را زود رد نکن؛ سپس راه‌حلی را انتخاب کن که ساده، ایمن و قابل اجرا باشد.","سه راه‌حل بنویس و یکی را برای شروع انتخاب کن.");
  guideStep("گام ۳: طراحی","مشخص کن قرار است چه چیزی بسازی یا ارائه کنی، مخاطب آن کیست، چه امکاناتی لازم داری و از کجا می‌فهمی کار مفید بوده است.","یک طرح کوتاه شامل هدف، مخاطب و امکانات تهیه کن.");
  guideStep("گام ۴: برنامه‌ریزی","کار را به چند مرحله کوچک تقسیم کن. برای هر مرحله زمان واقع‌بینانه و منابع موردنیاز را مشخص کن. اگر به کمک یا اجازه بزرگ‌تر مورد اعتماد نیاز داری، از ابتدا هماهنگ کن.","سه اقدام کوچک و ترتیب انجام آن‌ها را ثبت کن.");
  guideStep("گام ۵: اجرا و ساخت نمونه","ابتدا نمونه‌ای ساده بساز. لازم نیست نسخه اول بی‌نقص باشد؛ مهم این است که بتوانی آن را بررسی و بهتر کنی. ایمنی، احترام به حقوق دیگران و حفظ حریم خصوصی را رعایت کن.","نسخه اولیه یا پیش‌نویس اثر را آماده کن.");
  guideStep("گام ۶: بازبینی و بهبود","اثر را با هدف اولیه مقایسه کن. از فردی قابل اعتماد بازخورد بگیر و ببین چه چیزی روشن، مفید یا نیازمند اصلاح است.","دو نقطه قوت و یک مورد قابل بهبود را بنویس.");
  guideStep("گام ۷: ارائه و ثبت دستاورد","اثر را متناسب با مخاطب ارائه کن؛ نتیجه، آموخته‌ها و محدودیت‌های آن را صادقانه توضیح بده. اگر انتشار عمومی مطرح است، حریم خصوصی و اجازه‌های لازم را رعایت کن.","اثر نهایی و آنچه از مسیر آموختی در کارنامه ثبت کن.");
  btn("ثبت ایده یا پروژه در کارنامه",()->newWork("پروژه تولید اثر"));
  btn("بازگشت به تولید اثر",this::production);
 }
 void guideStep(String title,String body,String task){
  card(title,body,green,()->new AlertDialog.Builder(this).setTitle(title).setMessage(body+"\n\nتمرین پیشنهادی: "+task).setPositiveButton("متوجه شدم",null).show());
 }
 void newWork(String category){
  LinearLayout form=new LinearLayout(this);form.setPadding(18,8,18,4);form.setOrientation(1);
  EditText title=edit("عنوان ایده یا اثر","",1);
  EditText description=edit("شرح ایده، هدف، مراحل یا نتیجه مورد انتظار","",4);
  form.addView(title);form.addView(description);
  new AlertDialog.Builder(this).setTitle("ثبت "+category).setView(form).setNegativeButton("انصراف",null).setPositiveButton("ذخیره",(d,w)->{
   String t=title.getText().toString().trim();String body=description.getText().toString().trim();
   if(t.isEmpty()){new AlertDialog.Builder(this).setMessage("برای اثر خود یک عنوان بنویس.").setPositiveButton("باشه",null).show();return;}
   JSONArray a=arr("works");JSONObject item=new JSONObject();
   try{item.put("title",t);item.put("description",body);item.put("category",category);item.put("date",date());item.put("done",false);a.put(item);save("works",a);}catch(Exception e){}
   new AlertDialog.Builder(this).setMessage("اثر در کارنامه شخصی تو ثبت شد. هر گام کوچک می‌تواند آغاز یک دستاورد ارزشمند باشد.").setPositiveButton("ادامه",(x,y)->production()).show();
  }).show();
 }
 void workMenu(int i){
  JSONArray a=arr("works");JSONObject w=a.optJSONObject(i);if(w==null)return;
  String detail="دسته: "+w.optString("category")+"\nتاریخ ثبت: "+w.optString("date")+"\nوضعیت: "+(w.optBoolean("done")?"تکمیل‌شده":"در حال پیگیری")+"\n\n"+w.optString("description");
  new AlertDialog.Builder(this).setTitle(w.optString("title","اثر")).setMessage(detail).setItems(new String[]{"تغییر وضعیت تکمیل","حذف از کارنامه"},(d,which)->{
   if(which==0){try{w.put("done",!w.optBoolean("done"));a.put(i,w);save("works",a);}catch(Exception e){}production();}
   else new AlertDialog.Builder(this).setMessage("این مورد از کارنامه حذف شود؟").setNegativeButton("انصراف",null).setPositiveButton("حذف",(x,y)->{JSONArray b=arr("works");b.remove(i);save("works",b);production();}).show();
  }).setNegativeButton("بستن",null).show();
 }

 void section(String title,String intro,String[] items){base(title);gap(15);para(intro);for(String x:items)card(x,"برای این موضوع یک تجربه یا گام عملی ثبت کن.",green,()->notes());btn("بازگشت",this::home);}
 void growth(){base("مرکز رشد من");gap(12);para("فضایی شخصی برای ثبت هدف‌ها و تجربه‌ها؛ نه مقایسه با دیگران.");card("نمای کلی مسیر رشد","درس‌های آموخته‌شده، یادداشت‌ها، هدف‌ها و دستاوردها",gold,this::growthOverview);card("دفتر تجربه‌های من","یادداشت روزانه با تاریخ شمسی، ویرایش و حذف",green,this::notes);card("هدف‌های من","ثبت هدف و علامت‌گذاری انجام‌شدن",gold,this::goals);card("آینه روزانه","مرور مهربانانه امروز و انتخاب یک گام برای فردا",green,this::dailyReview);card("آزمون راهنمای خودشناسی","شناخت مقدماتی علاقه‌ها و شیوه یادگیری؛ بدون برچسب‌زدن",gold,this::interestQuiz);card("تولید اثر و کارنامه دستاوردها","ایده‌ها و پروژه‌های خود را ثبت و پیگیری کن",gold,this::production);btn("بازگشت به صفحه اصلی",this::home);}

 void growthMetric(String label,int done,int total){
  root.addView(txt(label+"  •  "+done+" از "+total,15,ink,true));
  ProgressBar bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
  bar.setMax(Math.max(1,total));bar.setProgress(Math.min(done,Math.max(1,total)));
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,18);p.topMargin=7;p.bottomMargin=16;root.addView(bar,p);
 }
 void growthOverview(){
  base("نمای کلی مسیر رشد");gap(8);
  para("گزارش هر محور را جداگانه ببین. اعداد فقط وضعیت ثبت‌شده در همین دستگاه را نشان می‌دهند.");
  card("۱. محاسبه نفس و خودسازی","گزارش درس‌ها و تمرین‌های این مسیر",green,()->axisReport("self_accountability"));
  card("۲. خودشناسی و شکوفایی استعدادها","گزارش درس‌های شناخت علاقه‌ها و توانایی‌ها",gold,()->axisReport("discover_strengths"));
  card("۳. مرکز رشد من","یادداشت‌ها، هدف‌ها و چالش هفت‌روزه",green,()->axisReport("personal_growth"));
  card("۴. تولید اثر","ایده‌ها، پروژه‌ها و دستاوردهای ثبت‌شده",gold,()->axisReport("production"));
  para("این گزارش‌ها برای مرور مسیر شخصی‌اند؛ نه مقایسه با دیگران و نه سنجش ارزش انسان. هر بخش را می‌توانی با گام‌های کوچک پیش ببری.");
  btn("بازگشت به مرکز رشد",this::growth);
 }
 void axisReport(String axis){
  JSONArray notes=arr("notes"),goals=arr("goals"),works=arr("works");
  if("self_accountability".equals(axis)||"discover_strengths".equals(axis)){
   JSONObject path=findPath(axis);JSONArray ls=path.optJSONArray("lessons");int total=ls==null?0:ls.length(),done=0;
   if(ls!=null)for(int i=0;i<ls.length();i++){JSONObject lesson=ls.optJSONObject(i);if(lesson!=null&&db.getBoolean("lesson_done_"+lesson.optString("id"),false))done++;}
   base(path.optString("title","گزارش مسیر"));gap(8);
   para("روایت محوری: «"+path.optString("hadith","")+"»");
   growthMetric("درس‌های ثبت‌شده به‌عنوان آموخته‌شده",done,total);
   para("درس‌های باقی‌مانده: "+Math.max(0,total-done)+" از "+total);
   para("پیشنهاد: یک درس را انتخاب کن، تمرینش را انجام بده و برداشت خود را در دفتر تجربه‌ها ثبت کن.");
   btn("رفتن به درس‌های این مسیر",()->lessonList(axis));
  }else if("personal_growth".equals(axis)){
   int doneGoals=0,challengeDone=0;
   for(int i=0;i<goals.length();i++){JSONObject g=goals.optJSONObject(i);if(g!=null&&g.optBoolean("done"))doneGoals++;}
   for(int i=0;i<7;i++)if(db.getBoolean("challenge_day_"+i,false))challengeDone++;
   base("گزارش مرکز رشد من");gap(8);
   growthMetric("هدف‌های انجام‌شده",doneGoals,goals.length());
   growthMetric("تمرین‌های چالش هفت‌روزه",challengeDone,7);
   para("یادداشت‌ها و تجربه‌های ثبت‌شده: "+notes.length());
   para("هدف‌های در حال پیگیری: "+Math.max(0,goals.length()-doneGoals));
   btn("بازکردن دفتر تجربه‌ها",this::notes);
   btn("بازکردن هدف‌ها",this::goals);
   btn("بازکردن چالش هفت‌روزه",this::challenge);
  }else{
   int doneWorks=0;
   for(int i=0;i<works.length();i++){JSONObject w=works.optJSONObject(i);if(w!=null&&w.optBoolean("done"))doneWorks++;}
   base("گزارش تولید اثر");gap(8);
   growthMetric("دستاوردهای تکمیل‌شده",doneWorks,works.length());
   para("کل ایده‌ها و آثار ثبت‌شده: "+works.length());
   para("موارد در حال پیگیری: "+Math.max(0,works.length()-doneWorks));
   para("هر اثر می‌تواند با یک ایده کوچک آغاز شود؛ ثبت ایده به‌تنهایی هم گام نخست ارزشمندی است.");
   btn("رفتن به کارنامه دستاوردها",this::production);
  }
  btn("بازگشت به گزارش چهار محور",this::growthOverview);
 }
 void dailyReview(){
  base("آینه روزانه");gap(8);
  para("این مرور برای یادگیری و رشد است، نه سرزنش خود. پاسخ‌ها در دفتر تجربه‌ها ذخیره می‌شوند.");
  EditText good=edit("امروز چه کار خوبی انجام دادم؟","",2);
  EditText learn=edit("امروز چه چیزی یاد گرفتم؟","",2);
  EditText next=edit("فردا چه گام کوچک و واقع‌بینانه‌ای برمی‌دارم؟","",2);
  root.addView(good);gap(8);root.addView(learn);gap(8);root.addView(next);
  btn("ذخیره مرور امروز",()->{
   String body="کار خوب امروز: "+good.getText().toString().trim()+"\nآموخته امروز: "+learn.getText().toString().trim()+"\nگام فردا: "+next.getText().toString().trim();
   if(body.replace("کار خوب امروز: ","").replace("آموخته امروز: ","").replace("گام فردا: ","").trim().isEmpty()){new AlertDialog.Builder(this).setMessage("لطفاً دست‌کم یک پاسخ بنویس.").setPositiveButton("باشه",null).show();return;}
   JSONArray a=arr("notes");JSONObject n=new JSONObject();try{n.put("title","آینه روزانه");n.put("body",body);n.put("date",date());a.put(n);save("notes",a);}catch(Exception e){}
   new AlertDialog.Builder(this).setMessage("مرور امروز در دفتر تجربه‌ها ذخیره شد. قدم‌های کوچک هم ارزشمندند.").setPositiveButton("ادامه", (d,w)->growth()).show();
  });
  btn("بازگشت",this::growth);
 }
 RadioGroup choices(String question,String[] options,LinearLayout host){
  TextView q=txt(question,16,ink,true);q.setPadding(0,12,0,4);host.addView(q);
  RadioGroup g=new RadioGroup(this);g.setOrientation(1);
  for(String option:options){RadioButton b=new RadioButton(this);b.setText(option);b.setTextSize(14);b.setTextColor(ink);b.setId(View.generateViewId());g.addView(b);}
  if(g.getChildCount()>0)((RadioButton)g.getChildAt(0)).setChecked(true);
  host.addView(g);return g;
 }
 void interestQuiz(){
  base("آزمون راهنمای خودشناسی");gap(6);
  para("این پرسش‌نامه کوتاه فقط برای فکرکردن به علاقه‌های فعلی توست. نتیجه قطعی نیست و ممکن است با تجربه‌های تازه تغییر کند.");
  LinearLayout form=new LinearLayout(this);form.setOrientation(1);
  RadioGroup a=choices("۱. کدام فعالیت بیشتر برایت جذاب است؟",new String[]{"ساختن یا انجام کار عملی","خواندن، نوشتن و بررسی موضوع‌ها","کمک‌کردن و همکاری با دیگران","طراحی، هنر و ایده‌پردازی"},form);
  RadioGroup b=choices("۲. وقتی موضوع تازه‌ای یاد می‌گیری، کدام روش را بیشتر می‌پسندی؟",new String[]{"تمرین و تجربه مستقیم","خواندن و یادداشت‌برداری","گفت‌وگو و توضیح‌دادن برای دیگران","تصویر، نمودار و نمونه خلاقانه"},form);
  RadioGroup d=choices("۳. برای یک پروژه آزاد، کدام بخش را انتخاب می‌کنی؟",new String[]{"ساخت نمونه یا آزمایش","پژوهش و جمع‌آوری اطلاعات","هماهنگی و کار گروهی","طراحی ظاهر و ارائه ایده"},form);
  ScrollView sc=new ScrollView(this);sc.addView(form);
  root.addView(sc,new LinearLayout.LayoutParams(-1,620));
  btn("دیدن جمع‌بندی",()->{
   int[] scores=new int[4];RadioGroup[] groups={a,b,d};
   for(RadioGroup g:groups){int ix=-1;for(int j=0;j<g.getChildCount();j++){if(((RadioButton)g.getChildAt(j)).isChecked()){ix=j;break;}}if(ix>=0&&ix<4)scores[ix]++;}
   int best=0;for(int i=1;i<4;i++)if(scores[i]>scores[best])best=i;
   String[] labels={"فعالیت‌های عملی و تجربه‌محور","یادگیری پژوهشی و نوشتاری","همکاری و ارتباط با دیگران","خلاقیت و طراحی"};
   String result="در پاسخ‌های فعلی، گرایش بیشتری به «"+labels[best]+"» دیده می‌شود. این فقط یک سرنخ برای تجربه‌کردن فعالیت‌های گوناگون است؛ نه تعریف شخصیت یا محدودکردن انتخاب‌های آینده.";
   db.edit().putString("last_quiz",result).putString("last_quiz_date",date()).apply();
   new AlertDialog.Builder(this).setTitle("جمع‌بندی مقدماتی").setMessage(result+"\n\nپیشنهاد: یک فعالیت تازه از این حوزه را امتحان کن و ببین چقدر از آن لذت می‌بری.").setPositiveButton("ذخیره و بازگشت",(x,y)->growth()).setNegativeButton("فقط بستن",null).show();
  });
  String previous=db.getString("last_quiz","");
  if(!previous.isEmpty())para("آخرین جمع‌بندی ("+db.getString("last_quiz_date","")+"): "+previous);
  btn("پاک‌کردن نتیجه قبلی",()->{db.edit().remove("last_quiz").remove("last_quiz_date").apply();new AlertDialog.Builder(this).setMessage("نتیجه قبلی پاک شد.").setPositiveButton("باشه",null).show();});
  btn("بازگشت",this::growth);
 }
 void notes(){notes("");}
 void notes(String filter){
 base("دفتر تجربه‌های من");gap(8);
 para("تاریخ امروز: "+date()+"\nیادداشت‌ها فقط روی همین دستگاه ذخیره می‌شوند.");
 btn("⌕ جستجو در یادداشت‌ها",this::searchNotes);
 btn("نمایش همه یادداشت‌ها",()->notes(""));
 btn("＋ یادداشت تازه",()->editNote(-1));
 JSONArray a=arr("notes");int shown=0;
 for(int i=a.length()-1;i>=0;i--){
 JSONObject n=a.optJSONObject(i);if(n==null)continue;
 String title=n.optString("title","یادداشت"),body=n.optString("body",""),day=n.optString("date","");
 String hay=(title+" "+body+" "+day).toLowerCase(new Locale("fa"));
 if(!filter.isEmpty()&&!hay.contains(filter.toLowerCase(new Locale("fa"))))continue;
 shown++;final int ix=i;card(title,day+"\n"+body,green,()->noteMenu(ix));
 }
 if(shown==0)para(filter.isEmpty()?"هنوز یادداشتی ثبت نشده است.":"نتیجه‌ای برای «"+filter+"» پیدا نشد.");
 btn("بازگشت به مرکز رشد",this::growth);
 }
 void searchNotes(){
 EditText q=edit("کلمه یا عبارت مورد جستجو","",1);
 new AlertDialog.Builder(this).setTitle("جستجو در دفتر تجربه‌ها").setView(q)
 .setNegativeButton("انصراف",null)
 .setPositiveButton("جستجو",(d,w)->notes(q.getText().toString().trim())).show();
 }
 void noteMenu(int i){new AlertDialog.Builder(this).setTitle("مدیریت یادداشت").setItems(new String[]{"ویرایش","حذف"},(d,w)->{if(w==0)editNote(i);else new AlertDialog.Builder(this).setMessage("یادداشت حذف شود؟").setNegativeButton("انصراف",null).setPositiveButton("حذف",(x,y)->{JSONArray a=arr("notes");a.remove(i);save("notes",a);notes();}).show();}).setNegativeButton("بستن",null).show();}
 void editNote(int i){JSONArray a=arr("notes");JSONObject old=i<0?null:a.optJSONObject(i);LinearLayout form=new LinearLayout(this);form.setPadding(22,8,22,4);form.setOrientation(1);EditText title=edit("عنوان یادداشت",old==null?"":old.optString("title"),1),body=edit("متن یادداشت...",old==null?"":old.optString("body"),5);form.addView(title);form.addView(body);new AlertDialog.Builder(this).setTitle(i<0?"یادداشت تازه":"ویرایش یادداشت").setView(form).setNegativeButton("انصراف",null).setPositiveButton("ذخیره",(d,w)->{JSONObject n=new JSONObject();try{String t=title.getText().toString().trim();n.put("title",t.isEmpty()?"یادداشت بدون عنوان":t);n.put("body",body.getText().toString());n.put("date",old==null?date():old.optString("date",date()));if(i<0)a.put(n);else a.put(i,n);save("notes",a);}catch(Exception e){}notes();}).show();}
 void goals(){base("هدف‌های من");gap(8);para("هدف‌های روشن و کوچک انتخاب کن و پیشرفت خودت را با گذشته خودت بسنج.");btn("＋ افزودن هدف",this::addGoal);JSONArray a=arr("goals");if(a.length()==0)para("هنوز هدفی ثبت نکرده‌ای.");for(int i=0;i<a.length();i++){JSONObject g=a.optJSONObject(i);if(g==null)continue;final int ix=i;boolean done=g.optBoolean("done");card((done?"✓ ":"○ ")+g.optString("name","هدف"),done?"انجام‌شده":"برای تغییر وضعیت لمس کن",done?green:gold,()->goalMenu(ix));}btn("بازگشت به مرکز رشد",this::growth);}
 void addGoal(){EditText e=edit("مثلاً روزی ۱۵ دقیقه مطالعه","",2);new AlertDialog.Builder(this).setTitle("هدف تازه").setView(e).setNegativeButton("انصراف",null).setPositiveButton("ثبت",(d,w)->{String s=e.getText().toString().trim();if(!s.isEmpty()){JSONArray a=arr("goals");JSONObject g=new JSONObject();try{g.put("name",s);g.put("done",false);a.put(g);save("goals",a);}catch(Exception x){}}goals();}).show();}
 void goalMenu(int i){new AlertDialog.Builder(this).setTitle("مدیریت هدف").setItems(new String[]{"تغییر وضعیت","حذف"},(d,w)->{JSONArray a=arr("goals");JSONObject g=a.optJSONObject(i);if(g==null)return;if(w==0){try{g.put("done",!g.optBoolean("done"));a.put(i,g);save("goals",a);}catch(Exception x){}goals();}else new AlertDialog.Builder(this).setMessage("هدف حذف شود؟").setNegativeButton("انصراف",null).setPositiveButton("حذف",(x,y)->{JSONArray b=arr("goals");b.remove(i);save("goals",b);goals();}).show();}).setNegativeButton("بستن",null).show();}
}