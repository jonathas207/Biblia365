package br.com.biblia365.agenda;
import android.content.*;
import android.widget.*;
import android.view.View;
import java.time.LocalDate;
import java.util.*;
public class PlanWidgetService extends RemoteViewsService {
@Override public RemoteViewsFactory onGetViewFactory(Intent i){return new Factory(getApplicationContext());}
static class Factory implements RemoteViewsFactory {
final Context c;ArrayList<ReadingEngine.Schedule> plans=new ArrayList<>();int style=1;Factory(Context c){this.c=c;}
public void onCreate(){}
public void onDataSetChanged(){long token=android.os.Binder.clearCallingIdentity();try{PlanStore.State s=PlanStore.load(c);plans=s.visiblePlans();style=s.style;}finally{android.os.Binder.restoreCallingIdentity(token);}}
public void onDestroy(){plans.clear();}
public int getCount(){return plans.size();}
public RemoteViews getViewAt(int position){if(position<0||position>=plans.size())return null;ReadingEngine.Schedule p=plans.get(position);ReadingEngine.Row r=p.focus(LocalDate.now());RemoteViews v=new RemoteViews(c.getPackageName(),style==0?R.layout.widget_row_detail:R.layout.widget_row);
v.setTextViewText(R.id.row_name,p.name());v.setTextViewText(R.id.row_percent,PlanStore.percent(p));v.setProgressBar(R.id.row_progress,p.total(),p.completed(),false);
v.setViewVisibility(R.id.row_ref,style==2?View.GONE:View.VISIBLE);v.setTextViewText(R.id.row_ref,p.completed()==p.total()?"Plano concluído!":r==null||r.n()==0?"Sem leitura hoje":ReadingEngine.reference(r.verses,2));
boolean can=r!=null&&r.n()>0;v.setViewVisibility(R.id.row_check,can?View.VISIBLE:View.INVISIBLE);if(can){v.setTextViewText(R.id.row_check,style==0?(r.done?"✓ Concluída · desfazer":"✓ Concluir leitura"):(r.done?"✓":"○"));v.setInt(R.id.row_check,"setBackgroundResource",r.done?R.drawable.button_bg:R.drawable.widget_check_bg);v.setTextColor(R.id.row_check,r.done?0xff202923:0xffB7D5BD);v.setContentDescription(R.id.row_check,(r.done?"Desfazer leitura de ":"Concluir leitura de ")+p.name());v.setOnClickFillInIntent(R.id.row_check,BibleWidget.fill(p,r));}return v;}
public RemoteViews getLoadingView(){return null;}public int getViewTypeCount(){return 2;}public long getItemId(int p){return p>=0&&p<plans.size()?plans.get(p).id.hashCode():p;}public boolean hasStableIds(){return true;}
}
}
