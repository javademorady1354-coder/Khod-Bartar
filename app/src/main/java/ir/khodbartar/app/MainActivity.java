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
 void home(){base("خودِ برتر");gap(12);TextView s=txt("از شناخت خویش تا ساختن خویش",17,green,true);s.setGravity(17);root.addView(s);gap(10);para("همراهی برای شناخت بهتر خود، انتخاب آگاهانه و رشد قدم‌به‌قدم.");card("۱. محاسبه نفس و خودسازی","آینه روزانه، شناخت عادت‌ها و تصمیم‌های بهتر",green,()->section("محاسبه نفس و خودسازی","«مَنْ حاسَبَ نَفْسَهُ رَبِحَ»\nهر کس به حساب نفس خویش برسد، سود می‌برد.",new String[]{"آینه روزانه","شناخت عادت‌ها","مدیریت زمان","اخلاق و مسئولیت‌پذیری","چالش هفت‌روزه"}));card("۲. خودشناسی و شکوفایی استعدادها","شناخت علاقه‌ها، توانایی‌ها، تفکر و خلاقیت",gold,()->section("خودشناسی و شکوفایی استعدادها","«قِيمَةُ كُلِّ امْرِئٍ مَا يُحْسِنُهُ»\nتوانایی‌ها زمینه رشدند؛ کرامت انسان وابسته به استعداد یا موفقیت نیست.",new String[]{"شناخت علاقه‌ها","شناخت توانایی‌ها","تفکر و حل مسئله","مهارت‌های ارتباطی","یادگیری و خلاقیت"}));card("مرکز رشد من","دفتر تجربه‌ها، هدف‌ها و پیگیری پیشرفت",ink,this::growth);}
 void section(String title,String intro,String[] items){base(title);gap(15);para(intro);for(String x:items)card(x,"برای این موضوع یک تجربه یا گام عملی ثبت کن.",green,()->notes());btn("بازگشت",this::home);}
 void growth(){base("مرکز رشد من");gap(12);para("فضایی شخصی برای ثبت هدف‌ها و تجربه‌ها؛ نه مقایسه با دیگران.");card("دفتر تجربه‌های من","یادداشت روزانه با تاریخ شمسی، ویرایش و حذف",green,this::notes);card("هدف‌های من","ثبت هدف و علامت‌گذاری انجام‌شدن",gold,this::goals);card("آینه روزانه","مرور مهربانانه امروز و انتخاب یک گام برای فردا",green,this::dailyReview);card("آزمون راهنمای خودشناسی","شناخت مقدماتی علاقه‌ها و شیوه یادگیری؛ بدون برچسب‌زدن",gold,this::interestQuiz);btn("بازگشت به صفحه اصلی",this::home);}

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
 para("تاریخ امروز: "+date()+"\\nیادداشت‌ها فقط روی همین دستگاه ذخیره می‌شوند.");
 btn("⌕ جستجو در یادداشت‌ها",this::searchNotes);
 btn("نمایش همه یادداشت‌ها",()->notes(""));
 btn("＋ یادداشت تازه",()->editNote(-1));
 JSONArray a=arr("notes");int shown=0;
 for(int i=a.length()-1;i>=0;i--){
 JSONObject n=a.optJSONObject(i);if(n==null)continue;
 String title=n.optString("title","یادداشت"),body=n.optString("body",""),day=n.optString("date","");
 String hay=(title+" "+body+" "+day).toLowerCase(new Locale("fa"));
 if(!filter.isEmpty()&&!hay.contains(filter.toLowerCase(new Locale("fa"))))continue;
 shown++;final int ix=i;card(title,day+"\\n"+body,green,()->noteMenu(ix));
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