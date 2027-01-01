package br.com.biblia365.agenda;
import org.junit.Test;
import static org.junit.Assert.*;
import org.json.*;
import java.time.LocalDate;
import java.util.*;
public class AdvanceBackupTest {
 @Test public void oldBackupAndNewRoundTrip() throws Exception {
  LocalDate start=LocalDate.of(2027,1,1);ReadingEngine.Schedule p=ReadingEngine.generate(ReadingEngine.books(0,66),start,start.plusDays(364),true);
  p.rows.get(start).done=true;
  PlanStore.State s=new PlanStore.State();s.plans.add(p);s.active=p.id;s.abbr=1;s.font=3;
  JSONObject old=new JSONObject(PlanStore.exportState(s));old.put("format",4);old.getJSONArray("plans").getJSONObject(0).remove("advanced");
  PlanStore.State migrated=PlanStore.parse(old.toString(),false);ReadingEngine.Schedule m=migrated.current();assertEquals(p.read(),m.read());assertTrue(m.advanced.isEmpty());
  BitSet extra=ReadingAdvance.byCount(m,-1,250);ReadingEngine.Schedule advanced=ReadingAdvance.apply(m,extra,start,p.end);migrated.plans.set(0,advanced);
  PlanStore.State restored=PlanStore.parse(PlanStore.exportState(migrated),false);assertEquals(advanced.advanced,restored.current().advanced);assertEquals(advanced.read(),restored.current().read());assertEquals(advanced.end,restored.current().end);assertEquals(1,restored.abbr);assertEquals(3,restored.font);assertEquals(advanced.groups,restored.current().groups);assertEquals(advanced.rows.size(),restored.current().rows.size());
  PlanStore.validate(restored.current());
 }
 @Test(expected=IllegalArgumentException.class) public void rejectsDoubleCount() throws Exception {
  LocalDate a=LocalDate.of(2027,1,1);ReadingEngine.Schedule p=ReadingEngine.generate(ReadingEngine.books(0,1),a,a.plusDays(30),false);
  p.advanced.set(0);PlanStore.validate(p);
 }
}
