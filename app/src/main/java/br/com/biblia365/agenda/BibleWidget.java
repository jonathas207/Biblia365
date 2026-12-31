package br.com.biblia365.agenda;
import android.app.PendingIntent;
import android.appwidget.*;
import android.content.*;
import android.net.Uri;
import android.os.Build;
import android.view.View;
import android.widget.RemoteViews;
import java.time.LocalDate;
import java.util.*;
public class BibleWidget extends AppWidgetProvider {
static final String TOGGLE="br.com.biblia365.agenda.TOGGLE";
static void refresh(Context c){AppWidgetManager m=AppWidgetManager.getInstance(c);for(int id:m.getAppWidgetIds(new ComponentName(c,BibleWidget.class)))render(c,m,id);}
@Override public void onUpdate(Context c,AppWidgetManager m,int[] ids){for(int id:ids)render(c,m,id);}
@Override public void onAppWidgetOptionsChanged(Context c,AppWidgetManager m,int id,android.os.Bundle options){render(c,m,id);}
@Override public void onReceive(Context c,Intent i){super.onReceive(c,i);if(TOGGLE.equals(i.getAction())){try{ReadingEngine.Schedule p=PlanStore.load(c).find(i.getStringExtra("plan"));LocalDate date=LocalDate.parse(i.getStringExtra("date"));ReadingEngine.Row r=p==null?null:p.focus(LocalDate.now());if(p!=null&&p.active&&p.visible&&r!=null&&r.date.equals(date))PlanStore.mark(c,p.id,i.getIntExtra("revision",-1),date,i.getBooleanExtra("value",true));}catch(RuntimeException ignored){}refresh(c);}else if(Intent.ACTION_DATE_CHANGED.equals(i.getAction())||Intent.ACTION_TIME_CHANGED.equals(i.getAction())||Intent.ACTION_TIMEZONE_CHANGED.equals(i.getAction())||Intent.ACTION_MY_PACKAGE_REPLACED.equals(i.getAction()))refresh(c);}
static PendingIntent open(Context c){return PendingIntent.getActivity(c,0,new Intent(c,MainActivity.class),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);}
static Intent fill(ReadingEngine.Schedule p,ReadingEngine.Row r){return new Intent().putExtra("plan",p.id).putExtra("revision",p.revision).putExtra("date",r.date.toString()).putExtra("value",!r.done);}
static void render(Context c,AppWidgetManager m,int id){PlanStore.State state=PlanStore.load(c);ArrayList<ReadingEngine.Schedule> plans=state.visiblePlans();LocalDate now=LocalDate.now();PendingIntent open=open(c);
WidgetAppearance appearance=new WidgetAppearance(c,id,state);
ReadingEngine.Schedule single=plans.size()==1?plans.get(0):null;ReadingEngine.Row singleRow=single==null?null:single.focus(now);
String singleText=single==null?"":single.completed()==single.total()?"Plano concluído!":singleRow==null||singleRow.n()==0?"Sem leitura programada":appearance.text(singleRow,true,false);
if(single==null||!appearance.singleFits(singleText)){RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.widget_multi);v.setTextViewText(R.id.multi_title,"Bíblia 365 · "+now.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM")));v.setOnClickPendingIntent(R.id.multi_title,open);v.setEmptyView(R.id.multi_list,R.id.multi_empty);v.setOnClickPendingIntent(R.id.multi_empty,open);
Intent service=new Intent(c,PlanWidgetService.class).putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,id).setData(Uri.parse("biblia365://list/"+id));v.setRemoteAdapter(R.id.multi_list,service);
Intent template=new Intent(c,BibleWidget.class).setAction(TOGGLE).setData(Uri.parse("biblia365://multi/"+id));int flags=PendingIntent.FLAG_UPDATE_CURRENT|(Build.VERSION.SDK_INT>=31?PendingIntent.FLAG_MUTABLE:0);v.setPendingIntentTemplate(R.id.multi_list,PendingIntent.getBroadcast(c,id,template,flags));
m.updateAppWidget(id,v);m.notifyAppWidgetViewDataChanged(id,R.id.multi_list);return;}
ReadingEngine.Schedule p=plans.get(0);ReadingEngine.Row r=p.focus(now);RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.widget);
v.setTextViewText(R.id.title,"Bíblia 365 · "+p.name());v.setTextViewText(R.id.date,(r==null?now:r.date).format(PlanStore.DATE)+" · "+(r==null?"Sem leitura":r.n()+" versículos"));v.setTextViewText(R.id.reading,singleText);v.setTextViewTextSize(R.id.reading,android.util.TypedValue.COMPLEX_UNIT_SP,appearance.size(true));v.setTextViewText(R.id.stats,PlanStore.percent(p)+" · "+p.completed()+"/"+p.total()+(p.late(now)>0?" · "+p.late(now)+" em atraso":""));v.setProgressBar(R.id.progress,p.total(),p.completed(),false);
v.setOnClickPendingIntent(R.id.title,open);v.setOnClickPendingIntent(R.id.reading,open);v.setOnClickPendingIntent(R.id.stats,open);
if(r==null||r.n()==0){v.setTextViewText(R.id.toggle,"Abrir agenda");v.setOnClickPendingIntent(R.id.toggle,open);}else{v.setTextViewText(R.id.toggle,r.done?"✓ Concluída · desfazer":"✓ Concluir leitura");Intent toggle=new Intent(c,BibleWidget.class).setAction(TOGGLE).setData(Uri.parse("biblia365://widget/"+id+"/"+p.id+"/"+p.revision+"/"+r.date+"/"+!r.done)).putExtras(fill(p,r));v.setOnClickPendingIntent(R.id.toggle,PendingIntent.getBroadcast(c,id,toggle,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE));}m.updateAppWidget(id,v);}
}
