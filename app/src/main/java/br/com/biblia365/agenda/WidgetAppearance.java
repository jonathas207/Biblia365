package br.com.biblia365.agenda;

import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.os.Bundle;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.text.Layout;
import android.util.TypedValue;
import java.util.*;

/** Chooses a readable layout for each widget instance. */
final class WidgetAppearance {
 final Context context; final int width,height,abbr,font,layout;
 WidgetAppearance(Context c,int id,PlanStore.State state){
  context=c;Bundle options=AppWidgetManager.getInstance(c).getAppWidgetOptions(id);
  width=Math.max(120,options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH,250));
  height=Math.max(100,options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT,150));
  abbr=state.abbr;font=state.font;layout=state.refLayout;
 }
 float size(boolean single){if(font==1)return 11;if(font==2)return 14;if(font==3)return 17;return width<250?12:single?15:13;}
 int usable(boolean sideButton){return Math.max(64,width-36-(sideButton?50:0));}
 int measure(String s,float sp,int dp){TextPaint p=new TextPaint(android.graphics.Paint.ANTI_ALIAS_FLAG);p.setTextSize(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP,sp,context.getResources().getDisplayMetrics()));int px=Math.max(1,Math.round(dp*context.getResources().getDisplayMetrics().density));return StaticLayout.Builder.obtain(s,0,s.length(),p,px).setAlignment(Layout.Alignment.ALIGN_NORMAL).setIncludePad(false).build().getLineCount();}
 List<String> parts(ReadingEngine.Row r,boolean single,boolean sideButton){
  List<String> full=WidgetReferences.parts(r.verses,false);if(abbr==2)return full;if(abbr==1)return WidgetReferences.parts(r.verses,true);
  // Keep full names for short, readable references; abbreviate crowded references.
  return measure(WidgetReferences.join(full,false),size(single),usable(sideButton))>1||full.size()>1?WidgetReferences.parts(r.verses,true):full;
 }
 boolean lines(List<String> parts,boolean single,boolean sideButton){
  if(layout==0)return false;if(layout==1)return true;
  return parts.size()>1&&width>=280&&height>=200;
 }
 String text(ReadingEngine.Row r,boolean single,boolean sideButton){
  List<String> p=parts(r,single,sideButton);return WidgetReferences.join(p,lines(p,single,sideButton));
 }
 boolean singleFits(String text){
  float sp=size(true);float scale=context.getResources().getDisplayMetrics().scaledDensity/context.getResources().getDisplayMetrics().density;
  int lines=measure(text,sp,usable(false));
  // Conservative allowance for title, date, progress, button and launcher padding.
  return height>=Math.ceil(72+48*Math.max(1,scale)+lines*sp*1.45*Math.max(1,scale));
 }
 List<String> chunks(ReadingEngine.Row r,boolean sideButton){
  List<String> p=parts(r,false,sideButton);boolean lines=lines(p,false,sideButton);float sp=size(false);
  float scale=context.getResources().getDisplayMetrics().scaledDensity/context.getResources().getDisplayMetrics().density;
  int maxLines=Math.max(1,Math.min(4,(int)((height-82)/(sp*1.45*Math.max(1,scale)))));
  return WidgetReferences.chunks(p,lines,s->measure(s,sp,usable(sideButton))<=maxLines);
 }
}
