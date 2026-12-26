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
import java.net.*;
import java.io.*;
import android.database.*;
import android.provider.Settings;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;

public class MainActivity extends Activity {
 int ink=Color.rgb(28,48,44), green=Color.rgb(28,91,73), gold=Color.rgb(151,105,38), paper=Color.rgb(247,247,241), lineColor=Color.rgb(220,224,220); float textScale=1f;
 LinearLayout root; LinearLayout messengerContainer; SharedPreferences db;
 TextToSpeech speech; boolean speechReady=false,speechPaused=false; ArrayList<String> speechChunks=new ArrayList<>(); int speechIndex=0; String pendingSpeech="";
 public void onCreate(Bundle b){super.onCreate(b);db=getSharedPreferences("khodbartar",0);textScale=db.getFloat("text_scale",1f);paper=db.getInt("paper_color",Color.rgb(247,247,241));ink=db.getInt("ink_color",Color.rgb(28,48,44));lineColor=db.getInt("line_color",Color.rgb(220,224,220));getWindow().setStatusBarColor(green);getWindow().setNavigationBarColor(ink);home();}
 GradientDrawable bg(int c,int r){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(r);return d;}
 TextView txt(String s,int z,int c,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(z*textScale);t.setTextColor(c);t.setGravity(Gravity.RIGHT);t.setTextDirection(View.TEXT_DIRECTION_RTL);t.setTypeface(Typeface.create("sans-serif",bold?1:0));t.setLineSpacing(5,1);return t;}
 void base(String title){stopSpeaking();ScrollView sc=new ScrollView(this);sc.setFillViewport(true);root=new LinearLayout(this);root.setOrientation(1);root.setPadding(22,24,22,28);root.setBackgroundColor(paper);root.setLayoutDirection(1);sc.addView(root);setContentView(sc);TextView h=txt(title,25,ink,true);h.setGravity(17);root.addView(h);speechControlRow();}
 void speechControlRow(){LinearLayout row=new LinearLayout(this);row.setOrientation(LinearLayout.HORIZONTAL);row.setGravity(Gravity.CENTER);row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);String[] labels={"🔊 خواندن صفحه","⏸ مکث / ادامه","■ توقف"};Runnable[] actions={this::readPageAloud,this::toggleSpeechPause,this::stopSpeaking};for(int i=0;i<labels.length;i++){final int ix=i;Button b=new Button(this);b.setText(labels[i]);b.setAllCaps(false);b.setTextSize(11);b.setTextColor(-1);b.setBackground(bg(i==2?gold:green,14));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1f);p.setMargins(3,8,3,10);row.addView(b,p);b.setOnClickListener(v->actions[ix].run());}root.addView(row);}
 void readPageAloud(){if(root==null)return;StringBuilder all=new StringBuilder();collectSpeechText(root,all);String text=all.toString().trim();if(text.isEmpty()){Toast.makeText(this,"متنی برای خواندن در این صفحه نیست.",Toast.LENGTH_SHORT).show();return;}pendingSpeech=text;if(speech==null){speech=new TextToSpeech(this,status->{if(status==TextToSpeech.SUCCESS){int lang=speech.setLanguage(new Locale("fa","IR"));if(lang==TextToSpeech.LANG_MISSING_DATA||lang==TextToSpeech.LANG_NOT_SUPPORTED)lang=speech.setLanguage(new Locale("fa"));if(lang==TextToSpeech.LANG_MISSING_DATA||lang==TextToSpeech.LANG_NOT_SUPPORTED){speechReady=false;new AlertDialog.Builder(MainActivity.this).setTitle("صدای فارسی در دسترس نیست").setMessage("موتور گفتار این گوشی صدای فارسی ندارد یا دادهٔ آن نصب نشده است. از تنظیمات گفتار، موتور دیگری انتخاب یا دادهٔ فارسی را نصب کن؛ سپس به برنامه برگرد و دوباره «خواندن صفحه» را بزن.").setNegativeButton("بعداً",null).setPositiveButton("تنظیمات گفتار",(d,w)->openSpeechLanguageSettings()).show();return;}speechReady=true;speech.setSpeechRate(db.getFloat("speech_rate",0.95f));prepareSpeech(pendingSpeech);}else Toast.makeText(this,"راه‌اندازی صدای گفتار انجام نشد.",Toast.LENGTH_SHORT).show();});speech.setOnUtteranceProgressListener(new UtteranceProgressListener(){public void onStart(String id){}public void onDone(String id){runOnUiThread(()->{if(!speechPaused){speechIndex++;speakNextChunk();}});}public void onError(String id){runOnUiThread(()->{if(!speechPaused)Toast.makeText(MainActivity.this,"پخش صوت با مشکل روبه‌رو شد.",Toast.LENGTH_SHORT).show();});}});}else if(speechReady)prepareSpeech(text);else Toast.makeText(this,"صدای گفتار در حال آماده‌سازی است.",Toast.LENGTH_SHORT).show();}
 void openSpeechLanguageSettings(){try{startActivity(new Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA));}catch(Exception e){try{startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));}catch(Exception ignored){Toast.makeText(this,"تنظیمات گفتار گوشی باز نشد؛ از جستجوی تنظیمات گوشی عبارت «خروجی تبدیل نوشتار به گفتار» را پیدا کن.",Toast.LENGTH_LONG).show();}}}
 void collectSpeechText(View view,StringBuilder out){if(view instanceof EditText||view instanceof Button)return;if(view instanceof TextView){String s=((TextView)view).getText().toString().trim();if(!s.isEmpty()){if(out.length()>0)out.append(". ");out.append(s);}return;}if(view instanceof ViewGroup){ViewGroup group=(ViewGroup)view;for(int i=0;i<group.getChildCount();i++)collectSpeechText(group.getChildAt(i),out);}}
 void prepareSpeech(String text){if(speech==null||!speechReady)return;speech.stop();speechPaused=false;speechChunks.clear();speechIndex=0;String remaining=text;while(remaining.length()>2800){int cut=remaining.lastIndexOf(' ',2800);if(cut<1400)cut=2800;speechChunks.add(remaining.substring(0,cut).trim());remaining=remaining.substring(cut).trim();}if(!remaining.isEmpty())speechChunks.add(remaining);speakNextChunk();}
 void speakNextChunk(){if(speech==null||!speechReady||speechPaused)return;if(speechIndex>=speechChunks.size()){Toast.makeText(this,"خواندن متن صفحه به پایان رسید.",Toast.LENGTH_SHORT).show();return;}speech.speak(speechChunks.get(speechIndex),TextToSpeech.QUEUE_FLUSH,null,"khodbartar_"+speechIndex);}
 void toggleSpeechPause(){if(speech==null||!speechReady){readPageAloud();return;}if(speechPaused){speechPaused=false;speakNextChunk();}else{speechPaused=true;speech.stop();}}
 void stopSpeaking(){speechPaused=false;speechIndex=speechChunks.size();if(speech!=null)try{speech.stop();}catch(Exception e){}}
 void speechSettings(){String[] rates={"آهسته","معمولی","تند"};float[] values={0.75f,0.95f,1.15f};float current=db.getFloat("speech_rate",0.95f);int selected=current<0.85f?0:current>1.05f?2:1;new AlertDialog.Builder(this).setTitle("سرعت خواندن صوتی").setSingleChoiceItems(rates,selected,(d,w)->{db.edit().putFloat("speech_rate",values[w]).apply();if(speech!=null&&speechReady)speech.setSpeechRate(values[w]);d.dismiss();Toast.makeText(this,"سرعت خواندن ذخیره شد.",Toast.LENGTH_SHORT).show();}).setNegativeButton("بستن",null).show();}
 @Override protected void onDestroy(){stopSpeaking();if(speech!=null){speech.shutdown();speech=null;}super.onDestroy();}
 void gap(int h){root.addView(new View(this),new LinearLayout.LayoutParams(1,h));}
 void para(String s){root.addView(txt(s,15,ink,false));gap(12);}
 void card(String title,String sub,int color,Runnable click){LinearLayout box=new LinearLayout(this);box.setOrientation(1);box.setPadding(18,18,18,18);box.setBackground(bg(-1,22));((GradientDrawable)box.getBackground()).setStroke(2,lineColor);box.setElevation(3);box.addView(txt(title,18,color,true));TextView t=txt(sub,14,Color.DKGRAY,false);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=7;box.addView(t,p);p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=13;root.addView(box,p);box.setOnClickListener(v->click.run());}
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
 void home(){
  base("خودِ برتر");gap(12);
  TextView slogan=txt("از شناخت خویش تا ساختن خویش",17,green,true);slogan.setGravity(17);root.addView(slogan);gap(10);
  para("همراهی برای شناخت بهتر خود، انتخاب آگاهانه و رشد قدم‌به‌قدم.");
  card("۱. گنجینه حکمت‌ها","شرح، داستان‌ها و تمرین‌های دو حدیث محوری",gold,this::hadithLibrary);
  card("۲. محاسبه نفس و خودسازی","آینه روزانه، شناخت عادت‌ها و تصمیم‌های بهتر",green,()->lessonList("self_accountability"));
  card("۳. خودشناسی و شکوفایی استعدادها","شناخت علاقه‌ها، توانایی‌ها، تفکر و خلاقیت",gold,()->lessonList("discover_strengths"));
  card("۴. داستان‌های کوتاه","روایت‌های ساده برای فکرکردن و یادگیری",gold,this::stories);
  card("۵. چالش هفت‌روزه","تمرین‌های کوتاه برای ساختن عادت‌های خوب",green,this::challenge);
  card("۶. باشگاه بازی و آزمون","تمرین حافظه، دقت و دانسته‌های کاربردی",gold,this::games);
  card("۷. مرکز رشد من","دفتر تجربه‌ها، هدف‌ها و پیگیری پیشرفت",ink,this::growth);
  card("۸. تولید اثر","تبدیل آموخته‌ها و توانایی‌ها به پروژه و دستاورد مفید",gold,this::production);
  card("۹. شناسنامه و تقدیم اثر","نام تولیدکننده، تاریخ آغاز و متن تقدیم‌نامه",green,this::dedication);
  card("۱۰. انتقادات و پیشنهادات","تماس یا پیامک و راه‌های ارتباط در ایتا و بله",ink,this::contact);
  btn("به‌روزرسانی برنامه",this::updateApp);
  btn("ارسال خودِ برتر به دیگران",this::shareApp);
  btn("تنظیمات",this::settings);
  btn("خروج از برنامه",this::confirmExit);
 }

 void settings(){
  base("تنظیمات ظاهر و نوشته");gap(10);
  para("اندازه قلم، رنگ نوشته، پس‌زمینه و خطوط را مطابق سلیقه و نیاز خوانایی تنظیم کن.");
  TextView sizeLabel=txt("اندازه قلم",16,ink,true);root.addView(sizeLabel);
  SeekBar size=new SeekBar(this);size.setMax(8);size.setProgress(Math.max(0,Math.min(8,Math.round((textScale-0.85f)*20))));root.addView(size);
  TextView preview=txt("پیش‌نمایش نوشته‌ها؛ از شناخت خویش تا ساختن خویش",16,ink,false);preview.setPadding(8,12,8,12);root.addView(preview);
  size.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onStartTrackingTouch(SeekBar b){}public void onStopTrackingTouch(SeekBar b){}public void onProgressChanged(SeekBar b,int v,boolean u){textScale=0.85f+v*0.025f;preview.setTextSize(16*textScale);db.edit().putFloat("text_scale",textScale).apply();}});
  gap(12);
  colorChoice("رنگ پس‌زمینه",new String[]{"کرم روشن","سفید","سبز بسیار روشن","آبی بسیار روشن"},new int[]{0xfff7f7f1,0xffffffff,0xffedf7f0,0xffedf4fb},0);
  colorChoice("رنگ نوشته",new String[]{"سبز تیره","مشکی","سرمه‌ای","قهوه‌ای"},new int[]{0xff1c302c,0xff202020,0xff20334f,0xff59412f},1);
  colorChoice("رنگ خطوط و کادرها",new String[]{"خاکستری","نارنجی","آبی","سبز"},new int[]{0xffdce0dc,0xffff9800,0xff268bd2,0xff30966b},2);
  para("تنظیمات ظاهری روی همین دستگاه ذخیره می‌شوند.");
  btn("ذخیره و اعمال تنظیمات",()->{db.edit().putFloat("text_scale",textScale).putInt("paper_color",paper).putInt("ink_color",ink).putInt("line_color",lineColor).apply();home();});
  btn("تنظیم سرعت خواندن صوتی",this::speechSettings);
  btn("بازگشت به صفحه اصلی",this::home);
 }
 void colorChoice(String label,String[] names,int[] colors,int kind){
  root.addView(txt(label,16,ink,true));Spinner sp=new Spinner(this);ArrayAdapter<String> ad=new ArrayAdapter<>(this,android.R.layout.simple_spinner_item,names);ad.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);sp.setAdapter(ad);
  int current=kind==0?paper:kind==1?ink:lineColor;int selected=0;for(int i=0;i<colors.length;i++)if(colors[i]==current)selected=i;sp.setSelection(selected);
  sp.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onNothingSelected(android.widget.AdapterView<?> p){}public void onItemSelected(android.widget.AdapterView<?> p,View v,int pos,long id){if(kind==0)paper=colors[pos];else if(kind==1)ink=colors[pos];else lineColor=colors[pos];}});
  root.addView(sp);gap(8);
 }

 void contact(){
  base("انتقادات و پیشنهادات");
  // فضای افقی بیشتر برای نمایش کامل دو ورودی پیام‌رسان
  root.setPadding(8,24,8,28);
  gap(10);
  para("از اینکه با انتقادات و پیشنهادات خود ما را در هرچه بهتر شدن محصولاتمون در نسخه های بعد یاری می کنید سپاسگزارم.");
  para("شماره تماس و راه‌های پیام‌رسانی:");
  TextView number=txt("شماره تماس یا پیامک: 09354174937",19,green,true);number.setGravity(Gravity.CENTER);root.addView(number);gap(8);
  btn("تماس تلفنی",()->{try{startActivity(new Intent(Intent.ACTION_DIAL,android.net.Uri.parse("tel:09354174937")));}catch(Exception e){Toast.makeText(this,"برنامه تماس در دسترس نیست.",Toast.LENGTH_SHORT).show();}});
  btn("ارسال پیامک",()->{try{startActivity(new Intent(Intent.ACTION_SENDTO,android.net.Uri.parse("smsto:09354174937")));}catch(Exception e){Toast.makeText(this,"برنامه پیامک در دسترس نیست.",Toast.LENGTH_SHORT).show();}});
  gap(12);
  para("شناسه ارتباطی در کادر اختصاصی هر پیام‌رسان درج شده است.");
  messengerContainer=new LinearLayout(this);
  messengerContainer.setOrientation(LinearLayout.HORIZONTAL);
  messengerContainer.setGravity(Gravity.CENTER);
  messengerContainer.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
  LinearLayout.LayoutParams messengerParams=new LinearLayout.LayoutParams(-1,104);
  messengerParams.topMargin=6;messengerParams.bottomMargin=10;
  root.addView(messengerContainer,messengerParams);
  messengerLink("ورود به ایتا","ا",0xffff8a00,"https://eitaa.com/Yafatematozzahraeshfaeelana");
  messengerLink("ورود به بله","ب",0xff1976d2,"https://ble.ir/Yafatematozzahraeshfaeelana");
  messengerContainer=null;
  btn("کپی شناسه",()->{try{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);cm.setPrimaryClip(android.content.ClipData.newPlainText("شناسه ارتباط","Yafatematozzahraeshfaeelana"));Toast.makeText(this,"شناسه کپی شد.",Toast.LENGTH_SHORT).show();}catch(Exception e){}});
  btn("بازگشت به صفحه اصلی",this::home);
 }

 void messengerLink(String label,String mark,int color,String url){
  LinearLayout line=new LinearLayout(this);
  line.setOrientation(LinearLayout.HORIZONTAL);
  line.setGravity(Gravity.CENTER);
  line.setPadding(5,8,5,8);
  line.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
  ImageView logo=new ImageView(this);
  logo.setImageResource(url.contains("eitaa.com")?R.drawable.eitaa_logo:R.drawable.bale_logo);
  logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(38,38);
  line.addView(logo,lp);
  LinearLayout textBox=new LinearLayout(this);
  textBox.setOrientation(LinearLayout.VERTICAL);
  textBox.setGravity(Gravity.CENTER);
  TextView title=txt(url.contains("eitaa.com")?"ورود به ایتا":"ورود به بله",12,color,true);
  title.setGravity(Gravity.CENTER);
  title.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
  title.setMaxLines(1);
  TextView handle=txt("@Yafatematozzahraeshfaeelana",8,ink,false);
  handle.setGravity(Gravity.CENTER);
  handle.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
  handle.setMaxLines(2);
  handle.setBreakStrategy(android.text.Layout.BREAK_STRATEGY_HIGH_QUALITY);
  textBox.addView(title);
  textBox.addView(handle);
  LinearLayout.LayoutParams titleParams=new LinearLayout.LayoutParams(0,-2,1f);
  titleParams.leftMargin=2;
  line.addView(textBox,titleParams);
  GradientDrawable linkBg=bg(0xffffffff,16);linkBg.setStroke(3,color);line.setBackground(linkBg);line.setElevation(3);
  line.setOnClickListener(v->{try{startActivity(new Intent(Intent.ACTION_VIEW,android.net.Uri.parse(url)));}catch(Exception e){Toast.makeText(this,"امکان باز کردن پیوند وجود ندارد.",Toast.LENGTH_SHORT).show();}});
  LinearLayout.LayoutParams rowParams=new LinearLayout.LayoutParams(0,-1,1f);
  rowParams.setMargins(3,2,3,2);
  if(messengerContainer!=null)messengerContainer.addView(line,rowParams);
 }
 void shareApp(){
  String message="اپلیکیشن «خودِ برتر»؛ گامی در مسیر خودشناسی، محاسبه نفس، خودسازی و شکوفایی استعدادها.\n\nاز شناخت خویش تا ساختن خویش\n\nتولیدکننده: جواد مرادی طیولا\n\nامیدوارم این اثر گامی کوچک در مسیر رشد و تعالی انسان‌ها باشد.\n\nدریافت و نصب نسخه جدید:\nhttps://github.com/javademorady1354-coder/Khod-Bartar/releases/latest/download/khod-bartar.apk";
  Intent send=new Intent(Intent.ACTION_SEND);
  send.setType("text/plain");
  send.putExtra(Intent.EXTRA_SUBJECT,"معرفی اپلیکیشن خودِ برتر");
  send.putExtra(Intent.EXTRA_TEXT,message);
  startActivity(Intent.createChooser(send,"ارسال خودِ برتر با..."));
 }

 void updateApp(){
  ProgressDialog checking=new ProgressDialog(this);
  checking.setMessage("در حال بررسی نسخه جدید خودِ برتر...");
  checking.setCancelable(false);
  checking.show();
  new Thread(()->{
   HttpURLConnection connection=null;
   try{
    URL url=new URL("https://raw.githubusercontent.com/javademorady1354-coder/Khod-Bartar/main/update.json?check="+System.currentTimeMillis());
    connection=(HttpURLConnection)url.openConnection();
    connection.setConnectTimeout(15000);
    connection.setReadTimeout(15000);
    connection.setRequestProperty("Cache-Control","no-cache");
    connection.setRequestProperty("User-Agent","KhodBartar-Android");
    if(connection.getResponseCode()!=HttpURLConnection.HTTP_OK)throw new IOException("دریافت اطلاعات نسخه ناموفق بود.");
    ByteArrayOutputStream output=new ByteArrayOutputStream();
    try(InputStream input=connection.getInputStream()){
     byte[] buffer=new byte[4096];int count;
     while((count=input.read(buffer))!=-1)output.write(buffer,0,count);
    }
    JSONObject info=new JSONObject(output.toString("UTF-8"));
    int latest=info.optInt("versionCode",0);
    String versionName=info.optString("versionName","جدید");
    String apkUrl=info.optString("apkUrl","");
    String notes=info.optString("releaseNotes","");
    int current=getPackageManager().getPackageInfo(getPackageName(),0).versionCode;
    runOnUiThread(()->{
     if(checking.isShowing())checking.dismiss();
     if(latest<=current){
      new AlertDialog.Builder(this).setTitle("خودِ برتر به‌روز است")
       .setMessage("نسخه نصب‌شده برنامه، آخرین نسخه منتشرشده است.")
       .setPositiveButton("باشه",null).show();
      return;
     }
     if(!apkUrl.startsWith("https://")){
      new AlertDialog.Builder(this).setMessage("نشانی دریافت نسخه جدید معتبر نیست.")
       .setPositiveButton("باشه",null).show();return;
     }
     new AlertDialog.Builder(this).setTitle("نسخه جدید آماده است")
      .setMessage("نسخه "+versionName+" آماده دریافت است.\n\n"+notes+"\n\nفایل از داخل برنامه دریافت می‌شود و برای نصب، تأیید اندروید لازم است.")
      .setNegativeButton("بعداً",null)
      .setPositiveButton("دریافت و نصب",(dialog,which)->downloadUpdate(apkUrl))
      .show();
    });
   }catch(Exception e){
    runOnUiThread(()->{
     if(checking.isShowing())checking.dismiss();
     new AlertDialog.Builder(this).setTitle("بررسی به‌روزرسانی انجام نشد")
      .setMessage("اتصال اینترنت یا دریافت اطلاعات نسخه با مشکل روبه‌رو شد. لطفاً کمی بعد دوباره تلاش کن.\n\n"+e.getMessage())
      .setPositiveButton("باشه",null).show();
    });
   }finally{if(connection!=null)connection.disconnect();}
  }).start();
 }

 void downloadUpdate(String apkUrl){
  if(Build.VERSION.SDK_INT>=26&&!getPackageManager().canRequestPackageInstalls()){
   new AlertDialog.Builder(this).setTitle("اجازه نصب نسخه جدید")
    .setMessage("برای نصب نسخه دریافت‌شده، اجازه نصب برنامه از این منبع را در تنظیمات اندروید فعال کن؛ سپس به خودِ برتر برگرد و دوباره به‌روزرسانی را بزن.")
    .setNegativeButton("انصراف",null)
    .setPositiveButton("رفتن به تنظیمات",(d,w)->{
     try{startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,android.net.Uri.parse("package:"+getPackageName())));}
     catch(Exception e){Toast.makeText(this,"باز کردن تنظیمات نصب ممکن نشد.",Toast.LENGTH_LONG).show();}
    }).show();
   return;
  }
  try{
   DownloadManager manager=(DownloadManager)getSystemService(DOWNLOAD_SERVICE);
   DownloadManager.Request request=new DownloadManager.Request(android.net.Uri.parse(apkUrl));
   request.setTitle("به‌روزرسانی خودِ برتر");
   request.setDescription("در حال دریافت نسخه جدید برنامه...");
   request.setMimeType("application/vnd.android.package-archive");
   request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
   request.setDestinationInExternalFilesDir(this,Environment.DIRECTORY_DOWNLOADS,"khod-bartar-update.apk");
   long id=manager.enqueue(request);
   ProgressDialog progress=new ProgressDialog(this);
   progress.setTitle("دریافت نسخه جدید");
   progress.setMessage("لطفاً تا پایان دریافت صبر کن...");
   progress.setCancelable(false);
   progress.setButton(DialogInterface.BUTTON_NEGATIVE,"ادامه در پس‌زمینه",(d,w)->progress.dismiss());
   progress.show();
   Handler handler=new Handler(Looper.getMainLooper());
   Runnable[] checker=new Runnable[1];
   checker[0]=()->{
    DownloadManager.Query query=new DownloadManager.Query().setFilterById(id);
    Cursor cursor=null;
    boolean finished=false;
    try{
     cursor=manager.query(query);
     if(cursor!=null&&cursor.moveToFirst()){
      int status=cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS));
      if(status==DownloadManager.STATUS_SUCCESSFUL){
       finished=true;
       if(progress.isShowing())progress.dismiss();
       android.net.Uri apkUri=manager.getUriForDownloadedFile(id);
       if(apkUri==null)throw new IOException("فایل دریافت‌شده پیدا نشد.");
       Intent install=new Intent(Intent.ACTION_VIEW);
       install.setDataAndType(apkUri,"application/vnd.android.package-archive");
       install.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_GRANT_READ_URI_PERMISSION);
       startActivity(install);
      }else if(status==DownloadManager.STATUS_FAILED){
       finished=true;
       int reason=cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_REASON));
       if(progress.isShowing())progress.dismiss();
       new AlertDialog.Builder(this).setTitle("دریافت ناموفق بود")
        .setMessage("دانلود نسخه جدید کامل نشد. لطفاً اینترنت را بررسی و دوباره تلاش کن.\nکد خطا: "+reason)
        .setPositiveButton("باشه",null).show();
      }else if(progress.isShowing()){
       long total=cursor.getLong(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES));
       long soFar=cursor.getLong(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR));
       if(total>0)progress.setMessage("دریافت نسخه جدید: "+(soFar*100/total)+"٪");
      }
     }
    }catch(Exception e){
     finished=true;
     if(progress.isShowing())progress.dismiss();
     new AlertDialog.Builder(this).setMessage("باز کردن نصب‌کننده اندروید ممکن نشد. فایل دریافت‌شده را می‌توان از اعلان دانلودها باز کرد.\n"+e.getMessage())
      .setPositiveButton("باشه",null).show();
    }finally{if(cursor!=null)cursor.close();}
    if(!finished)handler.postDelayed(checker[0],900);
   };
   handler.postDelayed(checker[0],700);
   Toast.makeText(this,"دریافت نسخه جدید آغاز شد.",Toast.LENGTH_SHORT).show();
  }catch(Exception e){
   new AlertDialog.Builder(this).setMessage("شروع دریافت نسخه جدید ممکن نشد.\n"+e.getMessage())
    .setPositiveButton("باشه",null).show();
  }
 }
 void confirmExit(){
  new AlertDialog.Builder(this).setTitle("خروج از برنامه")
   .setMessage("آیا می‌خواهید از خودِ برتر خارج شوید؟")
   .setNegativeButton("انصراف",null)
   .setPositiveButton("خروج",(d,w)->{
    stopSpeaking();
    if(speech!=null){try{speech.shutdown();}catch(Exception ignored){}speech=null;speechReady=false;}
    if(Build.VERSION.SDK_INT>=21)finishAndRemoveTask();else finishAffinity();
   }).show();
 }


 void hadithLibrary(){
  base("گنجینه حکمت‌ها");
  gap(8);
  para("در این بخش، دو حدیث محوری خودِ برتر را همراه با متن عربی، ترجمه، شرح تفصیلی، پیام‌های تربیتی، داستان‌های آموزشی، تمرین عملی و منابع می‌خوانی. داستان‌ها برای آموزش و اندیشه‌اند و نقل تاریخی یا حدیثی محسوب نمی‌شوند.");
  card("حدیث اول: محاسبه نفس و بیداری","مَنْ حَاسَبَ نَفْسَهُ رَبِحَ؛ از خودشناسی و مراقبت تا فهم و دانایی",green,()->hadithDetail(0));
  card("حدیث دوم: ارزش توانایی و نیکو انجام دادن","قِيمَةُ كُلِّ امْرِئٍ مَا يُحْسِنُهُ؛ کشف استعداد و پرورش توانایی‌ها",gold,()->hadithDetail(1));
  btn("بازگشت به صفحه اصلی",this::home);
 }
 void hadithDetail(int which){
  if(which==0){
   base("حدیث اول؛ محاسبه نفس");
   gap(8);
   para("مَنْ حَاسَبَ نَفْسَهُ رَبِحَ، وَمَنْ غَفَلَ عَنْهَا خَسِرَ، وَمَنْ خَافَ أَمِنَ، وَمَنِ اعْتَبَرَ أَبْصَرَ، وَمَنْ أَبْصَرَ فَهِمَ، وَمَنْ فَهِمَ عَلِمَ.");
   para("ترجمه: هر کس به حساب نفس خویش رسیدگی کند، سود می‌برد؛ و هر کس از آن غافل شود، زیان می‌کند. هر کس مراقب و هوشیار باشد، ایمنی می‌یابد؛ هر کس از حوادث و سرگذشت‌ها عبرت بگیرد، بینا می‌شود؛ هر کس بینا شود، حقیقت را می‌فهمد؛ و هر کس بفهمد، به دانایی می‌رسد.");
   card("۱. مَنْ حَاسَبَ نَفْسَهُ رَبِحَ","هر کس از خود حساب‌کشی کند، سود می‌برد.",green,()->hadithSection(0,0));
   para("شرح: محاسبه نفس یعنی انسان در زمانی آرام، رفتارها، گفتارها، تصمیم‌ها و نیت‌های خود را منصفانه مرور کند. کارهای درست را بشناسد و برای ادامه آن‌ها برنامه داشته باشد؛ خطاها را نیز بدون تحقیر خود بپذیرد و راه جبران و اصلاح را پیدا کند. این کار کمک می‌کند تجربه هر روز به سرمایه‌ای برای فردا تبدیل شود.");
   card("۲. وَمَنْ غَفَلَ عَنْهَا خَسِرَ","هر کس از نفس خود غافل شود، زیان می‌کند.",gold,()->hadithSection(0,1));
   para("شرح: غفلت یعنی انسان بدون توجه به انتخاب‌ها و پیامدهایشان پیش برود؛ اشتباه‌ها را نبیند یا مسئولیت اصلاح آن‌ها را به تعویق بیندازد. نتیجه چنین وضعی می‌تواند تکرار خطاها و از دست رفتن فرصت‌های رشد باشد. توجه به خود، به معنای نگرانی دائمی نیست؛ بلکه یعنی با آگاهی و تعادل زندگی کنیم.");
   card("۳. وَمَنْ خَافَ أَمِنَ","هر کس مراقب و هوشیار باشد، ایمنی می‌یابد.",green,()->hadithSection(0,2));
   para("شرح: مقصود، ترس سازنده و دوراندیشی است؛ یعنی پیش از تصمیم، پیامدهای احتمالی را بسنجیم، حدود و مسئولیت‌ها را بشناسیم و بی‌گدار به آب نزنیم. هوشیاری به ما کمک می‌کند از بسیاری از پشیمانی‌ها پیشگیری کنیم.");
   card("۴. وَمَنِ اعْتَبَرَ أَبْصَرَ","هر کس عبرت بگیرد، بینا می‌شود.",gold,()->hadithSection(0,3));
   para("شرح: عبرت‌آموزی یعنی از تجربه‌های خود و دیگران، از موفقیت‌ها و اشتباه‌ها و از رویدادهای زندگی درس بگیریم. انسان خردمند فقط تماشاگر اتفاقات نیست؛ می‌پرسد چه عاملی باعث آن شد و برای آینده چه نکته‌ای می‌توان آموخت.");
   card("۵. وَمَنْ أَبْصَرَ فَهِمَ","هر کس بینا شود، می‌فهمد.",green,()->hadithSection(0,4));
   para("شرح: بصیرت فراتر از دیدن ظاهر است. فرد می‌کوشد علت‌ها، زمینه‌ها و پیامدهای یک موضوع را بشناسد، شواهد را بررسی کند و زود قضاوت نکند. چنین نگاهی فهم عمیق‌تر و تصمیم سنجیده‌تری به همراه دارد.");
   card("۶. وَمَنْ فَهِمَ عَلِمَ","هر کس بفهمد، دانا می‌شود.",gold,()->hadithSection(0,5));
   para("شرح: دانایی تنها انباشتن اطلاعات نیست. فهم یعنی بتوانیم مطلب را با زبان خود توضیح دهیم، ارتباط آن را با زندگی تشخیص دهیم و در جای درست از آن بهره ببریم. دانشی که به رفتار بهتر و انتخاب درست کمک کند، به رشد انسان نزدیک‌تر است.");
   para("زنجیره رشد در حدیث: محاسبه نفس ← دوری از غفلت ← مراقبت و هوشیاری ← عبرت‌آموزی ← بصیرت ← فهم ← دانایی.");
   para("پیام‌های تربیتی: پیش از قضاوت دیگران خود را بررسی کنیم؛ اشتباه را فرصتی برای یادگیری بدانیم؛ پیش از تصمیم فکر کنیم؛ از تجربه‌ها درس بگیریم؛ ظاهر مسائل را تمام حقیقت ندانیم؛ و آموخته‌ها را به عمل مفید تبدیل کنیم.");
   para("تمرین روزانه: ۱) امروز چه کار خوبی انجام دادم؟ ۲) کدام رفتارم نیاز به اصلاح دارد؟ ۳) امروز از چه اتفاقی درس گرفتم؟ ۴) چه چیزی را بهتر فهمیدم؟ ۵) فردا چه گام کوچک و واقع‌بینانه‌ای برمی‌دارم؟");
   para("منبع: نهج‌البلاغه، حکمت ۲۰۸ در نسخه صبحی صالح؛ وسائل الشیعة، جلد ۱۶، صفحه ۹۷، با ارجاع به نهج‌البلاغه. شماره حکمت در برخی چاپ‌ها متفاوت است.");
  }else{
   base("حدیث دوم؛ شکوفایی توانایی‌ها");
   gap(8);
   para("قِيمَةُ كُلِّ امْرِئٍ مَا يُحْسِنُهُ.");
   para("ترجمه: ارزش و جایگاه هر انسانی به اندازه دانایی، توانایی و کاری است که آن را به‌خوبی می‌داند و انجام می‌دهد.");
   card("۱. شناخت توانایی‌ها","برای پرورش استعداد، ابتدا باید علاقه‌ها و توانایی‌های خود را بشناسیم.",green,()->hadithSection(1,0));
   para("شرح: گاهی توانایی‌های ما آشکارند و گاهی هنوز فرصت کشف پیدا نکرده‌اند. تجربه فعالیت‌های گوناگون، توجه به علاقه‌ها، پرسیدن نظر مربی یا فرد آگاه و بررسی کارهایی که با تمرین در آن‌ها پیشرفت می‌کنیم، به شناخت بهتر ظرفیت‌ها کمک می‌کند.");
   card("۲. آموختن و تمرین","استعداد بدون یادگیری و تمرین، به توانایی پخته تبدیل نمی‌شود.",gold,()->hadithSection(1,1));
   para("شرح: علاقه نقطه آغاز است، اما رشد به آموزش، تمرین پیوسته، صبر و بازبینی نیاز دارد. بهتر است هدف‌های کوچک و شدنی انتخاب کنیم و به جای انتظار برای نتیجه فوری، روند یادگیری خود را دنبال کنیم.");
   card("۳. نیکو انجام دادن کار","کیفیت، دقت، مسئولیت‌پذیری و تلاش برای بهتر شدن اهمیت دارند.",green,()->hadithSection(1,2));
   para("شرح: «ما یُحسِنُه» به آنچه انسان به‌خوبی می‌داند و انجام می‌دهد اشاره دارد. پس فقط دانستن کافی نیست؛ باید آموخته‌ها را با دقت، اخلاق و مسئولیت در عمل به کار بست و از بازخورد برای بهتر شدن استفاده کرد.");
   card("۴. به‌کارگیری توانایی در مسیر خیر","توانایی‌ها زمانی سازنده‌ترند که به خود و دیگران سود برسانند.",gold,()->hadithSection(1,3));
   para("شرح: مهارت و دانش می‌توانند برای حل مسئله، کمک به دیگران، آفرینش اثر مفید و بهتر کردن زندگی به کار روند. رشد فردی وقتی ارزشمندتر می‌شود که با اخلاق، همدلی و مسئولیت همراه باشد.");
   para("پیام‌های تربیتی: خود را دست‌کم نگیریم؛ استعدادهای خود را کشف کنیم؛ برای یادگیری برنامه داشته باشیم؛ از تمرین و اشتباه نهراسیم؛ دانسته‌ها را به مهارت تبدیل کنیم؛ و توانایی‌ها را در راهی مفید به کار ببریم.");
   para("تمرین عملی: ۱) چه کاری را دوست دارم بهتر انجام دهم؟ ۲) کدام توانایی‌ام را کمتر پرورش داده‌ام؟ ۳) برای یادگیری آن به چه منبع یا راهنمایی نیاز دارم؟ ۴) امروز چه تمرین کوچکی انجام می‌دهم؟ ۵) چگونه می‌توانم از این توانایی برای کمک یا ساختن کاری مفید استفاده کنم؟");
   para("نکته مهم: کرامت ذاتی انسان به مهارت، نمره، درآمد یا موفقیت وابسته نیست. این حدیث دعوت به پرورش توانایی‌ها و نیکو انجام دادن کارهاست، نه وسیله‌ای برای رتبه‌بندی یا کم‌ارزش دانستن افراد.");
   para("منبع: نهج‌البلاغه، حکمت ۸۱ در نسخه صبحی صالح. در میراث ادبی، این عبارت در آثاری مانند البیان والتبیین جاحظ و الإعجاز والإيجاز ثعالبی نیز نقل شده است؛ این شواهد نقل ادبی‌اند و نباید آن‌ها را سند حدیثی مستقل با زنجیره راویان معرفی کرد.");
  }
  btn("داستان‌های آموزشی مرتبط",()->hadithStories(which));
  btn("ثبت برداشت و تمرین من",()->saveHadithReflection(which));
  btn("بازگشت به گنجینه حکمت‌ها",this::hadithLibrary);
 }
 void hadithSection(int hadith,int section){
  hadithDetail(hadith);
 }
 void hadithStories(int which){
  base(which==0?"داستان‌های محاسبه نفس":"داستان‌های شکوفایی توانایی");
  gap(8);
  String[][] titles=which==0?new String[][]{{"دفتر کوچک پایان روز","یک تصمیم سنجیده","از اشتباه تا آموختن"}}:new String[][]{{"استعدادی که کشف شد","تمرین‌های کوچک، پیشرفت پیوسته","توانایی در خدمت دیگران"}};
  String[][] bodies=which==0?new String[][]{
   {"دانش‌آموزی تصمیم گرفت هر شب چند دقیقه روزش را مرور کند. او سه چیز می‌نوشت: کار خوبی که انجام داده بود، رفتاری که می‌توانست بهتر انجام دهد و درسی که از یک اتفاق گرفته بود. پس از مدتی متوجه شد بسیاری از اختلاف‌ها با کمی گوش دادن و فکر کردن قابل پیشگیری‌اند. او به جای سرزنش خود، برای روز بعد یک تغییر کوچک انتخاب کرد.","پیام: محاسبه نفس، شناخت منصفانه خود و برنامه‌ریزی برای اصلاح است؛ نه تحقیر و ناامید کردن خویش."},
   {"دوستی در یک گفت‌وگو از حرفی ناراحت شد و خواست فوراً پاسخ تندی بدهد. لحظه‌ای مکث کرد، از خود پرسید نتیجه این پاسخ چیست و تصمیم گرفت ابتدا منظور طرف مقابل را بفهمد. بعد آرام و روشن نظرش را بیان کرد. گفت‌وگو بهتر پیش رفت و او فهمید مراقبت از واکنش‌ها می‌تواند از پشیمانی جلوگیری کند.","پیام: هوشیاری و مکث پیش از تصمیم، بخشی از مراقبت از خویش است."},
   {"فردی در انجام کاری اشتباه کرد. ابتدا ناراحت شد، اما بعد مراحل کار را مرور کرد و فهمید که دستورالعمل را با دقت نخوانده است. او نکته را یادداشت کرد، از فرد آگاه پرسید و دفعه بعد روشش را اصلاح کرد. همان تجربه به فرصتی برای یادگیری تبدیل شد.","پیام: عبرت گرفتن یعنی از تجربه درس بگیریم و قدم بعدی را آگاهانه‌تر برداریم."}
  }:new String[][]{
   {"نوجوانی تصور می‌کرد در هیچ کاری توانایی ویژه‌ای ندارد. در یک فعالیت گروهی متوجه شد از توضیح دادن مطالب به دوستانش لذت می‌برد و آن‌ها نیز بهتر متوجه می‌شوند. با راهنمایی آموزگار، مطالعه و تمرین را آغاز کرد و کم‌کم مهارت آموزش دادن را پرورش داد.","پیام: گاهی استعداد با تجربه کردن و توجه به علاقه‌ها آشکار می‌شود."},
   {"دختری می‌خواست مهارت تازه‌ای بیاموزد، اما از پیشرفت کند خود ناامید می‌شد. تصمیم گرفت هر روز زمان کوتاهی تمرین کند و پایان هفته آنچه آموخته بود مرور کند. پس از مدتی توانست کارهایی را انجام دهد که در آغاز دشوار به نظر می‌رسیدند.","پیام: تمرین منظم و هدف‌های کوچک، یادگیری را به پیشرفت پایدار نزدیک می‌کنند."},
   {"دانش‌آموزی مهارت ساخت کاردستی داشت. او به جای نگه داشتن آموخته‌هایش برای خود، به هم‌کلاسی‌هایش روش ساخت را آموزش داد و با کمک آن‌ها وسیله‌ای کاربردی برای کلاس ساختند. او فهمید توانایی وقتی با همکاری و خیرخواهی همراه شود، اثر بیشتری دارد.","پیام: توانایی‌ها را می‌توان برای حل مسئله و خدمت به دیگران به کار گرفت."}
  };
  for(int i=0;i<3;i++){final int ix=i;card((i+1)+". "+titles[0][i],"داستانی کوتاه برای تأمل و یادگیری",i%2==0?green:gold,()->hadithStoryDetail(which,ix,titles[0][ix],bodies[ix][0],bodies[ix][1]));}
  btn("بازگشت به شرح حدیث",()->hadithDetail(which));
 }
 void hadithStoryDetail(int which,int index,String title,String story,String message){
  base(title);gap(8);para(story);para(message);
  para("برای اندیشیدن: این داستان چه نکته‌ای برای زندگی من دارد؟ در موقعیت مشابه چه انتخابی می‌توانم انجام دهم؟");
  btn("ثبت برداشت من در دفتر تجربه‌ها",()->{EditText e=edit("برداشت و تصمیم خود را بنویسید","",4);new AlertDialog.Builder(this).setTitle("برداشت از داستان").setView(e).setNegativeButton("انصراف",null).setPositiveButton("ذخیره",(d,w)->{JSONArray a=arr("notes");JSONObject n=new JSONObject();try{n.put("title","گنجینه حکمت‌ها: "+title);n.put("body",e.getText().toString());n.put("date",date());a.put(n);save("notes",a);Toast.makeText(this,"برداشت در دفتر تجربه‌ها ذخیره شد.",Toast.LENGTH_SHORT).show();}catch(Exception x){}hadithStories(which);}).show();});
  btn("بازگشت به داستان‌ها",()->hadithStories(which));
 }
 void saveHadithReflection(int which){
  EditText e=edit("پاسخ‌ها و برداشت خود را بنویسید","",5);
  new AlertDialog.Builder(this).setTitle(which==0?"تمرین محاسبه نفس":"تمرین شکوفایی توانایی").setMessage("پاسخ‌هایت را با صداقت و بدون سرزنش خود بنویس.").setView(e).setNegativeButton("انصراف",null).setPositiveButton("ذخیره",(d,w)->{JSONArray a=arr("notes");JSONObject n=new JSONObject();try{n.put("title",which==0?"تمرین حدیث محاسبه نفس":"تمرین حدیث شکوفایی توانایی");n.put("body",e.getText().toString());n.put("date",date());a.put(n);save("notes",a);Toast.makeText(this,"تمرین در دفتر تجربه‌ها ذخیره شد.",Toast.LENGTH_SHORT).show();}catch(Exception x){}hadithDetail(which);}).show();
 }

 JSONObject assetObject(String name){try{java.io.InputStream in=getAssets().open(name);java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream();byte[] b=new byte[4096];int n;while((n=in.read(b))>0)out.write(b,0,n);in.close();return new JSONObject(out.toString("UTF-8"));}catch(Exception e){return new JSONObject();}}
 JSONArray assetArray(String name){try{java.io.InputStream in=getAssets().open(name);java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream();byte[] b=new byte[4096];int n;while((n=in.read(b))>0)out.write(b,0,n);in.close();return new JSONArray(out.toString("UTF-8"));}catch(Exception e){return new JSONArray();}}
 JSONObject findPath(String id){JSONArray p=assetObject("lessons.json").optJSONArray("paths");if(p!=null)for(int i=0;i<p.length();i++){JSONObject x=p.optJSONObject(i);if(x!=null&&id.equals(x.optString("id")))return x;}return new JSONObject();}
 String lessonPathId(JSONObject lesson){JSONArray paths=assetObject("lessons.json").optJSONArray("paths");if(paths!=null)for(int i=0;i<paths.length();i++){JSONObject path=paths.optJSONObject(i);JSONArray ls=path==null?null:path.optJSONArray("lessons");if(ls==null)continue;for(int j=0;j<ls.length();j++){JSONObject item=ls.optJSONObject(j);if(item!=null&&item.optString("id").equals(lesson.optString("id")))return path.optString("id");}}return "self_accountability";}
 void lessonList(String id){JSONObject path=findPath(id);base(path.optString("title","درس‌ها"));gap(8);para("«"+path.optString("hadith","")+"»");JSONArray ls=path.optJSONArray("lessons");if(ls!=null)for(int i=0;i<ls.length();i++){JSONObject l=ls.optJSONObject(i);if(l==null)continue;final JSONObject lesson=l;boolean completed=db.getBoolean("lesson_done_"+l.optString("id"),false);card((i+1)+". "+l.optString("title"),(completed?"✓ آموخته‌شده • ":"در انتظار مطالعه • ")+l.optString("goal"),completed?gold:green,()->lessonDetail(lesson));}btn("بازگشت",this::home);}
 void lessonDetail(JSONObject l){base(l.optString("title","درس"));gap(8);para("هدف درس: "+l.optString("goal"));para(l.optString("body"));JSONArray steps=l.optJSONArray("steps");if(steps!=null){para("تمرین‌های پیشنهادی:");for(int i=0;i<steps.length();i++)para("• "+steps.optString(i));}para("پرسش برای فکرکردن: "+l.optString("exercise"));boolean lessonDone=db.getBoolean("lesson_done_"+l.optString("id"),false);btn(lessonDone?"✓ این درس در مسیر پیشرفت ثبت شده است":"ثبت آموخته‌شدن این درس",()->{db.edit().putBoolean("lesson_done_"+l.optString("id"),true).apply();Toast.makeText(this,"پیشرفت این درس ثبت شد.",Toast.LENGTH_SHORT).show();lessonList(lessonPathId(l));});btn("ثبت در دفتر تجربه‌ها",()->{EditText e=edit("پاسخ یا تجربه خود را بنویسید","",4);new AlertDialog.Builder(this).setTitle("تمرین درس").setView(e).setNegativeButton("انصراف",null).setPositiveButton("ذخیره",(d,w)->{JSONArray a=arr("notes");JSONObject n=new JSONObject();try{n.put("title","تمرین: "+l.optString("title"));n.put("body",e.getText().toString());n.put("date",date());a.put(n);save("notes",a);}catch(Exception x){}new AlertDialog.Builder(this).setMessage("تمرین در دفتر تجربه‌ها ذخیره شد.").setPositiveButton("ادامه",(x,y)->growth()).show();}).show();});btn("بازگشت به درس‌ها",()->lessonList(lessonPathId(l)));}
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