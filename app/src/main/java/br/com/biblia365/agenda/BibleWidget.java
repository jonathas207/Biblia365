package br.com.biblia365.agenda;
import android.app.PendingIntent;
import android.appwidget.*;
import android.content.*;
import android.net.Uri;
import android.widget.RemoteViews;
import android.view.View;
import java.time.LocalDate;
public class BibleWidget extends AppWidgetProvider {
static final String TOGGLE="br.com.biblia365.agenda.TOGGLE";
static void refresh(Context c){AppWidgetManager m=AppWidgetManager.getInstance(c);for(int id:m.getAppWidgetIds(new ComponentName(c,BibleWidget.class)))render(c,m,id);}
@Override public void onUpdate(Context c,AppWidgetManager m,int[] ids){for(int id:ids)render(c,m,id);}
@Override public void onReceive(Context c,Intent i){super.onReceive(c,i);if(TOGGLE.equals(i.getAction())){try{PlanStore.mark(c,i.getStringExtra("plan"),i.getIntExtra("revision",-1),LocalDate.parse(i.getStringExtra("date")),i.getBooleanExtra("value",true));}catch(RuntimeException ignored){}refresh(c);}else if(Intent.ACTION_DATE_CHANGED.equals(i.getAction())||Intent.ACTION_TIME_CHANGED.equals(i.getAction())||Intent.ACTION_TIMEZONE_CHANGED.equals(i.getAction())||Intent.ACTION_MY_PACKAGE_REPLACED.equals(i.getAction()))refresh(c);}
static void render(Context c,AppWidgetManager m,int id){ReadingEngine.Schedule p=PlanStore.load(c).current();LocalDate now=LocalDate.now();ReadingEngine.Row r=p.focus(now);boolean complete=p.completed()==p.total();RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.widget);
v.setTextViewText(R.id.title,"Bíblia 365 · "+p.name());
v.setTextViewText(R.id.date,(r==null?now:r.date).format(PlanStore.DATE)+" · "+(r==null?"Sem leitura":r.n()+" versículos"));
v.setTextViewText(R.id.reading,complete?"Plano concluído!":r==null?"Sem leitura programada":ReadingEngine.reference(r.verses,2));
v.setTextViewText(R.id.stats,PlanStore.percent(p)+" · "+p.completed()+"/"+p.total()+(p.late(now)>0?" · "+p.late(now)+" em atraso":""));
v.setProgressBar(R.id.progress,p.total(),p.completed(),false);
PendingIntent open=PendingIntent.getActivity(c,0,new Intent(c,MainActivity.class),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
v.setOnClickPendingIntent(R.id.title,open);v.setOnClickPendingIntent(R.id.reading,open);v.setOnClickPendingIntent(R.id.stats,open);
if(r==null||r.n()==0){v.setTextViewText(R.id.toggle,"Abrir agenda");v.setOnClickPendingIntent(R.id.toggle,open);}else{v.setTextViewText(R.id.toggle,r.done?"✓ Concluída · desfazer":"✓ Concluir leitura");Intent toggle=new Intent(c,BibleWidget.class).setAction(TOGGLE).setData(Uri.parse("biblia365://widget/"+id+"/"+p.id+"/"+p.revision+"/"+r.date+"/"+!r.done)).putExtra("plan",p.id).putExtra("revision",p.revision).putExtra("date",r.date.toString()).putExtra("value",!r.done);v.setOnClickPendingIntent(R.id.toggle,PendingIntent.getBroadcast(c,id,toggle,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE));}m.updateAppWidget(id,v);}
}
