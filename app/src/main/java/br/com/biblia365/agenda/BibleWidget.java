package br.com.biblia365.agenda;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.RemoteViews;
public class BibleWidget extends AppWidgetProvider {
static final String TOGGLE="br.com.biblia365.agenda.TOGGLE";
static void refresh(Context c){AppWidgetManager m=AppWidgetManager.getInstance(c);for(int id:m.getAppWidgetIds(new ComponentName(c,BibleWidget.class)))render(c,m,id);}
@Override public void onUpdate(Context c,AppWidgetManager m,int[] ids){for(int id:ids)render(c,m,id);}
@Override public void onReceive(Context c,Intent i){
super.onReceive(c,i);
if(TOGGLE.equals(i.getAction())){
int y=i.getIntExtra("year",-1),day=i.getIntExtra("day",-1);
if(Plan.valid(y)&&y==Plan.year(c)&&day>=0&&day<Plan.days(y)&&day==Plan.focus(c,y))Plan.set(c,y,day,i.getBooleanExtra("value",true));
refresh(c);
}else if(Intent.ACTION_DATE_CHANGED.equals(i.getAction())||Intent.ACTION_TIME_CHANGED.equals(i.getAction())||Intent.ACTION_TIMEZONE_CHANGED.equals(i.getAction()))refresh(c);}
static void render(Context c,AppWidgetManager m,int id){
int y=Plan.year(c),days=Plan.days(y),day=Plan.focus(c,y),count=Plan.count(c,y);boolean done=Plan.done(c,y,day);
RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.widget);
v.setTextViewText(R.id.title,"Bíblia 365 · "+y);
v.setTextViewText(R.id.date,Plan.date(y,day).format(Plan.DATE)+" · Dia "+(day+1)+"/"+days);
v.setTextViewText(R.id.reading,count==days?"Bíblia concluída!":Plan.ref(c,y,day));
v.setTextViewText(R.id.stats,Plan.percent(c,y)+" · "+count+"/"+days+(Plan.late(c,y)>0?" · "+Plan.late(c,y)+" em atraso":""));
v.setProgressBar(R.id.progress,Plan.TOTAL,Plan.read(c,y),false);
v.setTextViewText(R.id.toggle,done?"✓ Concluída · desfazer":"✓ Concluir leitura");
PendingIntent open=PendingIntent.getActivity(c,0,new Intent(c,MainActivity.class),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
v.setOnClickPendingIntent(R.id.title,open);v.setOnClickPendingIntent(R.id.reading,open);v.setOnClickPendingIntent(R.id.stats,open);
Intent toggle=new Intent(c,BibleWidget.class).setAction(TOGGLE).setData(Uri.parse("biblia365://widget/"+id+"/"+y+"/"+day+"/"+!done)).putExtra("year",y).putExtra("day",day).putExtra("value",!done);
v.setOnClickPendingIntent(R.id.toggle,PendingIntent.getBroadcast(c,id,toggle,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE));
m.updateAppWidget(id,v);}
}