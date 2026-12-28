package br.com.biblia365.agenda;
import android.app.Activity;
import android.app.AlertDialog;
import android.appwidget.AppWidgetManager;
import android.content.ClipData;
import android.content.ComponentName;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.*;
public class MainActivity extends Activity {
final int BG=0xffF5F6F2,INK=0xff202923,GREEN=0xff38654C,MUTED=0xff53645A;
final String[] MONTHS={"Janeiro","Fevereiro","Março","Abril","Maio","Junho","Julho","Agosto","Setembro","Outubro","Novembro","Dezembro"};
LinearLayout list; TextView progressLabel,stats,daily,subtitle; ProgressBar progress; Button toggle,yearButton; Spinner months; int month,year;
int dp(float x){return Math.round(x*getResources().getDisplayMetrics().density);}
TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(null,Typeface.BOLD);return t;}
LinearLayout vertical(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
GradientDrawable rounded(int color){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(16));return d;}
void add(LinearLayout p,View v,int top){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(top);p.addView(v,lp);}
Button button(String s){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTextColor(Color.WHITE);b.setBackground(rounded(GREEN));b.setMinHeight(dp(44));return b;}
void pair(LinearLayout root,Button first,Button second){LinearLayout r=new LinearLayout(this);add(root,r,8);LinearLayout.LayoutParams a=new LinearLayout.LayoutParams(0,-2,1);a.rightMargin=dp(4);r.addView(first,a);LinearLayout.LayoutParams b=new LinearLayout.LayoutParams(0,-2,1);b.leftMargin=dp(4);r.addView(second,b);}
@Override public void onCreate(Bundle state){super.onCreate(state);Plan.migrate(this);year=Plan.year(this);month=state==null?Plan.date(year,Plan.focus(this,year)).getMonthValue()-1:state.getInt("month",0);
getWindow().setStatusBarColor(INK);getWindow().setNavigationBarColor(INK);
ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(BG);setContentView(scroll);
LinearLayout root=vertical();root.setPadding(dp(18),dp(16),dp(18),dp(18));scroll.addView(root);
add(root,text("Bíblia 365",27,INK,true),0);subtitle=text("",14,MUTED,false);add(root,subtitle,2);
yearButton=button("");Button reset=button("Reiniciar ano");pair(root,yearButton,reset);yearButton.setOnClickListener(v->chooseYear());reset.setOnClickListener(v->resetYear());
LinearLayout summary=vertical();summary.setPadding(dp(14),dp(12),dp(14),dp(12));summary.setBackground(rounded(Color.WHITE));add(root,summary,12);
progressLabel=text("",25,GREEN,true);add(summary,progressLabel,0);
progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);progress.setMax(Plan.TOTAL);progress.setProgressTintList(ColorStateList.valueOf(GREEN));add(summary,progress,4);
stats=text("",13,MUTED,false);add(summary,stats,4);
daily=text("",16,INK,true);add(summary,daily,10);toggle=button("");add(summary,toggle,8);toggle.setOnClickListener(v->{int y=Plan.year(this),d=Plan.focus(this,y);Plan.set(this,y,d,!Plan.done(this,y,d));update();});
Button share=button("Compartilhar app"),pin=button("Adicionar widget");pair(root,share,pin);share.setOnClickListener(v->share());pin.setOnClickListener(v->pin());
add(root,text("Agenda mensal",18,INK,true),16);
months=new Spinner(this);ArrayAdapter<String> adapter=new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,MONTHS);months.setAdapter(adapter);months.setSelection(month);add(root,months,5);
list=vertical();add(root,list,4);
months.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){public void onItemSelected(AdapterView<?> p,View v,int i,long id){month=i;renderList();}public void onNothingSelected(AdapterView<?> p){}});
update();}
@Override protected void onSaveInstanceState(Bundle b){super.onSaveInstanceState(b);b.putInt("month",month);}
@Override protected void onResume(){super.onResume();if(list!=null)update();}
void chooseYear(){
EditText input=new EditText(this);input.setInputType(InputType.TYPE_CLASS_NUMBER);input.setSingleLine(true);input.setText(String.valueOf(year));input.selectAll();
LinearLayout box=vertical();box.setPadding(dp(24),dp(8),dp(24),0);add(box,text("Escolha um ano a partir de 2027 ou acompanhe automaticamente o ano atual. O histórico fica no aparelho.",14,MUTED,false),0);add(box,input,8);
AlertDialog d=new AlertDialog.Builder(this).setTitle("Ano da leitura").setView(box).setNegativeButton("Cancelar",null).setNeutralButton("Automático",(a,b)->changeYear(0)).setPositiveButton("Selecionar",null).create();
d.setOnShowListener(v->d.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(w->{try{int y=Integer.parseInt(input.getText().toString());if(!Plan.valid(y))throw new NumberFormatException();changeYear(y);d.dismiss();}catch(NumberFormatException e){input.setError("Informe um ano entre 2027 e 9999");}}));d.show();}
void changeYear(int y){Plan.select(this,y);year=Plan.year(this);month=Plan.date(year,Plan.focus(this,year)).getMonthValue()-1;months.setSelection(month);update();}
void resetYear(){final int y=year;new AlertDialog.Builder(this).setTitle("Reiniciar "+y+"?").setMessage("Apagar todas as marcações de "+y+" e voltar a 0%? Os outros anos não serão alterados. Esta ação não pode ser desfeita.").setNegativeButton("Cancelar",null).setPositiveButton("Reiniciar",(d,w)->{Plan.reset(this,y);update();}).show();}
void update(){int selected=Plan.year(this);if(selected!=year){year=selected;month=Plan.date(year,Plan.focus(this,year)).getMonthValue()-1;months.setSelection(month);}int days=Plan.days(year),count=Plan.count(this,year),day=Plan.focus(this,year);
subtitle.setText(year+" · Gênesis a Apocalipse · "+days+" dias");yearButton.setText("Ano: "+year+(Plan.auto(this)?" · auto":""));progressLabel.setText(Plan.percent(this,year)+" da Bíblia");progress.setProgress(Plan.read(this,year));stats.setText(count+"/"+days+" dias · "+Plan.read(this,year)+" versículos · "+Plan.late(this,year)+" em atraso");daily.setText(count==days?"Parabéns! Bíblia concluída.":Plan.focusLabel(year)+" · "+Plan.date(year,day).format(Plan.DATE)+"\n"+Plan.ref(this,year,day));toggle.setText(Plan.done(this,year,day)?"✓ Concluída · desfazer":"✓ Concluir leitura");renderList();BibleWidget.refresh(this);}
void renderList(){if(list==null)return;list.removeAllViews();final int y=year;for(int i=0;i<Plan.days(y);i++){if(Plan.date(y,i).getMonthValue()!=month+1)continue;final int day=i;CheckBox cb=new CheckBox(this);cb.setText(Plan.date(y,i).format(Plan.DATE)+" · "+Plan.verses(this,y,i)+" versículos\n"+Plan.ref(this,y,i));cb.setTextColor(INK);cb.setTextSize(15);cb.setPadding(0,dp(9),0,dp(9));cb.setButtonTintList(ColorStateList.valueOf(GREEN));cb.setChecked(Plan.done(this,y,i));list.addView(cb,new LinearLayout.LayoutParams(-1,-2));View line=new View(this);line.setBackgroundColor(0xffDDE2DD);list.addView(line,new LinearLayout.LayoutParams(-1,dp(1)));cb.setOnCheckedChangeListener((v,checked)->{Plan.set(this,y,day,checked);update();});}}
void pin(){AppWidgetManager m=AppWidgetManager.getInstance(this);if(m.isRequestPinAppWidgetSupported()){boolean sent=m.requestPinAppWidget(new ComponentName(this,BibleWidget.class),null,null);if(sent)return;}Toast.makeText(this,"Pressione a tela inicial, escolha Widgets e procure Bíblia 365.",Toast.LENGTH_LONG).show();}
void share(){Uri uri=Uri.parse("content://br.com.biblia365.agenda.apk/Biblia365.apk");Intent send=new Intent(Intent.ACTION_SEND);send.setType("application/vnd.android.package-archive");send.putExtra(Intent.EXTRA_STREAM,uri);send.setClipData(ClipData.newRawUri("Bíblia 365",uri));send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);startActivity(Intent.createChooser(send,"Compartilhar Bíblia 365"));}
}