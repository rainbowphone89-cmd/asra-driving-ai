package com.rainbowphone89.asra.live;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.*;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import com.rainbowphone89.asra.BuildConfig;
import com.rainbowphone89.asra.MainActivity;
import org.json.JSONObject;
import org.json.JSONArray;
import com.rainbowphone89.asra.location.DeviceLocationController;
import com.rainbowphone89.asra.search.PlaceCandidate;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.Future;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.*;

public class ConversationActivity extends Activity implements NativeLiveMedia.Listener {
    private static final String TAG="ASRA.MVP";
    private static final ExecutorService HTTP=Executors.newSingleThreadExecutor(r->{Thread t=new Thread(r,"asra-live-broker");t.setDaemon(true);return t;});
    private static final ExecutorService BRAIN=Executors.newFixedThreadPool(2,r->{Thread t=new Thread(r,"asra-mvp-brain");t.setDaemon(true);return t;});
    private static final ExecutorService READS=Executors.newFixedThreadPool(6,r->{Thread t=new Thread(r,"asra-mvp-read");t.setDaemon(true);return t;});
    private static final ExecutorService ENRICHMENT=new ThreadPoolExecutor(2,2,0,TimeUnit.MILLISECONDS,new ArrayBlockingQueue<>(2),r->{Thread t=new Thread(r,"asra-mvp-enrichment");t.setDaemon(true);return t;},new ThreadPoolExecutor.AbortPolicy());
    private final Handler main=new Handler(Looper.getMainLooper());
    private ConversationSession session; private TextView status, input, output; private Button end, retry;
    private Orb orb; private boolean resumed=false, attempted=false; private AudioManager audio; private AudioFocusRequest focus;
    private int previousMode; private boolean previousSpeaker;
    private static ConversationActivity audioOwner;
    private final ConversationTask task=new ConversationTask();
    private final Deque<JSONObject> history=new ArrayDeque<>();
    private final Deque<String> constraints=new ArrayDeque<>();
    private final Map<String,PlaceCandidate> places=new java.util.concurrent.ConcurrentHashMap<>();
    private final Map<String,ConversationTask.Candidate> evidence=new java.util.concurrent.ConcurrentHashMap<>();
    private String userRequest="", navigationTicket=null; private boolean inputConsumed=false,userTalking=false,assistantTalking=false;
    private long lastUserAudio=0,lastUserDelta=0; private DeviceLocationController locationRequest;
    private long lastInputEndMs=-1; private boolean transcriptOrdered=true;
    private volatile JSONObject currentLocation;
    private ConversationTask.Turn navigationTurn; private boolean navigationSpeechSeen=false;
    private boolean driveContext=false;
    private volatile JSONObject driveBundle;
    private final Runnable tick=new Runnable(){ public void run(){session.tick(permission());main.postDelayed(this,250);} };
    private int dp(float n){return Math.round(n*getResources().getDisplayMetrics().density);}
    private boolean permission(){return checkSelfPermission(Manifest.permission.RECORD_AUDIO)==PackageManager.PERMISSION_GRANTED;}
    private boolean configured(){return BuildConfig.MODEL_INTERPRETER_URL.startsWith("https://")&&!BuildConfig.MODEL_INTERPRETER_DEV_TOKEN.isEmpty();}
    @Override public void onCreate(Bundle saved){
        super.onCreate(saved); getWindow().setStatusBarColor(Color.rgb(9,20,31));getWindow().setNavigationBarColor(Color.rgb(9,20,31));
        createHome();
        session=new ConversationSession(SystemClock::elapsedRealtime,this::render,g->{acquireAudio();return createMedia(g);},new ConversationSession.Broker(){
            public void create(long g,String offer,boolean reconnect,String previousNonce){createSession(g,offer,reconnect,previousNonce);}
            public void finish(ConversationSession.Lease lease,String finalization,String reason,Double seconds){finishSession(lease,finalization,reason,seconds);}
        });
        end.setOnClickListener(v->session.close("explicit_close"));
        retry.setOnClickListener(v->{if(resumed&&session.mayReconnect())session.start(permission(),configured());});
        render(ConversationSession.State.IDLE,"","","");main.post(tick);
    }
    protected ConversationSession.Media createMedia(long g){return new NativeLiveMedia(this,main,g,this);}
    private TextView label(String text,int size,int color){TextView t=new TextView(this);t.setText(text);t.setTextSize(size);t.setTextColor(color);t.setGravity(Gravity.CENTER);return t;}
    private void createHome(){
        LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(dp(24),dp(28),dp(24),dp(28));root.setBackgroundColor(Color.rgb(9,20,31));root.setContentDescription("ASRA_CONVERSATION_HOME");
        TextView title=label("ASRA",22,Color.WHITE);root.addView(title,new LinearLayout.LayoutParams(-1,dp(48)));
        FrameLayout center=new FrameLayout(this);orb=new Orb();center.addView(orb,new FrameLayout.LayoutParams(-1,-1));root.addView(center,new LinearLayout.LayoutParams(-1,0,1));
        status=label("대화 준비",19,Color.WHITE);root.addView(status,new LinearLayout.LayoutParams(-1,dp(44)));
        input=label("",15,Color.rgb(172,194,207));input.setMaxLines(2);root.addView(input,new LinearLayout.LayoutParams(-1,dp(58)));
        output=label("",16,Color.rgb(223,236,241));output.setMaxLines(3);root.addView(output,new LinearLayout.LayoutParams(-1,dp(82)));
        end=new Button(this);end.setText("대화 종료");end.setContentDescription("대화 종료");root.addView(end,new LinearLayout.LayoutParams(dp(150),dp(52)));
        retry=new Button(this);retry.setText("다시 연결");retry.setVisibility(View.GONE);root.addView(retry,new LinearLayout.LayoutParams(dp(150),dp(52)));
        title.setOnLongClickListener(v->{
            if(session.active()) {new AlertDialog.Builder(this).setMessage("대화를 종료한 뒤 개발 화면을 열 수 있어요.").setPositiveButton("확인",null).show();return true;}
            new AlertDialog.Builder(this).setTitle("개발 설정").setItems(new String[]{"기존 내비 개발 화면"},(d,w)->{startActivity(new Intent(this,MainActivity.class));finish();}).show();return true;
        });
        setContentView(root);
    }
    private void render(ConversationSession.State state,String user,String assistant,String error){
        if(state==ConversationSession.State.CLOSING||state==ConversationSession.State.ERROR||state==ConversationSession.State.CLOSED){task.retire();navigationTurn=null;}
        String text;
        switch(state){
            case CONNECTING:case CONNECTED:text="연결 중";break;
            case GREETING:case ASSISTANT_SPEAKING:text="말하는 중";break;
            case LISTENING:case INTERRUPTED:text="듣고 있어요";break;
            case REQUESTING_PERMISSION:text="마이크 권한이 필요해요";break;
            case CLOSING:text="대화를 마치는 중";break;
            case CLOSED:text="대화 종료";break;
            case ERROR:text=configured()?"연결을 확인해 주세요":"대화 연결 설정이 필요해요";break;
            default:text="대화 준비";
        }
        status.setText(text); input.setText(user);output.setText(assistant);orb.state=state;orb.invalidate();
        boolean active=session!=null&&session.active();end.setEnabled(active&&state!=ConversationSession.State.CLOSING);
        retry.setVisibility(session!=null&&session.mayReconnect()?View.VISIBLE:View.GONE);
        if(!active)releaseAudio();
        if(!active&&navigationTicket!=null){String ticket=navigationTicket;navigationTicket=null;startActivity(new Intent(this,MainActivity.class).putExtra("asra_conversation_ticket",ticket));finish();}
        // Safe enum metadata only: never caption text, raw event/SDP, credential or provider error body.
        Log.i(TAG,"STATE="+state.name());
    }
    @Override protected void onResume(){super.onResume();resumed=true;session.foreground(true);if(!attempted){attempted=true;
        if(configured()&&(!permission()||!locationPermission()))requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO,Manifest.permission.ACCESS_FINE_LOCATION,Manifest.permission.ACCESS_COARSE_LOCATION},101);
        else session.start(permission(),configured());}}
    @Override public void onRequestPermissionsResult(int request,String[] p,int[] granted){super.onRequestPermissionsResult(request,p,granted);if(request==101&&resumed&&permission())session.start(true,configured());}
    @Override protected void onPause(){resumed=false;navigationTurn=null;if(locationRequest!=null)locationRequest.stop();task.retire();session.foreground(false);super.onPause();}
    @Override protected void onDestroy(){main.removeCallbacks(tick);if(locationRequest!=null)locationRequest.stop();task.retire();session.destroy();releaseAudio();super.onDestroy();}
    private void acquireAudio(){
        synchronized(ConversationActivity.class){if(audioOwner!=null&&audioOwner!=this)throw new IllegalStateException("audio_owner_busy");audioOwner=this;}
        audio=(AudioManager)getSystemService(AUDIO_SERVICE);previousMode=audio.getMode();previousSpeaker=audio.isSpeakerphoneOn();
        focus=new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
            .setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION).setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build())
            .setOnAudioFocusChangeListener(change->{if(change<0&&session!=null)session.close("error");},main).build();
        if(audio.requestAudioFocus(focus)!=AudioManager.AUDIOFOCUS_REQUEST_GRANTED)throw new IllegalStateException("audio_focus_denied");
        audio.setMode(AudioManager.MODE_IN_COMMUNICATION);audio.setSpeakerphoneOn(true);
    }
    private void releaseAudio(){if(audio!=null&&focus!=null){audio.abandonAudioFocusRequest(focus);audio.setMode(previousMode);audio.setSpeakerphoneOn(previousSpeaker);focus=null;audio=null;}synchronized(ConversationActivity.class){if(audioOwner==this)audioOwner=null;}}
    public void offer(long g,String sdp){session.offer(g,sdp);}
    public void audio(long g,boolean user,boolean assistant){
        if(g!=session.generation())return;
        if(user){lastUserAudio=SystemClock.elapsedRealtime();if(!userTalking&&inputConsumed){userRequest="";inputConsumed=false;lastInputEndMs=-1;transcriptOrdered=true;task.changed();}if(navigationTurn!=null){navigationTurn=null;task.changed();}}
        userTalking=user;assistantTalking=assistant;
        if(navigationTurn!=null&&assistant)navigationSpeechSeen=true;
        session.audio(g,user,assistant);
        if(navigationTurn!=null&&navigationSpeechSeen&&!assistant&&!user){
            ConversationTask.Turn turn=navigationTurn;main.postDelayed(()->{
                if(navigationTurn!=turn||assistantTalking||userTalking||!resumed||session.currentLease(g)==null)return;
                ConversationTask.Candidate exact=task.approve(turn,System.currentTimeMillis());
                navigationTurn=null;if(exact==null)return;
                navigationTicket=ConversationNavigationHandoff.publish(exact,turn.request,turn.revision,task.candidateRevision(),System.currentTimeMillis());
                stage(turn,"NAV_HANDOFF");
                session.close("explicit_close");
            },700);
        }
    }
    public void failure(long g,String category){Log.i(TAG,"TRANSPORT_FAILURE="+category);session.failure(g,category,true);}
    public void event(long g,JSONObject e){
        String type=e.optString("type");
        switch(type){
            case "session.started":Log.i(TAG,"SESSION_STARTED MONOTONIC_MS="+SystemClock.elapsedRealtime());session.started(g,e.optJSONObject("session")!=null?e.optJSONObject("session").optString("id"):"");break;
            case "session.input_transcript.delta":
                String fragment=e.optString("delta");
                if(session.currentLease(g)!=null&&!fragment.isEmpty()){
                    if(userRequest.length()+fragment.length()>1200){session.close("error");break;}
                    userRequest+=fragment;lastUserDelta=SystemClock.elapsedRealtime();task.changed();navigationTurn=null;
                    long endMs=e.optLong("end_ms",-1);if(endMs<0||endMs<lastInputEndMs)transcriptOrdered=false;lastInputEndMs=Math.max(lastInputEndMs,endMs);
                }
                session.transcript(g,true,fragment);break;
            case "session.output_transcript.delta":session.transcript(g,false,e.optString("delta"));break;
            case "session.delegation.created":if(e.optJSONObject("delegation")!=null&&"client".equals(e.optJSONObject("delegation").optString("target")))
                settleDelegation(g,e.optJSONObject("delegation").optString("id"),e.optLong("offset_ms",-1),SystemClock.elapsedRealtime());break;
            case "session.usage.updated":if(e.optJSONObject("usage")!=null)session.usage(g,e.optJSONObject("usage").optDouble("seconds",Double.NaN));break;
            case "session.closed":
                JSONObject usage=e.optJSONObject("usage");double seconds=usage==null?Double.NaN:usage.optDouble("seconds",Double.NaN);
                session.closed(g,Double.isFinite(seconds)?seconds:null);break;
            case "error":session.close("error");break;
            default:break;
        }
    }
    protected JSONObject post(String route,JSONObject body)throws Exception{return brokerPost(route,body,15000,28000);}
    protected JSONObject enrichDrive(JSONObject body)throws Exception{return brokerPost("/v1/brain/delegate",body,1200,1200);}
    private JSONObject brokerPost(String route,JSONObject body,int connectMs,int readMs)throws Exception{
        URI uri=URI.create(BuildConfig.MODEL_INTERPRETER_URL.replaceAll("/+$","")+route);
        if(!"https".equals(uri.getScheme()))throw new IllegalStateException("https_required");
        HttpURLConnection c=(HttpURLConnection)uri.toURL().openConnection();
        c.setInstanceFollowRedirects(false);c.setRequestMethod("POST");c.setConnectTimeout(connectMs);c.setReadTimeout(readMs);c.setDoOutput(true);
        c.setRequestProperty("Content-Type","application/json");c.setRequestProperty("Authorization","Bearer "+BuildConfig.MODEL_INTERPRETER_DEV_TOKEN);
        byte[] bytes=body.toString().getBytes(StandardCharsets.UTF_8);c.setFixedLengthStreamingMode(bytes.length);
        try {try(java.io.OutputStream out=c.getOutputStream()){out.write(bytes);}int code=c.getResponseCode();
            if(code<200||code>=300){
                String classification=null,finalClassification=null;
                if(code==424&&"context_bundle".equals(body.optString("mode"))){
                    try(java.io.InputStream error=c.getErrorStream()){
                        if(error!=null){byte[] safe=new byte[2049];int size=0,count;
                            while(size<safe.length&&(count=error.read(safe,size,safe.length-size))!=-1)size+=count;
                            if(size<=2048){JSONObject failure=new JSONObject(new String(safe,0,size,StandardCharsets.UTF_8));
                                String value=failure.optString("weather_fail");
                                if(Arrays.asList("CONTEXT","REQUEST").contains(value))classification=value;
                                value=failure.optString("final_fail");
                                if(Arrays.asList("PROVIDER","INCOMPLETE","SCHEMA","VALIDATION").contains(value))finalClassification=value;}}
                    }catch(Exception ignored){/* Never expose an arbitrary response/error body. */}
                }
                throw new BrokerFailure(code,classification,finalClassification);
            }
            try(java.io.InputStream in=c.getInputStream()){java.io.ByteArrayOutputStream data=new java.io.ByteArrayOutputStream();byte[] chunk=new byte[4096];int count;while((count=in.read(chunk))!=-1){if(data.size()+count>200000)throw new IllegalStateException("response_too_large");data.write(chunk,0,count);}return new JSONObject(new String(data.toByteArray(),StandardCharsets.UTF_8));}
        }finally{c.disconnect();}
    }
    protected static final class BrokerFailure extends Exception{
        final int status;final String weatherStage,finalStage;
        BrokerFailure(int status,String weather,String enrichment){this.status=status;weatherStage=weather;finalStage=enrichment;}
    }
    private static String enrichmentFailure(Exception failure){
        if(failure instanceof ExecutionException&&failure.getCause() instanceof Exception)return enrichmentFailure((Exception)failure.getCause());
        if(failure instanceof BrokerFailure&&((BrokerFailure)failure).finalStage!=null)return ((BrokerFailure)failure).finalStage;
        if(failure instanceof org.json.JSONException)return "SCHEMA";
        if(failure instanceof IllegalArgumentException)return "VALIDATION";
        return "PROVIDER";
    }
    private void createSession(long g,String offer,boolean reconnect,String previousNonce){
        driveBundle=null;
        String nonce=UUID.randomUUID().toString();session.requestNonce(g,nonce);
        HTTP.execute(()->{
            try{JSONObject body=new JSONObject().put("sdp",offer).put("request_nonce",nonce);
                if(reconnect)body.put("reconnect",true).put("previous_request_nonce",previousNonce);
                long requestStart=SystemClock.elapsedRealtime();JSONObject r=post("/v1/live/session",body);
                long duration=Math.max(0,r.getLong("max_duration_ms")-(SystemClock.elapsedRealtime()-requestStart));
                ConversationSession.Lease lease=new ConversationSession.Lease(r.getString("lease_id"),r.getString("session_id"),nonce,duration);
                String answer=r.getString("sdp");main.post(()->session.lease(g,lease,answer));
            }catch(Exception e){boolean network=!(e instanceof BrokerFailure)||((BrokerFailure)e).status==502;main.post(()->session.failure(g,"session_broker_failed",network));}
        });
    }
    private void finishSession(ConversationSession.Lease lease,String finalization,String reason,Double seconds){
        Log.i(TAG,"FINALIZATION="+finalization+" REASON="+reason+" MONOTONIC_MS="+SystemClock.elapsedRealtime()+(seconds==null?"":" USAGE_SECONDS="+seconds));
        HTTP.execute(()->{try{JSONObject body=new JSONObject().put("request_nonce",lease.nonce).put("lease_id",lease.id).put("finalization",finalization).put("reason",reason);
            if(seconds!=null)body.put("usage_seconds",seconds);post("/v1/live/session/finish",body);
        }catch(Exception e){Log.i(TAG,"BUDGET_FINALIZATION_REPORT=INCOMPLETE");}});
    }
    private boolean locationPermission(){return checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)==PackageManager.PERMISSION_GRANTED;}
    private boolean fresh(long g,ConversationTask.Turn turn){return resumed&&session.currentLease(g)!=null&&task.current(turn);}
    private void settleDelegation(long g,String id,long offsetMs,long started){
        if(!resumed||session.currentLease(g)==null)return;
        long now=SystemClock.elapsedRealtime();
        // Require actual capture-energy silence as well as stable transcription. A packet gap alone cannot approve navigation.
        if(userTalking||now-lastUserAudio<900||now-lastUserDelta<900){
            if(now-started<8000){main.postDelayed(()->settleDelegation(g,id,offsetMs,started),150);return;}
            session.commentary(g,id,"말씀을 끝까지 확인하지 못했어. 다시 짧게 말해줄래?");return;
        }
        boolean settled=lastUserAudio>0&&transcriptOrdered&&lastInputEndMs>=0&&offsetMs>=lastInputEndMs;
        ConversationTask.Turn turn=task.begin(id,userRequest,settled);
        if(turn==null)return;inputConsumed=true;
        stage(turn,"DELEGATION_RECEIVED");
        if(ConversationTask.isApprovalRequest(turn.request)){
            if(!task.canApprove(turn,System.currentTimeMillis())){session.commentary(g,id,"현재 목적지를 정확히 다시 확인해야 해. 어느 곳으로 갈까?");return;}
            // Exact pre-existing provider candidate, settled speech and current turn. Zero Brain calls.
            navigationTurn=turn;navigationSpeechSeen=false;
            session.commentary(g,id,"좋아. 그곳으로 길안내를 연결할게.");stage(turn,"COMMENTARY_SENT");
            main.postDelayed(()->{if(navigationTurn==turn)navigationTurn=null;},15000);
            return;
        }
        if(turn.request.matches("(?s).*드라이브.*"))driveContext=true;
        ConversationSession.Lease lease=session.currentLease(g);
        JSONArray previous=new JSONArray();for(JSONObject m:history)previous.put(m);
        try {
            if(turn.request.matches("(?s).*(?:시간|분\\s*정도|사람.*싫|조용|북적).*")){constraints.addLast(turn.request.substring(0,Math.min(300,turn.request.length())));while(constraints.size()>8)constraints.removeFirst();}
            JSONObject body=new JSONObject().put("lease_id",lease.id).put("request_nonce",lease.nonce).put("delegation_id",id)
                .put("request",turn.request).put("revision",turn.revision).put("history",previous).put("rejected",new JSONArray(task.rejected()))
                .put("constraints",new JSONArray(constraints))
                .put("location",currentLocation==null?JSONObject.NULL:currentLocation);
            if(turn.previous!=null)body.put("current_candidate",candidateJson(turn.previous));
            if(driveContext)BRAIN.execute(()->runDriveBundle(g,id,turn,body));
            else BRAIN.execute(()->runBrain(g,id,turn,body));
        }catch(Exception ignored){session.commentary(g,id,"현재 정보를 확인하지 못했어. 다시 말해줄래?");}
    }
    private JSONObject candidateJson(ConversationTask.Candidate c)throws Exception{return new JSONObject().put("provider","KAKAO_LOCAL").put("id",c.id).put("name",c.name).put("longitude",c.longitude).put("latitude",c.latitude);}
    private static void stage(ConversationTask.Turn turn,String marker){Log.i(TAG,"TURN="+turn.revision+" "+marker);}
    private void remember(ConversationTask.Turn turn,String content){
        try{history.addLast(new JSONObject().put("role","user").put("content",turn.request));history.addLast(new JSONObject().put("role","assistant").put("content",content));while(history.size()>12)history.removeFirst();}catch(Exception ignored){}
    }
    private void runDriveBundle(long g,String id,ConversationTask.Turn turn,JSONObject initial){
        try {
            if(!task.current(turn))return;
            JSONObject bundle=driveBundle;
            long now=System.currentTimeMillis();
            if(!usableDriveBundle(bundle,now)){
                bundle=collectDriveBundle(g,id,turn,initial);
                // Safe reads may survive a stale conversational turn, never authority.
                retainDriveBundle(g,bundle);
                if(!usableDriveBundle(bundle,System.currentTimeMillis()))throw new IllegalArgumentException("invalid_provider_context");
            }else stage(turn,"CONTEXT_READY");
            if(!task.current(turn))return;
            boolean explain=turn.previous!=null&&turn.request.matches("(?s).*(?:뭐가.*좋|왜|어떤|설명|좋은.*이유).*" );
            List<ConversationRecommendation.Evidence> rows=providerEvidence(bundle);
            List<String> hard=new ArrayList<>();JSONArray limits=initial.getJSONArray("constraints");
            for(int i=0;i<limits.length();i++)hard.add(limits.getString(i));
            ConversationRecommendation.Evidence selected=ConversationRecommendation.select(rows,task.rejected(),hard,explain?turn.previous:null,System.currentTimeMillis());
            if(selected==null){
                main.post(()->{if(fresh(g,turn)){stage(turn,"FINAL_RESULT=NONE");session.commentary(g,id,"확인한 실제 장소 중 현재 시간·거리 조건에 맞는 곳을 찾지 못했어. 조건을 조금 바꿔볼까?");stage(turn,"COMMENTARY_SENT");}});return;
            }
            String content=explain?selected.explanation():selected.recommendation(verifiedWeather(bundle,System.currentTimeMillis()));
            if(explain){
                Future<JSONObject> pending=null;
                try{
                    JSONObject row=null;JSONArray source=bundle.getJSONArray("candidates");
                    for(int i=0;i<source.length();i++)if(selected.candidate.id.equals(source.getJSONObject(i).optString("id")))row=source.getJSONObject(i);
                    JSONObject request=new JSONObject(initial.toString()).put("mode","context_bundle").put("location",bundle.getJSONObject("location"))
                        .put("candidates",new JSONArray().put(row)).put("current_candidate_id",selected.candidate.id).put("enrichment_only",true);
                    if(bundle.has("information_token"))request.put("information_token",bundle.getString("information_token"));
                    if(!task.current(turn))return;
                    pending=ENRICHMENT.submit(()->enrichDrive(request));
                    JSONObject answer=pending.get(1200,TimeUnit.MILLISECONDS);
                    if(!id.equals(answer.getString("delegation_id"))||answer.getJSONArray("tools").length()!=0||
                        answer.isNull("candidate_id")||!selected.candidate.id.equals(answer.getString("candidate_id")))throw new IllegalArgumentException("invalid_enrichment_candidate");
                    String improved=answer.getString("content");
                    if(improved.trim().isEmpty()||improved.length()>1000)throw new IllegalArgumentException("invalid_enrichment_content");
                    content=improved;stage(turn,"FINAL_ENRICHMENT=PASS");
                }catch(Exception failure){stage(turn,"FINAL_FAIL="+enrichmentFailure(failure));stage(turn,"FINAL_ENRICHMENT=FALLBACK");}
                finally{if(pending!=null&&!pending.isDone())pending.cancel(true);}
            }else stage(turn,"FINAL_ENRICHMENT=FALLBACK"); // No paid Sol call is needed for first/rejected-place selection.
            final String spoken=content;
            main.post(()->{
                if(!fresh(g,turn)||!selected.fresh(System.currentTimeMillis()))return;
                if(!task.propose(turn,selected.candidate,System.currentTimeMillis()))return;
                stage(turn,"FINAL_RESULT=CANDIDATE");stage(turn,"CANDIDATE_BOUND");
                remember(turn,spoken);session.commentary(g,id,spoken);stage(turn,"COMMENTARY_SENT");
            });
        }catch(Exception failure){
            main.post(()->{if(fresh(g,turn)){stage(turn,"FINAL_RESULT=NONE");session.commentary(g,id,"지금 실제 장소와 이동 시간을 확인하지 못했어. 잠시 뒤 다시 말해줄래?");stage(turn,"COMMENTARY_SENT");}});
        }
    }
    private static boolean usableDriveBundle(JSONObject bundle,long now){
        if(bundle==null)return false;
        JSONObject location=bundle.optJSONObject("location");
        if(location==null||now-bundle.optLong("checked_at_ms",0)<0||now-bundle.optLong("checked_at_ms",0)>60000)return false;
        for(String field:new String[]{"longitude","latitude","accuracy_m","captured_at_ms"})if(!(location.opt(field) instanceof Number))return false;
        double x=location.optDouble("longitude",Double.NaN),y=location.optDouble("latitude",Double.NaN),accuracy=location.optDouble("accuracy_m",Double.NaN);
        long age=now-location.optLong("captured_at_ms",0);
        return Double.isFinite(x)&&Double.isFinite(y)&&Double.isFinite(accuracy)&&x>=-180&&x<=180&&y>=-90&&y<=90&&accuracy>=0&&accuracy<=3000&&age>=0&&age<=90000;
    }
    private static List<ConversationRecommendation.Evidence> providerEvidence(JSONObject bundle)throws Exception{
        JSONArray source=bundle.getJSONArray("candidates");if(source.length()>15)throw new IllegalArgumentException("invalid_provider_count");
        Map<String,ConversationRecommendation.Evidence> rows=new LinkedHashMap<>();Set<String> duplicate=new HashSet<>();
        for(int i=0;i<source.length();i++){
            JSONObject row=source.getJSONObject(i);String id=row.optString("id");
            if(rows.containsKey(id)||duplicate.contains(id)){rows.remove(id);duplicate.add(id);continue;}
            try{
                for(String field:new String[]{"longitude","latitude","obtained_at_ms","duration_seconds","distance_m"})if(!(row.get(field) instanceof Number))throw new IllegalArgumentException("invalid_provider_number");
                double obtained=row.getDouble("obtained_at_ms");if(!Double.isFinite(obtained)||obtained!=Math.rint(obtained))throw new IllegalArgumentException("invalid_provider_time");
                ConversationTask.Candidate candidate=new ConversationTask.Candidate(row.getString("id"),row.getString("name"),row.getDouble("longitude"),row.getDouble("latitude"),row.getLong("obtained_at_ms"));
                rows.put(id,new ConversationRecommendation.Evidence(row.getString("provider"),candidate,row.optString("category"),row.optString("address"),row.getDouble("duration_seconds"),row.getDouble("distance_m")));
            }catch(Exception ignored){/* Invalid evidence never becomes a local candidate. */}
        }
        return new ArrayList<>(rows.values());
    }
    private static String verifiedWeather(JSONObject bundle,long now){
        JSONObject info=bundle.optJSONObject("information");if(info==null||!bundle.has("information_token")||!info.optBoolean("available"))return null;
        long age=now-info.optLong("checked_at_ms",0);JSONArray sources=info.optJSONArray("sources");String content=info.optString("content");
        if(age<0||age>120000||sources==null||sources.length()==0||content.isEmpty())return null;
        for(int i=0;i<sources.length();i++)if(sources.optJSONObject(i)==null||!sources.optJSONObject(i).optString("url").startsWith("https://"))return null;
        return content.substring(0,Math.min(220,content.length()));
    }
    private synchronized void retainDriveBundle(long g,JSONObject bundle)throws Exception{
        if(!resumed||session.currentLease(g)==null)return;
        if(driveBundle==null||bundle.getLong("checked_at_ms")>=driveBundle.getLong("checked_at_ms"))driveBundle=bundle;
    }
    protected JSONObject driveLocation(long g,ConversationTask.Turn turn)throws Exception{return locationForRequest(g,turn);}
    protected List<PlaceCandidate> drivePlaces(String query,JSONObject location){return ConversationTools.searchDrive(query,location);}
    protected JSONArray driveEta(JSONObject location,List<PlaceCandidate> found){return ConversationTools.eta(location,found);}
    protected JSONObject driveWeatherContext(JSONObject location){return ConversationTools.administrativeContext(location);}
    protected JSONObject collectDriveBundle(long g,String id,ConversationTask.Turn turn,JSONObject initial)throws Exception {
        JSONObject location;
        try{location=driveLocation(g,turn);}catch(Exception e){throw new ConversationReadBatch.Failure("CONTEXT");}
        stage(turn,"CONTEXT_READY");
        List<java.util.concurrent.Callable<List<PlaceCandidate>>> searches=new ArrayList<>();
        for(String query:new String[]{"전망대","공원","호수"})searches.add(()->drivePlaces(query,location));
        ConversationReadBatch.Result<PlaceCandidate,JSONObject,JSONArray> reads=ConversationReadBatch.collect(READS,searches,()->{
            try{
                if(!task.current(turn))return null;
                JSONObject weatherRequest=new JSONObject(initial.toString()).put("mode","context_bundle")
                    .put("location",driveWeatherContext(location));
                JSONObject weather=post("/v1/brain/information",weatherRequest);
                if(!id.equals(weather.optString("delegation_id")))throw new IllegalStateException();
                stage(turn,"WEATHER_READY="+(weather.getJSONObject("information").optBoolean("available")?"YES":"NO"));return weather;
            }catch(Exception e){stage(turn,"WEATHER_FAIL="+(e instanceof BrokerFailure&&"CONTEXT".equals(((BrokerFailure)e).weatherStage)?"CONTEXT":"REQUEST"));return null;}
        },found->{
            Map<String,PlaceCandidate> unique=new LinkedHashMap<>();for(PlaceCandidate p:found)unique.putIfAbsent(p.getId(),p);
            stage(turn,"PLACE_COUNT="+unique.size());
            JSONArray routes=driveEta(location,new ArrayList<>(unique.values()));stage(turn,"ETA_READY");return routes;
        },25000);
        Map<String,PlaceCandidate> unique=new LinkedHashMap<>();for(PlaceCandidate p:reads.places)unique.putIfAbsent(p.getId(),p);
        JSONArray rows=new JSONArray();long obtained=System.currentTimeMillis();
        for(int i=0;i<reads.eta.length();i++){
            JSONObject route=reads.eta.getJSONObject(i);PlaceCandidate p=unique.get(route.getString("candidate_id"));if(p==null)continue;
            rows.put(ConversationTools.candidate(p).put("obtained_at_ms",obtained).put("duration_seconds",route.getInt("duration_seconds")).put("distance_m",route.getInt("distance_m")));
        }
        if(rows.length()==0)throw new ConversationReadBatch.Failure("ETA");
        JSONObject bundle=new JSONObject().put("location",location).put("candidates",rows).put("checked_at_ms",obtained);
        // Only an already completed, well-formed weather result can accompany ETA.
        if(reads.weather!=null){
            JSONObject information=reads.weather.optJSONObject("information");
            String token=reads.weather.optString("information_token","");
            if(information!=null&&!token.isEmpty())bundle.put("information_token",token).put("information",information);
        }
        return bundle;
    }
    private void runBrain(long g,String id,ConversationTask.Turn turn,JSONObject initial){
        try {
            JSONObject request=initial;
            for(int step=0;step<10;step++){
                if(!task.current(turn))return;
                JSONObject answer=post("/v1/brain/delegate",request);
                if(!id.equals(answer.optString("delegation_id")))throw new IllegalStateException("delegation_mismatch");
                JSONArray tools=answer.optJSONArray("tools");
                if(tools==null)throw new IllegalStateException("missing_tools");
                if(tools.length()==0){String content=answer.getString("content");main.post(()->{
                    if(!fresh(g,turn))return;
                    if(ConversationTask.isApprovalRequest(turn.request)&&!task.canApprove(turn,System.currentTimeMillis())){
                        session.commentary(g,id,"현재 목적지를 정확히 다시 확인해야 해. 어느 곳으로 갈까?");return;
                    }
                    try{history.addLast(new JSONObject().put("role","user").put("content",turn.request));history.addLast(new JSONObject().put("role","assistant").put("content",content));while(history.size()>12)history.removeFirst();}catch(Exception ignored){}
                    session.commentary(g,id,content);
                    // The existing candidate must predate this approval. Tool output alone never approves an action.
                    if(task.canApprove(turn,System.currentTimeMillis())){
                        navigationTurn=turn;navigationSpeechSeen=false;
                        main.postDelayed(()->{if(navigationTurn==turn)navigationTurn=null;},15000);
                    }
                });return;}
                if(tools.length()!=1)throw new IllegalStateException("invalid_tool_count");
                JSONObject tool=tools.getJSONObject(0);Object result;
                try{result=executeTool(g,turn,tool,answer.getString("continuation"),initial);}
                catch(Exception ignored){result=new JSONObject().put("available",false).put("reason","tool_unavailable");}
                if(!task.current(turn))return;
                request=new JSONObject().put("lease_id",initial.getString("lease_id")).put("request_nonce",initial.getString("request_nonce"))
                    .put("delegation_id",id).put("continuation",answer.getString("continuation"))
                    .put("tool_results",new JSONArray().put(new JSONObject().put("call_id",tool.getString("call_id")).put("result",result)));
            }
            throw new IllegalStateException("tool_step_limit");
        }catch(Exception ignored){main.post(()->{if(fresh(g,turn))session.commentary(g,id,"지금 실제 정보를 확인하지 못했어. 확인되지 않은 장소나 날씨로 안내하지 않을게.");});}
    }
    private JSONObject locationForRequest(long g,ConversationTask.Turn turn)throws Exception{
        JSONObject cached=currentLocation;
        if(cached!=null&&System.currentTimeMillis()-cached.getLong("captured_at_ms")>=0&&System.currentTimeMillis()-cached.getLong("captured_at_ms")<=60000)return cached;
        CountDownLatch ready=new CountDownLatch(1);java.util.concurrent.atomic.AtomicReference<JSONObject> value=new java.util.concurrent.atomic.AtomicReference<>();
        main.post(()->{if(!fresh(g,turn)||!locationPermission()){ready.countDown();return;}
            locationRequest=ConversationTools.locate(this,fix->{try{JSONObject found=ConversationTools.location(fix);currentLocation=found;value.set(found);}catch(Exception ignored){}ready.countDown();},error->ready.countDown());});
        if(!ready.await(21,TimeUnit.SECONDS)||value.get()==null)throw new IllegalStateException("current_location_unavailable");
        return value.get();
    }
    private Object executeTool(long g,ConversationTask.Turn turn,JSONObject tool,String continuation,JSONObject initial)throws Exception{
        if(!task.current(turn))throw new IllegalStateException("stale_turn");
        JSONObject args=tool.getJSONObject("arguments");
        switch(tool.getString("name")){
            case "get_current_location_context":return ConversationTools.administrativeContext(locationForRequest(g,turn));
            case "get_current_time_context":return new JSONObject().put("now",java.time.Instant.now().toString()).put("timezone",java.util.TimeZone.getDefault().getID());
            case "get_current_information":return post("/v1/brain/information",new JSONObject().put("lease_id",initial.getString("lease_id")).put("request_nonce",initial.getString("request_nonce"))
                .put("delegation_id",initial.getString("delegation_id")).put("continuation",continuation).put("query",args.getString("query")));
            case "search_real_places":{
                List<PlaceCandidate> found=ConversationTools.search(args.getString("query"),locationForRequest(g,turn));JSONArray data=new JSONArray();
                for(PlaceCandidate p:found){if(task.rejected(p.getId()))continue;places.put(p.getId(),p);
                    evidence.put(p.getId(),new ConversationTask.Candidate(p.getId(),p.getName(),p.getLongitude(),p.getLatitude(),System.currentTimeMillis()));data.put(ConversationTools.candidate(p));}
                return new JSONObject().put("provider","KAKAO_LOCAL").put("candidates",data).put("checked_at_ms",System.currentTimeMillis());
            }
            case "get_driving_eta":{
                JSONArray ids=args.getJSONArray("candidate_ids");if(ids.length()<1||ids.length()>5)throw new IllegalArgumentException();
                List<PlaceCandidate> candidates=new ArrayList<>();for(int i=0;i<ids.length();i++){String candidateId=ids.getString(i);PlaceCandidate p=places.get(candidateId);if(p==null||task.rejected(candidateId))throw new IllegalArgumentException();candidates.add(p);}
                return new JSONObject().put("provider","KAKAO_DIRECTIONS").put("routes",ConversationTools.eta(locationForRequest(g,turn),candidates)).put("checked_at_ms",System.currentTimeMillis());
            }
            case "prepare_navigation_destination":{
                ConversationTask.Candidate exact=evidence.get(args.getString("candidate_id"));
                if(!task.propose(turn,exact,System.currentTimeMillis()))throw new IllegalStateException("candidate_not_current");
                return new JSONObject().put("proposal",candidateJson(exact)).put("candidate_revision",task.candidateRevision()).put("task_revision",turn.revision).put("execution","NOT_EXECUTED");
            }
            default:throw new IllegalArgumentException("unknown_tool");
        }
    }
    private final class Orb extends View{
        final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);ConversationSession.State state=ConversationSession.State.IDLE;
        Orb(){super(ConversationActivity.this);setContentDescription("ASRA 음성 상태");}
        protected void onDraw(Canvas canvas){super.onDraw(canvas);float x=getWidth()/2f,y=getHeight()/2f,r=Math.min(getWidth(),getHeight())*.29f;
            boolean speaking=state==ConversationSession.State.ASSISTANT_SPEAKING||state==ConversationSession.State.GREETING;
            float wave=speaking?(float)Math.sin(SystemClock.uptimeMillis()/250.0)*dp(5):0;
            paint.setShader(new RadialGradient(x-r*.2f,y-r*.3f,r*1.7f,new int[]{Color.rgb(182,244,236),Color.rgb(48,176,180),Color.rgb(14,64,91)},null,Shader.TileMode.CLAMP));
            canvas.drawCircle(x,y,r+wave,paint);paint.setShader(null);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(dp(1));paint.setColor(Color.rgb(35,100,121));canvas.drawCircle(x,y,r+dp(14)+wave,paint);paint.setStyle(Paint.Style.FILL);
            if(speaking)postInvalidateDelayed(50);
        }
    }
}
