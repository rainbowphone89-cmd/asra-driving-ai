package com.rainbowphone89.asra.live;

/** Main-thread foreground owner. This type has no navigation, recognizer or TTS dependency. */
public final class ConversationSession {
    public enum State { IDLE, REQUESTING_PERMISSION, CONNECTING, CONNECTED, GREETING, LISTENING,
        ASSISTANT_SPEAKING, INTERRUPTED, CLOSING, CLOSED, ERROR }
    public interface Clock { long now(); }
    public interface Observer { void changed(State state, String input, String output, String error); }
    public interface Media {
        void start(long generation);
        void answer(String sdp);
        void greeting();
        void closeCommand();
        void silence();
        void dispose();
        default void unavailable(String delegationId) {}
        default void commentary(String delegationId,String content) {}
    }
    public interface Factory { Media create(long generation); }
    public interface Broker {
        void create(long generation, String offer, boolean reconnect, String previousNonce);
        void finish(Lease lease, String finalization, String reason, Double usageSeconds);
    }
    public static final class Lease {
        public final String id, sessionId, nonce;
        public final long durationMs;
        public Lease(String id, String sessionId, String nonce, long durationMs) {
            this.id=id; this.sessionId=sessionId; this.nonce=nonce; this.durationMs=durationMs;
        }
    }
    private final Clock clock; private final Observer observer; private final Factory factory; private final Broker broker;
    private State state=State.IDLE; private Media media; private Lease lease;
    private long generation=0, began=0, deadline=0, lastActivity=0, closeDeadline=0;
    private boolean foreground=false, greeted=false, firstStarted=false;
    private int reconnects=0; private String input="", output="", error="", closeReason="explicit_close", previousNonce="";
    private Double usage; private boolean networkFailure=false;
    private final java.util.Set<String> answeredDelegations=new java.util.HashSet<>();
    public ConversationSession(Clock clock, Observer observer, Factory factory, Broker broker) {
        this.clock=clock; this.observer=observer; this.factory=factory; this.broker=broker;
    }
    public State state() { return state; }
    public long generation() { return generation; }
    public boolean active() { return media != null; }
    public boolean ownsAudio() { return media != null; }
    public boolean mayReconnect() { return networkFailure && reconnects < 2 && !active(); }
    public Lease currentLease(long g) { return current(g) && greeted && state!=State.CLOSING ? lease : null; }
    public void commentary(long g,String id,String content) {
        if(!current(g)||!greeted||state==State.CLOSING||id==null||id.isEmpty()||id.length()>200||content==null||content.isEmpty()||content.length()>1000)return;
        try{media.commentary(id,content);}catch(RuntimeException e){close("error");}
    }
    private boolean current(long g) { return g == generation && media != null; }
    private void show(State next) { state=next; observer.changed(state,input,output,error); }
    public void foreground(boolean value) { foreground=value; if (!value && active()) close("background"); }
    public void start(boolean permission, boolean configured) {
        if (active() || !foreground) return;
        if (!permission) { show(State.REQUESTING_PERMISSION); return; }
        if (!configured) { error="대화 연결 설정이 필요해요"; show(State.ERROR); return; }
        if (firstStarted && !mayReconnect()) { error="이번 대화는 종료됐어요"; show(State.CLOSED); return; }
        boolean reconnect=firstStarted;
        if (reconnect) reconnects++;
        firstStarted=true; generation++; greeted=false; lease=null; usage=null; input=""; output=""; error=""; answeredDelegations.clear();
        networkFailure=false; began=clock.now(); lastActivity=began; deadline=began+600000;
        show(State.CONNECTING);
        try { media=factory.create(generation); media.start(generation); }
        catch (RuntimeException | LinkageError e) { failure(generation,"native_audio_unavailable",false); }
    }
    public void offer(long g, String sdp) { if(current(g) && state==State.CONNECTING) broker.create(g,sdp,reconnects>0,previousNonce); }
    public void requestNonce(long g,String nonce) { if(current(g)) previousNonce=nonce; }
    public void lease(long g, Lease result, String answer) {
        if (!current(g) || state!=State.CONNECTING || !foreground) {
            broker.finish(result,"INCOMPLETE","background",null); return;
        }
        lease=result; deadline=Math.min(deadline,clock.now()+Math.max(0,result.durationMs));
        if(result.durationMs<=15000) { close("duration_cap"); return; }
        try { media.answer(answer); } catch(RuntimeException e) { failure(g,"remote_sdp_failed",true); }
    }
    public void started(long g, String sessionId) {
        if(!current(g) || lease==null || !lease.sessionId.equals(sessionId) || greeted || state!=State.CONNECTING) return;
        show(State.CONNECTED); greeted=true; lastActivity=clock.now(); show(State.GREETING);
        try { media.greeting(); } catch(RuntimeException e) { failure(g,"greeting_send_failed",true); }
    }
    public void transcript(long g, boolean user, String fragment) {
        if(!current(g)||!greeted||state==State.CLOSING||fragment==null) return;
        if(user) input=tail(input+fragment); else output=tail(output+fragment);
        observer.changed(state,input,output,error);
    }
    private static String tail(String text) { return text.length()<=1200 ? text : text.substring(text.length()-1200); }
    /** Actual media energy / playout samples, not gaps between transcript packets. */
    public void audio(long g, boolean userActive, boolean assistantActive) {
        if(!current(g)||!greeted||state==State.CLOSING) return;
        if(userActive||assistantActive) lastActivity=clock.now();
        State next=assistantActive ? (userActive ? State.INTERRUPTED : State.ASSISTANT_SPEAKING) : State.LISTENING;
        if(next!=state) show(next);
    }
    public void usage(long g,double seconds) { if(current(g)&&Double.isFinite(seconds)&&seconds>=0) usage=usage==null?seconds:Math.max(usage,seconds); }
    public void unavailable(long g,String delegationId) {
        if(!current(g)||!greeted||state==State.CLOSING||delegationId==null||delegationId.isEmpty()||delegationId.length()>200||answeredDelegations.contains(delegationId))return;
        if(answeredDelegations.size()>=8){close("error");return;}
        answeredDelegations.add(delegationId);
        try{media.unavailable(delegationId);}catch(RuntimeException e){close("error");}
    }
    public void close(String reason) {
        if(!active()||state==State.CLOSING) return;
        closeReason=reason; show(State.CLOSING); closeDeadline=clock.now()+15000;
        // Stop local capture/playout immediately, keep peer/data channel until terminal event or timeout.
        try { media.silence(); media.closeCommand(); } catch(RuntimeException e) { retire(false,reason,false); }
    }
    public void closed(long g, Double finalSeconds) {
        if(!current(g)) return;
        if(finalSeconds==null||!Double.isFinite(finalSeconds)||finalSeconds<0) { retire(false,closeReason,false); return; }
        usage=finalSeconds; retire(true,state==State.CLOSING?closeReason:"provider_closed",false);
    }
    public void failure(long g,String classification,boolean network) {
        if(g!=generation||(!active() && state!=State.CONNECTING)) return;
        if(state==State.CLOSING){networkFailure=false;retire(false,closeReason,false);return;}
        error=classification; networkFailure=network;
        retire(false,network?"network_failure":"error",true);
    }
    private void retire(boolean confirmed,String reason,boolean failed) {
        Media old=media; media=null;
        if(old!=null) { try { old.silence(); } catch(RuntimeException ignored) {} finally { try { old.dispose(); } catch(RuntimeException ignored) {} } }
        if(lease!=null) { broker.finish(lease,confirmed?"CONFIRMED":"INCOMPLETE",reason,confirmed?usage:null); lease=null; }
        input=""; output="";
        show(failed?State.ERROR:State.CLOSED);
    }
    public void tick(boolean permission) {
        if(!active()) return;
        long now=clock.now();
        if(state==State.CLOSING) { if(now>=closeDeadline) retire(false,closeReason,false); return; }
        if(!permission) { close("permission_lost"); return; }
        if(now>=deadline-15000) { close("duration_cap"); return; }
        if(state==State.CONNECTING && now-began>=30000) { failure(generation,"connection_timeout",true); return; }
        if(greeted && now-lastActivity>=120000) close("idle_timeout");
    }
    public void destroy() { if(active()) retire(false,state==State.CLOSING?closeReason:"background",false); foreground=false; }
}
