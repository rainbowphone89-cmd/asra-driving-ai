package com.rainbowphone89.asra.live;

import android.os.Looper;
import android.os.SystemClock;
import com.rainbowphone89.asra.KNApplication;
import com.rainbowphone89.asra.search.PlaceCandidate;
import java.util.*;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.android.controller.ActivityController;
import java.lang.reflect.*;
import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BooleanSupplier;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/** Exercises the actual Activity fast path with read/provider boundaries replaced. Never starts media/HTTPS. */
@RunWith(RobolectricTestRunner.class)
@Config(application=KNApplication.class,sdk=34)
public class ConversationMvpLatencyTest {
    public static class Harness extends ConversationActivity {
        volatile int collections=0,finalCalls=0;
        volatile JSONObject lastRequest;
        volatile String selected="first",failure="";
        volatile CountDownLatch arrived,release;
        @Override protected JSONObject collectDriveBundle(long g,String id,ConversationTask.Turn turn,JSONObject initial)throws Exception {
            collections++;long now=System.currentTimeMillis();
            JSONArray rows=new JSONArray();
            for(String candidateId:new String[]{"first","second"})rows.put(new JSONObject().put("provider","KAKAO_LOCAL").put("id",candidateId).put("name",candidateId)
                .put("longitude",128.6).put("latitude",36.8).put("category","공원").put("obtained_at_ms",now).put("duration_seconds",1200).put("distance_m",12000));
            return new JSONObject().put("location",new JSONObject().put("longitude",128.6).put("latitude",36.8).put("accuracy_m",30).put("captured_at_ms",now))
                .put("candidates",rows).put("information_token","signed-fixture").put("checked_at_ms",now);
        }
        @Override protected JSONObject enrichDrive(JSONObject body)throws Exception{return post("/v1/brain/delegate",body);}
        @Override protected JSONObject post(String route,JSONObject body)throws Exception {
            assertEquals("/v1/brain/delegate",route);assertEquals("context_bundle",body.getString("mode"));
            finalCalls++;lastRequest=new JSONObject(body.toString());
            if(arrived!=null)arrived.countDown();if(release!=null&&!release.await(5,TimeUnit.SECONDS))throw new IllegalStateException("test-release");
            if("provider".equals(failure))throw new java.io.IOException("fixture-provider");
            if("incomplete".equals(failure))throw new BrokerFailure(424,null,"INCOMPLETE");
            if("validation".equals(failure))throw new BrokerFailure(424,null,"VALIDATION");
            if("schema".equals(failure))return new JSONObject().put("delegation_id",body.getString("delegation_id"));
            return new JSONObject().put("delegation_id",body.getString("delegation_id")).put("candidate_id","null".equals(failure)?JSONObject.NULL:"different".equals(failure)?"second":selected)
                .put("content","실제 후보 설명").put("tools",new JSONArray());
        }
    }
    /** Actual collectDriveBundle/request construction; only provider/network boundaries are replaced. */
    public static class ReadHarness extends ConversationActivity {
        volatile int collections,finalCalls;
        volatile boolean failWeather;
        volatile JSONObject lastRequest;
        volatile CountDownLatch readsStarted,releaseReads;
        final CountDownLatch weatherStarted=new CountDownLatch(1),weatherBlocked=new CountDownLatch(1);
        @Override protected JSONObject driveLocation(long g,ConversationTask.Turn turn)throws Exception{
            collections++;return new JSONObject().put("longitude",128.6).put("latitude",36.8).put("accuracy_m",30).put("captured_at_ms",System.currentTimeMillis());
        }
        @Override protected JSONObject driveWeatherContext(JSONObject location){return location;}
        @Override protected List<PlaceCandidate> drivePlaces(String query,JSONObject location){
            try{
                assertTrue(weatherStarted.await(5,TimeUnit.SECONDS));
                if(readsStarted!=null)readsStarted.countDown();
                if(releaseReads!=null)assertTrue(releaseReads.await(5,TimeUnit.SECONDS));
            }catch(InterruptedException e){throw new IllegalStateException(e);}
            List<PlaceCandidate> result=new ArrayList<>();
            for(String id:new String[]{"first","second"}){
                PlaceCandidate p=mock(PlaceCandidate.class);when(p.getId()).thenReturn(id);when(p.getName()).thenReturn(id);
                when(p.getLongitude()).thenReturn(128.6);when(p.getLatitude()).thenReturn(36.8);when(p.getCategoryName()).thenReturn("공원");result.add(p);
            }return result;
        }
        @Override protected JSONArray driveEta(JSONObject location,List<PlaceCandidate> places){
            try{JSONArray routes=new JSONArray();for(PlaceCandidate p:places)routes.put(new JSONObject().put("candidate_id",p.getId()).put("duration_seconds",1200).put("distance_m",12000));return routes;}
            catch(Exception e){throw new IllegalStateException(e);}
        }
        @Override protected JSONObject post(String route,JSONObject body)throws Exception{
            if(route.endsWith("/information")){
                weatherStarted.countDown();if(failWeather)throw new BrokerFailure(424,"CONTEXT",null);
                weatherBlocked.await(12,TimeUnit.SECONDS);
                return new JSONObject().put("delegation_id",body.getString("delegation_id")).put("information",new JSONObject().put("available",false)).put("information_token","signed-fixture");
            }
            assertEquals("/v1/brain/delegate",route);finalCalls++;lastRequest=new JSONObject(body.toString());
            assertEquals("context_bundle",body.getString("mode"));assertTrue(body.getJSONArray("history").length()<=12);
            assertTrue(body.has("constraints"));assertTrue(body.has("rejected"));assertTrue(body.getJSONObject("location").has("captured_at_ms"));
            String id=body.getJSONArray("candidates").getJSONObject(0).getString("id");
            return new JSONObject().put("delegation_id",body.getString("delegation_id")).put("candidate_id",id).put("content","현재 날씨는 확인하지 못했지만, 실제 공원 편도 20분이야.").put("tools",new JSONArray());
        }
    }
    private void set(ConversationActivity a,String name,Object value)throws Exception {Field f=ConversationActivity.class.getDeclaredField(name);f.setAccessible(true);f.set(a,value);}
    private Object get(ConversationActivity a,String name)throws Exception {Field f=ConversationActivity.class.getDeclaredField(name);f.setAccessible(true);return f.get(a);}
    private ConversationTask task(ConversationActivity a)throws Exception{return (ConversationTask)get(a,"task");}
    private ConversationSession prepare(ConversationActivity a)throws Exception{
        ConversationSession session=mock(ConversationSession.class);
        when(session.currentLease(anyLong())).thenReturn(new ConversationSession.Lease("lease","session","1234567890abcdef",600000));
        set(a,"session",session);set(a,"resumed",true);
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(5));return session;
    }
    private void say(ConversationActivity a,String id,String request)throws Exception{
        task(a).changed();set(a,"userRequest",request);set(a,"userTalking",false);set(a,"lastUserAudio",SystemClock.elapsedRealtime()-1000);
        set(a,"lastUserDelta",SystemClock.elapsedRealtime()-1000);set(a,"lastInputEndMs",10L);set(a,"transcriptOrdered",true);
        Method m=ConversationActivity.class.getDeclaredMethod("settleDelegation",long.class,String.class,long.class,long.class);m.setAccessible(true);
        m.invoke(a,1L,id,10L,SystemClock.elapsedRealtime());
    }
    private void until(BooleanSupplier done)throws Exception{
        long limit=System.nanoTime()+TimeUnit.SECONDS.toNanos(5);
        while(!done.getAsBoolean()&&System.nanoTime()<limit){Shadows.shadowOf(Looper.getMainLooper()).idle();Thread.sleep(5);}
        assertTrue("background result did not settle",done.getAsBoolean());
    }
    @Test public void freshFirstTurnBindsAndSpeaksWithoutWaitingForWeatherOrSol()throws Exception{
        ActivityController<ReadHarness> controller=Robolectric.buildActivity(ReadHarness.class).create();ReadHarness a=controller.get();
        try{
            ConversationSession session=prepare(a);AtomicInteger spoken=new AtomicInteger();
            doAnswer(v->{assertTrue(v.getArgument(2,String.class).contains("first"));assertTrue(v.getArgument(2,String.class).contains("20분"));spoken.incrementAndGet();return null;}).when(session).commentary(anyLong(),anyString(),anyString());
            say(a,"fresh","오늘 날씨 좋은데 한 시간 정도 드라이브 갈 만한 데 없어?");until(()->spoken.get()==1);
            assertEquals(0,a.finalCalls);assertEquals(1,a.collections);assertEquals("first",task(a).candidate().id);
            assertEquals(1,a.weatherBlocked.getCount());assertNull(a.lastRequest);
        }finally{a.weatherBlocked.countDown();controller.destroy();}
    }
    @Test public void weatherContextRejectedBeforeAdmissionStillBindsAndSpeaksRealPlace()throws Exception{
        ActivityController<ReadHarness> controller=Robolectric.buildActivity(ReadHarness.class).create();ReadHarness a=controller.get();a.failWeather=true;
        try{
            ConversationSession session=prepare(a);AtomicInteger spoken=new AtomicInteger();
            doAnswer(v->{assertTrue(v.getArgument(2,String.class).contains("현재 날씨는 지금 확인하지 못했지만"));spoken.incrementAndGet();return null;}).when(session).commentary(anyLong(),anyString(),anyString());
            say(a,"one","한 시간 정도 드라이브 갈 데 없어?");until(()->spoken.get()==1);
            assertEquals("first",task(a).candidate().id);assertEquals(0,a.finalCalls);
            assertTrue(org.robolectric.shadows.ShadowLog.getLogsForTag("ASRA.MVP").stream().anyMatch(log->log.msg.contains("WEATHER_FAIL=CONTEXT")));
        }finally{a.weatherBlocked.countDown();controller.destroy();}
    }
    @Test public void staleReadCompletionCachesEvidenceButCannotBindSpeakOrNavigateAndNextTurnReusesIt()throws Exception{
        ActivityController<ReadHarness> controller=Robolectric.buildActivity(ReadHarness.class).create();ReadHarness a=controller.get();
        a.readsStarted=new CountDownLatch(3);a.releaseReads=new CountDownLatch(1);
        try{
            ConversationSession session=prepare(a);
            say(a,"old","한 시간 드라이브");assertTrue(a.readsStarted.await(5,TimeUnit.SECONDS));task(a).changed();a.releaseReads.countDown();
            until(()->{try{return get(a,"driveBundle")!=null;}catch(Exception e){throw new AssertionError(e);}});
            assertEquals(0,a.finalCalls);assertNull(task(a).candidate());assertNull(get(a,"navigationTicket"));
            verify(session,never()).commentary(anyLong(),anyString(),anyString());verify(session,never()).close(anyString());
            AtomicInteger spoken=new AtomicInteger();doAnswer(v->{spoken.incrementAndGet();return null;}).when(session).commentary(anyLong(),anyString(),anyString());
            say(a,"new","다른 데 추천해줘.");until(()->spoken.get()==1);
            assertEquals(1,a.collections);assertEquals(0,a.finalCalls);assertEquals("first",task(a).candidate().id);
        }finally{a.releaseReads.countDown();a.weatherBlocked.countDown();controller.destroy();}
    }
    @Test public void firstRejectExplainThenApprovalUsesOneOptionalCallAndExistingOneShotHandoff()throws Exception{
        ActivityController<Harness> controller=Robolectric.buildActivity(Harness.class).create();Harness a=controller.get();
        try{
            ConversationSession session=prepare(a);AtomicInteger commentary=new AtomicInteger();
            doAnswer(v->{commentary.incrementAndGet();return null;}).when(session).commentary(anyLong(),anyString(),anyString());
            say(a,"one","오늘 날씨 좋은데 한 시간 정도 드라이브 갈 만한 데 없어?");until(()->commentary.get()==1);
            assertEquals("first",task(a).candidate().id);assertEquals(0,a.finalCalls);
            a.selected="second";say(a,"two","거긴 많이 가봤어. 다른 데.");until(()->commentary.get()==2);
            assertTrue(task(a).rejected("first"));assertEquals("second",task(a).candidate().id);
            assertEquals(1,a.collections);assertEquals(0,a.finalCalls);
            say(a,"three","거긴 뭐가 좋아?");until(()->commentary.get()==3);
            assertEquals("second",a.lastRequest.getString("current_candidate_id"));assertEquals(1,a.collections);assertEquals(1,a.finalCalls);
            assertEquals(1,a.lastRequest.getJSONArray("candidates").length());assertTrue(a.lastRequest.getBoolean("enrichment_only"));
            assertTrue(a.lastRequest.getJSONArray("constraints").getString(0).contains("한 시간"));
            say(a,"four","좋아. 거기로 가자.");assertEquals(4,commentary.get());assertEquals(1,a.finalCalls);
            when(session.generation()).thenReturn(1L);a.audio(1L,false,true);a.audio(1L,false,false);
            Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(700));
            verify(session,times(1)).close("explicit_close");
            String ticket=(String)get(a,"navigationTicket");assertNotNull(ticket);
            assertEquals("second",ConversationNavigationHandoff.take(ticket,System.currentTimeMillis()).candidate.id);
            a.audio(1L,false,false);Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(1));verify(session,times(1)).close("explicit_close");
        }finally{controller.destroy();}
    }
    private void failedEnrichmentRetainsSpokenRealCandidate(String failure,String marker)throws Exception{
        ActivityController<Harness> controller=Robolectric.buildActivity(Harness.class).create();Harness a=controller.get();a.failure=failure;
        try{
            ConversationSession session=prepare(a);List<String> spoken=new ArrayList<>();
            doAnswer(v->{spoken.add(v.getArgument(2,String.class));return null;}).when(session).commentary(anyLong(),anyString(),anyString());
            say(a,"one","한 시간 정도 드라이브 갈 데 없어?");until(()->spoken.size()==1);
            ConversationTask.Candidate exact=task(a).candidate();assertNotNull(exact);assertEquals(0,a.finalCalls);
            say(a,"explain","거긴 뭐가 좋아?");until(()->spoken.size()==2);
            assertTrue(ConversationTask.same(exact,task(a).candidate()));assertEquals(1,a.finalCalls);assertEquals(1,a.collections);
            assertTrue(spoken.get(1).contains("first"));assertTrue(spoken.get(1).contains("20분"));assertTrue(spoken.get(1).contains("공원"));
            assertTrue(org.robolectric.shadows.ShadowLog.getLogsForTag("ASRA.MVP").stream().anyMatch(log->log.msg.contains("FINAL_FAIL="+marker)));
            assertTrue(org.robolectric.shadows.ShadowLog.getLogsForTag("ASRA.MVP").stream().anyMatch(log->log.msg.contains("FINAL_ENRICHMENT=FALLBACK")));
        }finally{controller.destroy();}
    }
    @Test public void finalProviderFailureFallsBackToBoundRealCandidate()throws Exception{failedEnrichmentRetainsSpokenRealCandidate("provider","PROVIDER");}
    @Test public void finalNullCandidateFallsBackToBoundRealCandidate()throws Exception{failedEnrichmentRetainsSpokenRealCandidate("null","VALIDATION");}
    @Test public void finalSchemaFailureFallsBackToBoundRealCandidate()throws Exception{failedEnrichmentRetainsSpokenRealCandidate("schema","SCHEMA");}
    @Test public void finalIncompleteFallsBackToBoundRealCandidate()throws Exception{failedEnrichmentRetainsSpokenRealCandidate("incomplete","INCOMPLETE");}
    @Test public void finalExplanationValidationFailureFallsBackToBoundRealCandidate()throws Exception{failedEnrichmentRetainsSpokenRealCandidate("validation","VALIDATION");}
    @Test public void finalDifferentCandidateNeverReplacesExactBoundPlace()throws Exception{failedEnrichmentRetainsSpokenRealCandidate("different","VALIDATION");}
    @Test public void finalTimeoutCannotDelayRecommendationOrLoseCurrentCandidate()throws Exception{
        ActivityController<Harness> controller=Robolectric.buildActivity(Harness.class).create();Harness a=controller.get();
        try{
            ConversationSession session=prepare(a);AtomicInteger spoken=new AtomicInteger();doAnswer(v->{spoken.incrementAndGet();return null;}).when(session).commentary(anyLong(),anyString(),anyString());
            say(a,"one","한 시간 드라이브");until(()->spoken.get()==1);assertEquals(0,a.finalCalls);
            a.arrived=new CountDownLatch(1);a.release=new CountDownLatch(1);say(a,"why","거긴 뭐가 좋아?");
            assertTrue(a.arrived.await(5,TimeUnit.SECONDS));until(()->spoken.get()==2);
            assertEquals(1,a.release.getCount());assertEquals("first",task(a).candidate().id);
        }finally{if(a.release!=null)a.release.countDown();controller.destroy();}
    }
    @Test public void staleOptionalExplanationCannotSpeakRebindOrNavigate()throws Exception{
        ActivityController<Harness> controller=Robolectric.buildActivity(Harness.class).create();Harness a=controller.get();
        try{
            ConversationSession session=prepare(a);AtomicInteger spoken=new AtomicInteger();doAnswer(v->{spoken.incrementAndGet();return null;}).when(session).commentary(anyLong(),anyString(),anyString());
            say(a,"one","한 시간 드라이브");until(()->spoken.get()==1);long revision=task(a).candidateRevision();clearInvocations(session);
            a.arrived=new CountDownLatch(1);a.release=new CountDownLatch(1);say(a,"why","거긴 뭐가 좋아?");assertTrue(a.arrived.await(5,TimeUnit.SECONDS));
            task(a).changed();a.release.countDown();
            Field f=ConversationActivity.class.getDeclaredField("BRAIN");f.setAccessible(true);ThreadPoolExecutor pool=(ThreadPoolExecutor)f.get(null);
            until(()->pool.getActiveCount()==0);Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertEquals(revision,task(a).candidateRevision());verify(session,never()).commentary(anyLong(),anyString(),anyString());
            assertNull(get(a,"navigationTicket"));verify(session,never()).close(anyString());
        }finally{if(a.release!=null)a.release.countDown();controller.destroy();}
    }
    @Test public void unboundApprovalNeverCallsBrainOrHandoff()throws Exception{
        ActivityController<Harness> controller=Robolectric.buildActivity(Harness.class).create();Harness a=controller.get();
        try{ConversationSession session=prepare(a);say(a,"one","좋아. 거기로 가자.");
            assertEquals(0,a.collections);assertEquals(0,a.finalCalls);assertNull(get(a,"navigationTicket"));verify(session,never()).close(anyString());
        }finally{controller.destroy();}
    }
}
