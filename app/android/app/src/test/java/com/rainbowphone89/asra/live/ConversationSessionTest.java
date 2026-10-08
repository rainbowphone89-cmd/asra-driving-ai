package com.rainbowphone89.asra.live;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;

public class ConversationSessionTest {
    static class Media implements ConversationSession.Media {
        int starts,answers,greetings,closes,silenced,disposed;
        public void start(long g){starts++;}public void answer(String s){answers++;}public void greeting(){greetings++;}
        public void closeCommand(){closes++;}public void silence(){silenced++;}public void dispose(){disposed++;}
    }
    static class Fixture {
        long now=0;int creates=0;List<Media> media=new ArrayList<>();List<String> finishes=new ArrayList<>();List<String> outputs=new ArrayList<>();
        ConversationSession s=new ConversationSession(()->now,(state,i,o,error)->outputs.add(o),g->{Media m=new Media();media.add(m);return m;},new ConversationSession.Broker(){
            public void create(long g,String offer,boolean r,String nonce){creates++;}
            public void finish(ConversationSession.Lease l,String f,String reason,Double seconds){finishes.add(f+":"+reason+":"+seconds);}
        });
        Fixture(){s.foreground(true);}
        Media m(){return media.get(media.size()-1);}
        void connect(){s.start(true,true);long g=s.generation();s.offer(g,"fake SDP");s.lease(g,new ConversationSession.Lease("lease","live_mock","nonce",600000),"answer");s.started(g,"live_mock");}
    }
    @Test public void C1_A02_safeIdleAndConnecting(){Fixture f=new Fixture();assertEquals(ConversationSession.State.IDLE,f.s.state());f.s.start(true,true);assertEquals(ConversationSession.State.CONNECTING,f.s.state());assertEquals(0,f.creates);}
    @Test public void C1_A03_permissionBeforePaidCreation(){Fixture f=new Fixture();f.s.start(false,true);assertEquals(ConversationSession.State.REQUESTING_PERMISSION,f.s.state());assertFalse(f.s.active());assertEquals(0,f.creates);}
    @Test public void C1_A04_oneForegroundSession(){Fixture f=new Fixture();f.connect();f.s.start(true,true);assertEquals(1,f.media.size());assertEquals(1,f.creates);}
    @Test public void C1_A05_backgroundSilencesThenCloses(){Fixture f=new Fixture();f.connect();f.s.foreground(false);assertEquals(ConversationSession.State.CLOSING,f.s.state());assertEquals(1,f.m().closes);assertEquals(1,f.m().silenced);f.s.closed(f.s.generation(),12.0);assertFalse(f.s.ownsAudio());assertEquals("CONFIRMED:background:12.0",f.finishes.get(0));}
    @Test public void C1_A06_staleLeaseCannotMutateSuccessor(){Fixture f=new Fixture();f.connect();long old=f.s.generation();f.s.failure(old,"network",true);f.s.start(true,true);f.s.lease(old,new ConversationSession.Lease("old","old","old",600000),"old answer");assertEquals(0,f.m().answers);assertEquals(ConversationSession.State.CONNECTING,f.s.state());}
    @Test public void C1_A07_greetingOnceAfterExactStarted(){Fixture f=new Fixture();f.s.start(true,true);long g=f.s.generation();f.s.started(g,"live_mock");assertEquals(0,f.m().greetings);f.s.lease(g,new ConversationSession.Lease("lease","live_mock","nonce",600000),"answer");f.s.started(g,"other");assertEquals(0,f.m().greetings);f.s.started(g,"live_mock");f.s.started(g,"live_mock");assertEquals(1,f.m().greetings);}
    @Test public void C1_A08_inputOnlyCurrentGeneration(){Fixture f=new Fixture();final List<String> captions=new ArrayList<>();ConversationSession s=new ConversationSession(()->0,(st,i,o,e)->captions.add(i),g->new Media(),new ConversationSession.Broker(){public void create(long g,String o,boolean r,String n){}public void finish(ConversationSession.Lease l,String f,String r,Double u){}});s.foreground(true);s.start(true,true);s.lease(1,new ConversationSession.Lease("l","s","n",600000),"a");s.started(1,"s");s.transcript(0,true,"old");s.transcript(1,true,"new");assertEquals("new",captions.get(captions.size()-1));}
    @Test public void C1_A09_outputOnlyCurrentGeneration(){Fixture f=new Fixture();f.connect();f.s.transcript(f.s.generation()-1,false,"stale");assertEquals("",f.outputs.get(f.outputs.size()-1));f.s.transcript(f.s.generation(),false,"current");f.s.transcript(f.s.generation(),false," output");assertEquals("current output",f.outputs.get(f.outputs.size()-1));f.s.close("explicit_close");f.s.transcript(f.s.generation(),false,"late");assertEquals("current output",f.outputs.get(f.outputs.size()-1));assertEquals(ConversationSession.State.CLOSING,f.s.state());}
    @Test public void C1_A10_singleAudioOwnerHeldUntilRetirement(){Fixture f=new Fixture();f.connect();assertTrue(f.s.ownsAudio());f.s.close("explicit_close");assertTrue(f.s.ownsAudio());f.s.closed(f.s.generation(),1.0);assertFalse(f.s.ownsAudio());}
    @Test public void C1_A11_closeRetiresMediaAndCaptionStateOnce(){Fixture f=new Fixture();f.connect();f.s.close("explicit_close");f.s.close("explicit_close");f.s.closed(f.s.generation(),2.0);f.s.closed(f.s.generation(),2.0);assertEquals(1,f.m().closes);assertEquals(1,f.m().disposed);assertEquals(1,f.finishes.size());}
    @Test public void C1_A12_idleTimerUsesMediaActivity(){Fixture f=new Fixture();f.connect();f.now=119000;f.s.audio(f.s.generation(),true,false);f.now=120001;f.s.tick(true);assertNotEquals(ConversationSession.State.CLOSING,f.s.state());f.now=239000;f.s.tick(true);assertEquals(ConversationSession.State.CLOSING,f.s.state());}
    @Test public void C1_A13_capCannotSilentlyRenew(){Fixture f=new Fixture();f.connect();f.now=585000;f.s.tick(true);assertEquals(ConversationSession.State.CLOSING,f.s.state());f.now=600000;f.s.tick(true);assertEquals(ConversationSession.State.CLOSED,f.s.state());f.s.start(true,true);assertEquals(1,f.media.size());assertEquals("INCOMPLETE:duration_cap:null",f.finishes.get(0));}
    @Test public void C1_A14_networkReconnectNewGenerationOldEventsIgnored(){Fixture f=new Fixture();f.connect();long old=f.s.generation();f.s.failure(old,"ice",true);assertTrue(f.s.mayReconnect());f.s.start(true,true);f.s.lease(f.s.generation(),new ConversationSession.Lease("new","new","new",600000),"a");f.s.started(f.s.generation(),"new");f.s.closed(old,999.0);f.s.failure(old,"late",true);assertTrue(f.s.active());assertEquals(ConversationSession.State.GREETING,f.s.state());assertEquals(old+1,f.s.generation());}
    @Test public void C1_A15_navigationUtteranceHasOnlyCaptionEffect(){Fixture f=new Fixture();f.connect();f.s.transcript(f.s.generation(),true,"영주역으로 안내해 줘");assertEquals(1,f.creates);assertEquals(0,f.m().closes);assertEquals(1,f.m().greetings);assertTrue(f.finishes.isEmpty());}
    @Test public void confirmedUsageIsFinalNotSum(){Fixture f=new Fixture();f.connect();f.s.usage(1,12);f.s.usage(1,15);f.s.close("explicit_close");f.s.closed(1,17.0);assertEquals("CONFIRMED:explicit_close:17.0",f.finishes.get(0));}
    @Test public void missingFinalUsageIsIncomplete(){Fixture f=new Fixture();f.connect();f.s.close("explicit_close");f.s.closed(1,null);assertTrue(f.finishes.get(0).startsWith("INCOMPLETE:"));}
    @Test public void permissionRevocationSilencesCurrentSession(){Fixture f=new Fixture();f.connect();f.s.tick(false);assertEquals(ConversationSession.State.CLOSING,f.s.state());assertEquals(1,f.m().silenced);}
    @Test public void transcriptGapDoesNotEstablishSilence(){Fixture f=new Fixture();f.connect();for(int i=1;i<5;i++){f.now=i*60000;f.s.audio(1,false,true);f.s.tick(true);}assertTrue(f.s.active());assertNotEquals(ConversationSession.State.CLOSING,f.s.state());}
    @Test public void retryCapIsTwoAndOnlyOnNetworkFailure(){Fixture f=new Fixture();f.connect();for(int i=0;i<2;i++){f.s.failure(f.s.generation(),"ice",true);f.s.start(true,true);}f.s.failure(f.s.generation(),"ice",true);assertFalse(f.s.mayReconnect());f.s.start(true,true);assertEquals(3,f.media.size());}
    @Test public void closeDuringCreationRejectsLateAnswer(){Fixture f=new Fixture();f.s.start(true,true);long g=f.s.generation();f.s.foreground(false);f.s.destroy();f.s.lease(g,new ConversationSession.Lease("late","late","late",600000),"answer");assertFalse(f.s.active());assertEquals(0,f.m().answers);}
}
