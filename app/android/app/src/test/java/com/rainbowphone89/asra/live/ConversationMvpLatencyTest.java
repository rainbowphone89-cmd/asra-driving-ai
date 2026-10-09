package com.rainbowphone89.asra.live;

import android.os.Looper;
import android.os.SystemClock;
import com.rainbowphone89.asra.KNApplication;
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
        volatile String selected="first";
        volatile CountDownLatch arrived,release;
        @Override protected JSONObject collectDriveBundle(long g,String id,ConversationTask.Turn turn,JSONObject initial)throws Exception {
            collections++;long now=System.currentTimeMillis();
            JSONArray rows=new JSONArray();
            for(String candidateId:new String[]{"first","second"})rows.put(new JSONObject().put("provider","KAKAO_LOCAL").put("id",candidateId).put("name",candidateId)
                .put("longitude",128.6).put("latitude",36.8).put("category","공원").put("obtained_at_ms",now).put("duration_seconds",1200).put("distance_m",12000));
            return new JSONObject().put("location",new JSONObject().put("longitude",128.6).put("latitude",36.8).put("accuracy_m",30).put("captured_at_ms",now))
                .put("candidates",rows).put("information_token","signed-fixture").put("checked_at_ms",now);
        }
        @Override protected JSONObject post(String route,JSONObject body)throws Exception {
            assertEquals("/v1/brain/delegate",route);assertEquals("context_bundle",body.getString("mode"));
            finalCalls++;lastRequest=new JSONObject(body.toString());
            if(arrived!=null)arrived.countDown();if(release!=null&&!release.await(5,TimeUnit.SECONDS))throw new IllegalStateException("test-release");
            return new JSONObject().put("delegation_id",body.getString("delegation_id")).put("candidate_id",selected)
                .put("content","실제 후보 설명").put("tools",new JSONArray());
        }
    }
    private void set(Harness a,String name,Object value)throws Exception {Field f=ConversationActivity.class.getDeclaredField(name);f.setAccessible(true);f.set(a,value);}
    private Object get(Harness a,String name)throws Exception {Field f=ConversationActivity.class.getDeclaredField(name);f.setAccessible(true);return f.get(a);}
    private ConversationTask task(Harness a)throws Exception{return (ConversationTask)get(a,"task");}
    private ConversationSession prepare(Harness a)throws Exception{
        ConversationSession session=mock(ConversationSession.class);
        when(session.currentLease(anyLong())).thenReturn(new ConversationSession.Lease("lease","session","1234567890abcdef",600000));
        set(a,"session",session);set(a,"resumed",true);
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(5));return session;
    }
    private void say(Harness a,String id,String request)throws Exception{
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
    @Test public void firstRejectExplainThenApprovalUsesThreeFinalCallsOneCollectionAndZeroApprovalBrain()throws Exception{
        ActivityController<Harness> controller=Robolectric.buildActivity(Harness.class).create();Harness a=controller.get();
        try{
            ConversationSession session=prepare(a);AtomicInteger commentary=new AtomicInteger();
            doAnswer(v->{commentary.incrementAndGet();return null;}).when(session).commentary(anyLong(),anyString(),anyString());
            say(a,"one","오늘 날씨 좋은데 한 시간 정도 드라이브 갈 만한 데 없어?");until(()->commentary.get()==1);
            assertEquals("first",task(a).candidate().id);assertEquals(1,a.finalCalls);
            a.selected="second";say(a,"two","거긴 많이 가봤어. 다른 데.");until(()->commentary.get()==2);
            assertTrue(task(a).rejected("first"));assertEquals("second",task(a).candidate().id);
            assertEquals(1,a.lastRequest.getJSONArray("candidates").length());
            assertTrue(a.lastRequest.getJSONArray("constraints").getString(0).contains("한 시간"));
            say(a,"three","거긴 뭐가 좋아?");until(()->commentary.get()==3);
            assertEquals("second",a.lastRequest.getString("current_candidate_id"));assertEquals(1,a.collections);assertEquals(3,a.finalCalls);
            say(a,"four","좋아. 거기로 가자.");assertEquals(4,commentary.get());assertEquals(3,a.finalCalls);
            // Guidance handoff waits for actual commentary playout completion and closes live audio first.
            when(session.generation()).thenReturn(1L);a.audio(1L,false,true);a.audio(1L,false,false);
            Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(700));
            verify(session,times(1)).close("explicit_close");
            String ticket=(String)get(a,"navigationTicket");assertNotNull(ticket);
            assertEquals("second",ConversationNavigationHandoff.take(ticket,System.currentTimeMillis()).candidate.id);
            a.audio(1L,false,false);Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(1));verify(session,times(1)).close("explicit_close");
        }finally{controller.destroy();}
    }
    @Test public void freshSpeechInvalidatesInFlightFinalResultBeforeBindingOrCommentary()throws Exception{
        ActivityController<Harness> controller=Robolectric.buildActivity(Harness.class).create();Harness a=controller.get();
        try{
            ConversationSession session=prepare(a);a.arrived=new CountDownLatch(1);a.release=new CountDownLatch(1);
            say(a,"one","한 시간 드라이브");assertTrue(a.arrived.await(5,TimeUnit.SECONDS));
            task(a).changed();a.release.countDown();
            // Await the actual worker finishing, then drain the posted stale callback.
            Field f=ConversationActivity.class.getDeclaredField("BRAIN");f.setAccessible(true);
            java.util.concurrent.ThreadPoolExecutor pool=(java.util.concurrent.ThreadPoolExecutor)f.get(null);
            until(()->pool.getActiveCount()==0);
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertNull(task(a).candidate());verify(session,never()).commentary(anyLong(),anyString(),anyString());
        }finally{if(a.release!=null)a.release.countDown();controller.destroy();}
    }
    @Test public void unboundApprovalNeverCallsBrainOrHandoff()throws Exception{
        ActivityController<Harness> controller=Robolectric.buildActivity(Harness.class).create();Harness a=controller.get();
        try{ConversationSession session=prepare(a);say(a,"one","좋아. 거기로 가자.");
            assertEquals(0,a.collections);assertEquals(0,a.finalCalls);assertNull(get(a,"navigationTicket"));verify(session,never()).close(anyString());
        }finally{controller.destroy();}
    }
}
