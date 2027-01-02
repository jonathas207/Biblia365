package br.com.biblia365.agenda;
import org.junit.Test;
import static org.junit.Assert.*;
import org.json.*;
import java.time.LocalDate;
import java.util.*;
public class AdaptiveBackupTest {
 @Test public void legacyAndNewBackup()throws Exception{
  LocalDate a=LocalDate.of(2027,1,1);ReadingEngine.Schedule p=ReadingEngine.generate(ReadingEngine.books(0,66),a,a.plusDays(364),true);p.rows.get(a).done=true;p.rows.get(a.plusDays(4)).done=true;p=ReadingAdvance.apply(p,ReadingAdvance.byCount(p,-1,7),a,p.end);BitSet expected=p.read();
  PlanStore.State state=new PlanStore.State();state.plans.add(p);state.active=p.id;state.abbr=1;
  JSONObject json=new JSONObject(PlanStore.exportState(state));json.put("format",5);JSONObject item=json.getJSONArray("plans").getJSONObject(0);for(String k:new String[]{"adaptive","unit","plannedFrom","lastLogged","undoPrevious","lastAdded","daySuggestion","history"})item.remove(k);
  PlanStore.State imported=PlanStore.parse(json.toString(),false);assertTrue(PlanStore.prepare(imported,a));ReadingEngine.Schedule m=imported.current();assertEquals(expected,m.read());assertTrue(m.adaptive);assertEquals(2,m.unit);assertEquals(2,m.history.size());PlanStore.validate(m);
  BitSet extra=ReadingAdvance.byCount(m,-1,40);ReadingEngine.Schedule q=AdaptiveEngine.record(m,extra,a,m.end);imported.plans.set(0,q);PlanStore.State r=PlanStore.parse(PlanStore.exportState(imported),false);assertEquals(q.read(),r.current().read());assertEquals(q.history,r.current().history);assertEquals(q.lastAdded,r.current().lastAdded);assertEquals(q.plannedFrom,r.current().plannedFrom);assertEquals(1,r.abbr);PlanStore.validate(r.current());
  assertEquals(m.read(),AdaptiveEngine.undo(r.current(),a).read());
 }
}
