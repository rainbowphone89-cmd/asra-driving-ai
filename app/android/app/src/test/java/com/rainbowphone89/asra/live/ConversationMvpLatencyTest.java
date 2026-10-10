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
        volatile int[] durationSeconds={1200,1200};
        @Override protected JSONObject collectDriveBundle(long g,String id,ConversationTask.Turn turn,JSONObject initial)throws Exception {
            collections++;long now=System.currentTimeMillis();
            JSONArray rows=new JSONArray();
            for(int i=0;i<durationSeconds.length;i++){String candidateId=new String[]{"first","second","third"}[i];rows.put(new JSONObject().put("provider","KAKAO_LOCAL").put("id",candidateId).put("name",candidateId)
                .put("longitude",128.6).put("latitude",36.8).put("category","공원").put("obtained_at_ms",now).put("duration_seconds",durationSeconds[i]).put("distance_m",12000));}
            return new JSONObject().put("location",new JSONObject().put("longitude",128.6).put("latitude",36.8).put("accuracy_m",30).put("captured_at_ms",now))
                .put("candidates",rows).put("information_token","signed-fixture").put("checked_at_ms",now);
        }
        @Override protected JSONObject post(String route,JSONObject body){
            finalCalls++;lastRequest=body;throw new AssertionError("No Brain/optional enrichment request is permitted on these local paths");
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
    public static class RelevanceHarness extends ReadHarness {
        volatile boolean onlyUnrelated=false;
        volatile int etaCalls=0;
        @Override protected List<PlaceCandidate> drivePlaces(String query,JSONObject location){
            List<PlaceCandidate> rows=new ArrayList<>();
            for(String id:onlyUnrelated?new String[]{"salon"}:new String[]{"salon","park","forest"}){
                PlaceCandidate p=mock(PlaceCandidate.class);when(p.getId()).thenReturn(id);
                when(p.getName()).thenReturn(id.equals("salon")?query+"미용실":id.equals("park")?"실제 공원":"실제 수목원");
                when(p.getCategoryName()).thenReturn(id.equals("salon")?"가정,생활 > 미용 > 미용실":id.equals("park")?"공원":"수목원");
                when(p.getCategoryGroupCode()).thenReturn("");when(p.getCategoryGroupName()).thenReturn("");
                when(p.getLongitude()).thenReturn(128.6);when(p.getLatitude()).thenReturn(36.8);rows.add(p);
            }return rows;
        }
        @Override protected JSONArray driveEta(JSONObject location,List<PlaceCandidate> places){
            etaCalls++;for(PlaceCandidate p:places)assertNotEquals("salon",p.getId());
            return super.driveEta(location,places);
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
    @Test public void firstRejectExplainThenNaturalApprovalUsesZeroBrainCallsAndExistingOneShotHandoff()throws Exception{
        ActivityController<Harness> controller=Robolectric.buildActivity(Harness.class).create();Harness a=controller.get();
        try{
            ConversationSession session=prepare(a);AtomicInteger commentary=new AtomicInteger();
            doAnswer(v->{commentary.incrementAndGet();return null;}).when(session).commentary(anyLong(),anyString(),anyString());
            say(a,"one","오늘 날씨 좋은데 한 시간 정도 드라이브 갈 만한 데 없어?");until(()->commentary.get()==1);
            assertEquals("first",task(a).candidate().id);assertEquals(0,a.finalCalls);
            say(a,"two","거긴 많이 가봤어. 다른 데.");until(()->commentary.get()==2);
            assertTrue(task(a).rejected("first"));assertEquals("second",task(a).candidate().id);
            assertEquals(1,a.collections);assertEquals(0,a.finalCalls);
            ConversationTask.Candidate exact=task(a).candidate();long revision=task(a).candidateRevision();
            say(a,"three","거긴 뭐가 좋아?");assertEquals(3,commentary.get());
            assertSame(exact,task(a).candidate());assertEquals(revision,task(a).candidateRevision());
            assertEquals(1,a.collections);assertEquals(0,a.finalCalls);assertNull(a.lastRequest);
            assertTrue(((Deque<String>)get(a,"constraints")).getFirst().contains("한 시간"));
            say(a,"four","좋아. 그럼 거기로 가자.");assertEquals(4,commentary.get());assertEquals(0,a.finalCalls);
            // Approval publishes synchronously; no assistant audio/transcript/playback callback.
            verify(session,times(1)).close("explicit_close");
            String ticket=(String)get(a,"navigationTicket");assertNotNull(ticket);
            assertEquals("second",ConversationNavigationHandoff.take(ticket,System.currentTimeMillis()).candidate.id);
            when(session.generation()).thenReturn(1L);a.audio(1L,false,false);a.audio(1L,false,true);
            say(a,"four","좋아. 그럼 거기로 가자.");
            Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(1));verify(session,times(1)).close("explicit_close");
            assertNull(ConversationNavigationHandoff.take(ticket,System.currentTimeMillis()));
        }finally{controller.destroy();}
    }
    @Test public void localExplanationIsImmediateVerifiedAndDoesNotRebindTheCandidate()throws Exception{
        ActivityController<Harness> controller=Robolectric.buildActivity(Harness.class).create();Harness a=controller.get();
        try{
            ConversationSession session=prepare(a);List<String> spoken=new ArrayList<>();
            doAnswer(v->{spoken.add(v.getArgument(2,String.class));return null;}).when(session).commentary(anyLong(),anyString(),anyString());
            say(a,"one","한 시간 정도 드라이브 갈 데 없어?");until(()->spoken.size()==1);
            ConversationTask.Candidate exact=task(a).candidate();long revision=task(a).candidateRevision();
            long previousSent=org.robolectric.shadows.ShadowLog.getLogsForTag("ASRA.MVP").stream().filter(log->log.msg.contains("COMMENTARY_SENT")).count();
            say(a,"why","거긴 뭐가 좋아?");assertEquals(2,spoken.size());
            assertSame(exact,task(a).candidate());assertEquals(revision,task(a).candidateRevision());
            assertTrue(spoken.get(1).contains("first"));assertTrue(spoken.get(1).contains("공원"));assertTrue(spoken.get(1).contains("20분"));assertTrue(spoken.get(1).contains("12.0km"));
            assertFalse(spoken.get(1).contains("주차"));assertFalse(spoken.get(1).contains("경치"));assertFalse(spoken.get(1).contains("영업"));
            assertEquals(0,a.finalCalls);assertEquals(1,a.collections);
            assertEquals(previousSent+1,org.robolectric.shadows.ShadowLog.getLogsForTag("ASRA.MVP").stream().filter(log->log.msg.contains("COMMENTARY_SENT")).count());
        }finally{controller.destroy();}
    }
    @Test public void localExplanationUsesFreshBoundEvidenceEvenWhenReadCacheNeedsRefresh()throws Exception{
        ActivityController<Harness> controller=Robolectric.buildActivity(Harness.class).create();Harness a=controller.get();
        try{
            ConversationSession session=prepare(a);AtomicInteger spoken=new AtomicInteger();doAnswer(v->{spoken.incrementAndGet();return null;}).when(session).commentary(anyLong(),anyString(),anyString());
            say(a,"one","한 시간 드라이브");until(()->spoken.get()==1);ConversationTask.Candidate exact=task(a).candidate();long revision=task(a).candidateRevision();
            ((JSONObject)get(a,"driveBundle")).put("checked_at_ms",System.currentTimeMillis()-61000);
            say(a,"why","거긴 뭐가 좋아?");assertEquals(2,spoken.get());assertSame(exact,task(a).candidate());assertEquals(revision,task(a).candidateRevision());
            assertEquals(1,a.collections);assertEquals(0,a.finalCalls);
        }finally{controller.destroy();}
    }
    @Test public void invalidExplanationEvidenceCannotReplaceOrClearTheCurrentCandidate()throws Exception{
        ActivityController<Harness> controller=Robolectric.buildActivity(Harness.class).create();Harness a=controller.get();
        try{
            ConversationSession session=prepare(a);AtomicInteger spoken=new AtomicInteger();doAnswer(v->{spoken.incrementAndGet();return null;}).when(session).commentary(anyLong(),anyString(),anyString());
            say(a,"one","한 시간 드라이브");until(()->spoken.get()==1);ConversationTask.Candidate exact=task(a).candidate();long revision=task(a).candidateRevision();
            ((JSONObject)get(a,"driveBundle")).getJSONArray("candidates").getJSONObject(0).put("longitude",129.0);
            say(a,"why","거긴 뭐가 좋아?");assertEquals(2,spoken.get());assertSame(exact,task(a).candidate());assertEquals(revision,task(a).candidateRevision());assertEquals(0,a.finalCalls);
        }finally{controller.destroy();}
    }
    @Test public void staleLocalExplanationCannotSpeakRebindOrNavigate()throws Exception{
        ActivityController<Harness> controller=Robolectric.buildActivity(Harness.class).create();Harness a=controller.get();
        try{
            ConversationSession session=prepare(a);AtomicInteger spoken=new AtomicInteger();doAnswer(v->{spoken.incrementAndGet();return null;}).when(session).commentary(anyLong(),anyString(),anyString());
            say(a,"one","한 시간 드라이브");until(()->spoken.get()==1);long revision=task(a).candidateRevision();clearInvocations(session);
            task(a).changed();ConversationTask.Turn old=task(a).begin("old","거긴 뭐가 좋아?");task(a).changed();
            Method method=ConversationActivity.class.getDeclaredMethod("explainDrive",long.class,String.class,ConversationTask.Turn.class);method.setAccessible(true);method.invoke(a,1L,"old",old);
            assertEquals(revision,task(a).candidateRevision());verify(session,never()).commentary(anyLong(),anyString(),anyString());
            assertNull(get(a,"navigationTicket"));verify(session,never()).close(anyString());assertEquals(0,a.finalCalls);
        }finally{controller.destroy();}
    }
    @Test public void everyNaturalApprovalVariantStaysLocalAndKeepsTheExactBoundPlace()throws Exception{
        for(String request:new String[]{"거기로 가자","좋아 거기로 가자","좋아. 그럼 거기로 가자","그래 그쪽으로 가자","그곳으로 안내해 줘","응 그럼 그쪽으로 안내해줘","좋아 거기로 출발하자","그곳으로 출발해"}){
            ActivityController<Harness> controller=Robolectric.buildActivity(Harness.class).create();Harness a=controller.get();
            try{
                ConversationSession session=prepare(a);AtomicInteger spoken=new AtomicInteger();doAnswer(v->{spoken.incrementAndGet();return null;}).when(session).commentary(anyLong(),anyString(),anyString());
                say(a,"one","한 시간 드라이브");until(()->spoken.get()==1);ConversationTask.Candidate exact=task(a).candidate();long revision=task(a).candidateRevision();
                say(a,"approve",request);assertEquals(2,spoken.get());assertNotNull(get(a,"navigationTicket"));assertSame(exact,task(a).candidate());assertEquals(revision,task(a).candidateRevision());
                assertEquals(0,a.finalCalls);assertEquals(1,a.collections);verify(session).commentary(1L,"approve","좋아. 그곳으로 길안내를 연결할게.");
                verify(session).close("explicit_close");
                String ticket=(String)get(a,"navigationTicket");assertSame(exact,ConversationNavigationHandoff.take(ticket,System.currentTimeMillis()).candidate);
                assertNull(ConversationNavigationHandoff.take(ticket,System.currentTimeMillis()));
            }finally{controller.destroy();}
        }
    }
    @Test public void negativeCorrectionOrQuestionNeverCreatesNavigationAuthority()throws Exception{
        for(String request:new String[]{"거기 말고 다른 데","거기로 가지 말자","거긴 뭐가 좋아?","거기로 가면 얼마나 걸려?","안내하지 마","아니 다른 데","거기로 가자... 아니 다른 데"}){
            ActivityController<Harness> controller=Robolectric.buildActivity(Harness.class).create();Harness a=controller.get();
            try{
                ConversationSession session=prepare(a);AtomicInteger spoken=new AtomicInteger();doAnswer(v->{spoken.incrementAndGet();return null;}).when(session).commentary(anyLong(),anyString(),anyString());
                say(a,"one","한 시간 드라이브");until(()->spoken.get()==1);say(a,"negative",request);until(()->spoken.get()==2);
                assertNull(get(a,"navigationTicket"));verify(session,never()).close(anyString());assertEquals(0,a.finalCalls);
            }finally{controller.destroy();}
        }
    }
    @Test public void unsettledApprovalCannotCreateHandoffEvenWithExactBoundPlace()throws Exception{
        ActivityController<Harness> controller=Robolectric.buildActivity(Harness.class).create();Harness a=controller.get();
        try{
            ConversationSession session=prepare(a);AtomicInteger spoken=new AtomicInteger();doAnswer(v->{spoken.incrementAndGet();return null;}).when(session).commentary(anyLong(),anyString(),anyString());
            say(a,"one","한 시간 드라이브");until(()->spoken.get()==1);
            set(a,"userRequest","좋아 그럼 거기로 가자");set(a,"transcriptOrdered",false);
            Method method=ConversationActivity.class.getDeclaredMethod("settleDelegation",long.class,String.class,long.class,long.class);method.setAccessible(true);method.invoke(a,1L,"unsettled",10L,SystemClock.elapsedRealtime());
            assertNull(get(a,"navigationTicket"));assertEquals(0,a.finalCalls);assertEquals(1,a.collections);verify(session,never()).close(anyString());
        }finally{controller.destroy();}
    }
    @Test public void durationTargetsAndMaximumSurviveCachedAlternativeWithoutAnotherRead()throws Exception{
        String[] requests={"한 시간 정도 드라이브","30분 정도 드라이브","30분 안쪽 드라이브"};
        String[] first={"third","second","first"},next={"second","third","second"};
        for(int i=0;i<requests.length;i++){
            ActivityController<Harness> controller=Robolectric.buildActivity(Harness.class).create();Harness a=controller.get();a.durationSeconds=new int[]{360,1440,2520};
            try{
                ConversationSession session=prepare(a);AtomicInteger spoken=new AtomicInteger();doAnswer(v->{spoken.incrementAndGet();return null;}).when(session).commentary(anyLong(),anyString(),anyString());
                say(a,"one",requests[i]);until(()->spoken.get()==1);assertEquals(first[i],task(a).candidate().id);
                say(a,"reject","거긴 많이 가봤어. 다른 데.");until(()->spoken.get()==2);assertTrue(task(a).rejected(first[i]));assertEquals(next[i],task(a).candidate().id);
                assertEquals(1,a.collections);assertEquals(0,a.finalCalls);
            }finally{controller.destroy();}
        }
    }
    @Test public void unboundApprovalNeverCallsBrainOrHandoff()throws Exception{
        ActivityController<Harness> controller=Robolectric.buildActivity(Harness.class).create();Harness a=controller.get();
        try{ConversationSession session=prepare(a);say(a,"one","좋아. 거기로 가자.");
            assertEquals(0,a.collections);assertEquals(0,a.finalCalls);assertNull(get(a,"navigationTicket"));verify(session,never()).close(anyString());
        }finally{controller.destroy();}
    }
    @Test public void irrelevantProviderBusinessNeverReachesEtaOrBindingAndCachedAlternativeRemainsRelevant()throws Exception{
        ActivityController<RelevanceHarness> controller=Robolectric.buildActivity(RelevanceHarness.class).create();RelevanceHarness a=controller.get();
        try{
            ConversationSession session=prepare(a);List<String> spoken=new ArrayList<>();doAnswer(v->{spoken.add(v.getArgument(2,String.class));return null;}).when(session).commentary(anyLong(),anyString(),anyString());
            say(a,"one","한 시간 정도 드라이브 갈 데 없어?");until(()->spoken.size()==1);
            assertEquals("park",task(a).candidate().id);assertFalse(spoken.get(0).contains("미용실"));assertEquals(1,a.etaCalls);
            say(a,"two","거긴 많이 가봤어. 다른 데.");until(()->spoken.size()==2);
            assertEquals("forest",task(a).candidate().id);assertTrue(task(a).rejected("park"));assertEquals(1,a.collections);assertEquals(1,a.etaCalls);assertEquals(0,a.finalCalls);
        }finally{a.weatherBlocked.countDown();controller.destroy();}
    }
    @Test public void onlyUnrelatedProviderResultsSpeakTruthfulNoneWithoutEtaBindingOrBrain()throws Exception{
        ActivityController<RelevanceHarness> controller=Robolectric.buildActivity(RelevanceHarness.class).create();RelevanceHarness a=controller.get();a.onlyUnrelated=true;
        try{
            ConversationSession session=prepare(a);List<String> spoken=new ArrayList<>();doAnswer(v->{spoken.add(v.getArgument(2,String.class));return null;}).when(session).commentary(anyLong(),anyString(),anyString());
            say(a,"one","한 시간 정도 드라이브");until(()->spoken.size()==1);
            assertTrue(spoken.get(0).contains("드라이브 목적"));assertFalse(spoken.get(0).contains("미용실"));assertNull(task(a).candidate());assertEquals(0,a.etaCalls);assertEquals(0,a.finalCalls);
        }finally{a.weatherBlocked.countDown();controller.destroy();}
    }
    @Test public void approvalPublishesImmediatelyWithoutAnyAudioOutputTranscriptOrPlaybackCallback()throws Exception{
        ActivityController<Harness> controller=Robolectric.buildActivity(Harness.class).create();Harness a=controller.get();
        try{
            ConversationSession session=prepare(a);ConversationTask t=task(a);long now=System.currentTimeMillis();t.changed();
            ConversationTask.Candidate exact=new ConversationTask.Candidate("bound","실제 공원",128.6,36.8,now);
            assertTrue(t.propose(t.begin("establish","추천"),exact,now));
            doAnswer(v->{assertNotNull(get(a,"navigationTicket"));return null;}).when(session).commentary(anyLong(),anyString(),anyString());
            say(a,"approve","좋아. 그럼 거기로 가자.");String ticket=(String)get(a,"navigationTicket");assertNotNull(ticket);
            verify(session).close("explicit_close");assertSame(exact,ConversationNavigationHandoff.take(ticket,now).candidate);assertEquals(0,a.finalCalls);assertEquals(0,a.collections);
            assertTrue(org.robolectric.shadows.ShadowLog.getLogsForTag("ASRA.MVP").stream().anyMatch(log->log.msg.contains("NAV_HANDOFF")));
        }finally{controller.destroy();}
    }
    @Test public void assistantNeverTrueAndDuplicateCallbacksCannotPublishOrConsumeTwice()throws Exception{
        ActivityController<Harness> controller=Robolectric.buildActivity(Harness.class).create();Harness a=controller.get();
        try{
            ConversationSession session=prepare(a);when(session.generation()).thenReturn(1L);ConversationTask t=task(a);long now=System.currentTimeMillis();t.changed();
            ConversationTask.Candidate exact=new ConversationTask.Candidate("bound","실제 공원",128.6,36.8,now);assertTrue(t.propose(t.begin("establish","추천"),exact,now));
            a.audio(1L,false,false);say(a,"approve","좋아. 그럼 거기로 가자.");String ticket=(String)get(a,"navigationTicket");assertNotNull(ticket);
            a.audio(1L,false,false);a.audio(1L,false,false);say(a,"approve","좋아. 그럼 거기로 가자.");say(a,"duplicate","좋아. 그럼 거기로 가자.");
            assertEquals(ticket,get(a,"navigationTicket"));verify(session,times(1)).close("explicit_close");
            assertSame(exact,ConversationNavigationHandoff.take(ticket,System.currentTimeMillis()).candidate);assertNull(ConversationNavigationHandoff.take(ticket,System.currentTimeMillis()));assertEquals(0,a.finalCalls);
        }finally{controller.destroy();}
    }
    @Test public void acknowledgmentFailureStillClosesAndKeepsPublishedAuthority()throws Exception{
        ActivityController<Harness> controller=Robolectric.buildActivity(Harness.class).create();Harness a=controller.get();
        try{
            ConversationSession session=prepare(a);ConversationTask t=task(a);long now=System.currentTimeMillis();t.changed();
            ConversationTask.Candidate exact=new ConversationTask.Candidate("bound","실제 공원",128.6,36.8,now);assertTrue(t.propose(t.begin("establish","추천"),exact,now));
            doThrow(new IllegalStateException("fixture commentary unavailable")).when(session).commentary(anyLong(),anyString(),anyString());
            say(a,"approve","좋아. 그럼 거기로 가자.");verify(session).close("explicit_close");
            assertSame(exact,ConversationNavigationHandoff.take((String)get(a,"navigationTicket"),System.currentTimeMillis()).candidate);assertEquals(0,a.finalCalls);
        }finally{controller.destroy();}
    }
    @Test public void closingRetiresTaskOnlyAfterTicketExistsAndClosedLaunchesExistingMainActivity()throws Exception{
        ActivityController<Harness> controller=Robolectric.buildActivity(Harness.class).create();Harness a=controller.get();
        try{
            ConversationSession session=prepare(a);ConversationTask t=task(a);long now=System.currentTimeMillis();t.changed();
            ConversationTask.Candidate exact=new ConversationTask.Candidate("bound","실제 공원",128.6,36.8,now);assertTrue(t.propose(t.begin("establish","추천"),exact,now));
            say(a,"approve","좋아. 그럼 거기로 가자.");String ticket=(String)get(a,"navigationTicket");assertNotNull(ticket);
            Method render=ConversationActivity.class.getDeclaredMethod("render",ConversationSession.State.class,String.class,String.class,String.class);render.setAccessible(true);
            when(session.active()).thenReturn(true);render.invoke(a,ConversationSession.State.CLOSING,"","","");assertNull(t.candidate());assertEquals(ticket,get(a,"navigationTicket"));
            when(session.active()).thenReturn(false);render.invoke(a,ConversationSession.State.CLOSED,"","","");
            android.content.Intent launched=Shadows.shadowOf(a).getNextStartedActivity();assertNotNull(launched);assertEquals("com.rainbowphone89.asra.MainActivity",launched.getComponent().getClassName());
            assertEquals(ticket,launched.getStringExtra("asra_conversation_ticket"));assertSame(exact,ConversationNavigationHandoff.take(ticket,System.currentTimeMillis()).candidate);assertEquals(0,a.finalCalls);
        }finally{controller.destroy();}
    }
    @Test public void staleTurnRejectedExpiredOrUnsettledApprovalCannotPublish()throws Exception{
        for(String failure:new String[]{"turn","rejected","expired","unsettled"}){
            ActivityController<Harness> controller=Robolectric.buildActivity(Harness.class).create();Harness a=controller.get();
            try{
                ConversationSession session=prepare(a);ConversationTask t=task(a);long now=System.currentTimeMillis(),obtained=failure.equals("expired")?now-120001:now;t.changed();
                ConversationTask.Candidate exact=new ConversationTask.Candidate("bound","실제 공원",128.6,36.8,obtained);assertTrue(t.propose(t.begin("establish","추천"),exact,obtained));t.changed();
                ConversationTask.Turn turn=t.begin("approve","좋아. 그럼 거기로 가자.",!failure.equals("unsettled"));
                if(failure.equals("turn"))t.changed();if(failure.equals("rejected"))t.begin("reject","거기 말고 다른 데");
                Method approve=ConversationActivity.class.getDeclaredMethod("approveNavigation",long.class,String.class,ConversationTask.Turn.class);approve.setAccessible(true);approve.invoke(a,1L,"approve",turn);
                assertNull(get(a,"navigationTicket"));verify(session,never()).close(anyString());verify(session,never()).commentary(anyLong(),anyString(),anyString());assertEquals(0,a.finalCalls);
            }finally{controller.destroy();}
        }
    }

}
