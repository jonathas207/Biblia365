package br.com.biblia365.agenda;
import android.appwidget.AppWidgetManager;
import android.content.*;
import android.widget.*;
import android.view.View;
import android.util.TypedValue;
import java.time.LocalDate;
import java.util.*;
public class PlanWidgetService extends RemoteViewsService {
 @Override public RemoteViewsFactory onGetViewFactory(Intent i){return new Factory(getApplicationContext(),i.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,0));}
 static class Item {
  final ReadingEngine.Schedule plan;final ReadingEngine.Row row;final String reference;final boolean continuation;
  Item(ReadingEngine.Schedule p,ReadingEngine.Row r,String ref,boolean next){plan=p;row=r;reference=ref;continuation=next;}
 }
 static class Factory implements RemoteViewsFactory {
  final Context c;final int widgetId;ArrayList<Item> items=new ArrayList<>();int style=1;float size=13;
  Factory(Context c,int id){this.c=c;widgetId=id;}
  public void onCreate(){}
  public void onDataSetChanged(){long token=android.os.Binder.clearCallingIdentity();try{
   PlanStore.State s=PlanStore.load(c);ArrayList<ReadingEngine.Schedule> plans=s.visiblePlans();
   style=plans.size()==1?0:s.style;WidgetAppearance a=new WidgetAppearance(c,widgetId,s);size=a.size(false);
   ArrayList<Item> next=new ArrayList<>();LocalDate now=LocalDate.now();
   for(ReadingEngine.Schedule p:plans){ReadingEngine.Row r=p.focus(now);List<String> chunks;
    if(style==2)chunks=Collections.singletonList("");
    else if(p.completed()==p.total())chunks=Collections.singletonList("Plano concluído!");
    else if(r==null||r.n()==0)chunks=Collections.singletonList("Sem leitura hoje");
    else chunks=a.chunks(r,style!=0);
    for(int i=0;i<chunks.size();i++)next.add(new Item(p,r,chunks.get(i),i>0));
   }items=next;
  }finally{android.os.Binder.restoreCallingIdentity(token);}}
  public void onDestroy(){items.clear();}
  public int getCount(){return items.size();}
  public RemoteViews getViewAt(int position){if(position<0||position>=items.size())return null;Item item=items.get(position);ReadingEngine.Schedule p=item.plan;ReadingEngine.Row r=item.row;
   if(item.continuation){RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.widget_row_continuation);v.setTextViewText(R.id.cont_ref,item.reference);v.setTextViewTextSize(R.id.cont_ref,TypedValue.COMPLEX_UNIT_SP,size);return v;}
   RemoteViews v=new RemoteViews(c.getPackageName(),style==0?R.layout.widget_row_detail:R.layout.widget_row);
   v.setTextViewText(R.id.row_name,p.name());v.setTextViewText(R.id.row_day,p.completed()==p.total()?"Concluído":LocalDate.now().isAfter(p.end)?"Prazo encerrado":r==null?"Sem leitura":r.date.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM"))+" · "+r.n()+" vers.");v.setTextViewText(R.id.row_percent,PlanStore.percent(p));v.setProgressBar(R.id.row_progress,p.total(),p.completed(),false);
   v.setViewVisibility(R.id.row_ref,style==2?View.GONE:View.VISIBLE);v.setTextViewText(R.id.row_ref,item.reference);v.setTextViewTextSize(R.id.row_ref,TypedValue.COMPLEX_UNIT_SP,size);
   boolean can=p.completed()<p.total()&&!LocalDate.now().isBefore(p.start);v.setViewVisibility(R.id.row_check,can?View.VISIBLE:View.INVISIBLE);
   if(can){v.setTextViewText(R.id.row_check,style==0?"Registrar leitura":"↗");v.setInt(R.id.row_check,"setBackgroundResource",R.drawable.widget_check_bg);v.setTextColor(R.id.row_check,0xffB7D5BD);v.setContentDescription(R.id.row_check,"Registrar leitura de "+p.name());v.setOnClickFillInIntent(R.id.row_check,BibleWidget.fill(p,r));}
   return v;
  }
  public RemoteViews getLoadingView(){return null;}public int getViewTypeCount(){return 3;}public long getItemId(int p){return p;}public boolean hasStableIds(){return false;}
 }
}
