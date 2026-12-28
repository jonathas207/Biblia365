package br.com.biblia365.agenda;
import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.Year;
import java.time.temporal.ChronoUnit;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
final class Plan {
static final int TOTAL=31102, FIRST=2027, LAST=9999;
static final Locale PT=new Locale("pt","BR");
static final DateTimeFormatter DATE=DateTimeFormatter.ofPattern("dd/MM/yyyy",PT);
private static JSONArray common, leap;
static int days(int y){return Year.isLeap(y)?366:365;}
static boolean valid(int y){return y>=FIRST&&y<=LAST;}
static synchronized JSONArray rows(Context c,int y){
boolean b=days(y)==366;JSONArray data=b?leap:common;
if(data==null) try(InputStream in=c.getAssets().open("plan"+days(y)+".json"); ByteArrayOutputStream out=new ByteArrayOutputStream()){
byte[] buf=new byte[4096]; int n; while((n=in.read(buf))!=-1)out.write(buf,0,n);
data=new JSONArray(new String(out.toByteArray(),StandardCharsets.UTF_8));
if(data.length()!=days(y))throw new IllegalStateException("Cronograma inválido");
if(b)leap=data;else common=data;}catch(Exception e){throw new IllegalStateException(e);}
return data;}
static String ref(Context c,int y,int i){return rows(c,y).optJSONObject(i).optString("ref");}
static int verses(Context c,int y,int i){return rows(c,y).optJSONObject(i).optInt("n");}
static LocalDate date(int y,int i){return LocalDate.of(y,1,1).plusDays(i);}
static long rawToday(int y){return ChronoUnit.DAYS.between(date(y,0),LocalDate.now());}
static int currentYear(){return Math.max(FIRST,LocalDate.now().getYear());}
static SharedPreferences prefs(Context c){return c.getSharedPreferences("local_progress",Context.MODE_PRIVATE);}
static int year(Context c){int y=prefs(c).getInt("selected_year",0);return valid(y)?y:currentYear();}
static boolean auto(Context c){return !valid(prefs(c).getInt("selected_year",0));}
static void select(Context c,int y){prefs(c).edit().putInt("selected_year",valid(y)?y:0).commit();}
static String key(int y,int i){return "y"+y+"_day_"+i;}
static synchronized void migrate(Context c){
SharedPreferences p=prefs(c);if(p.getBoolean("migrated_v2",false))return;
SharedPreferences.Editor e=p.edit();for(int i=0;i<365;i++){if(p.getBoolean("day_"+i,false)&&!p.contains(key(FIRST,i)))e.putBoolean(key(FIRST,i),true);e.remove("day_"+i);}e.putBoolean("migrated_v2",true).commit();}
static boolean done(Context c,int y,int i){migrate(c);return prefs(c).getBoolean(key(y,i),false);}
static void set(Context c,int y,int i,boolean value){if(valid(y)&&i>=0&&i<days(y)){migrate(c);prefs(c).edit().putBoolean(key(y,i),value).commit();}}
static void reset(Context c,int y){migrate(c);SharedPreferences.Editor e=prefs(c).edit();for(int i=0;i<days(y);i++)e.remove(key(y,i));e.commit();}
static int count(Context c,int y){int n=0;for(int i=0;i<days(y);i++)if(done(c,y,i))n++;return n;}
static int read(Context c,int y){int n=0;for(int i=0;i<days(y);i++)if(done(c,y,i))n+=verses(c,y,i);return n;}
static int late(Context c,int y){int n=0;for(int i=0;i<Math.min(days(y),rawToday(y));i++)if(!done(c,y,i))n++;return n;}
static int next(Context c,int y){for(int i=0;i<days(y);i++)if(!done(c,y,i))return i;return -1;}
static int focus(Context c,int y){long d=rawToday(y);if(d<0||d>=days(y)){int next=next(c,y);return next<0?days(y)-1:next;}return (int)d;}
static String focusLabel(int y){long d=rawToday(y);return d<0?"Leitura antecipada":d>=days(y)?"Agenda do ano":"Leitura de hoje";}
static String percent(Context c,int y){return String.format(PT,"%.2f%%",100.0*read(c,y)/TOTAL);}
}