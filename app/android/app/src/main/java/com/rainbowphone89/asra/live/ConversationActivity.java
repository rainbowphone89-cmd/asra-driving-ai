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
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ConversationActivity extends Activity implements NativeLiveMedia.Listener {
    private static final String TAG="ASRA.C1";
    private static final ExecutorService HTTP=Executors.newSingleThreadExecutor(r->{Thread t=new Thread(r,"asra-live-broker");t.setDaemon(true);return t;});
    private final Handler main=new Handler(Looper.getMainLooper());
    private ConversationSession session; private TextView status, input, output; private Button end, retry;
    private Orb orb; private boolean resumed=false, attempted=false; private AudioManager audio; private AudioFocusRequest focus;
    private int previousMode; private boolean previousSpeaker;
    private static ConversationActivity audioOwner;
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
        // Safe enum metadata only: never caption text, raw event/SDP, credential or provider error body.
        Log.i(TAG,"STATE="+state.name());
    }
    @Override protected void onResume(){super.onResume();resumed=true;session.foreground(true);if(!attempted){attempted=true;session.start(permission(),configured());if(!permission()&&configured())requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO},101);}}
    @Override public void onRequestPermissionsResult(int request,String[] p,int[] granted){super.onRequestPermissionsResult(request,p,granted);if(request==101&&resumed&&permission())session.start(true,configured());}
    @Override protected void onPause(){resumed=false;session.foreground(false);super.onPause();}
    @Override protected void onDestroy(){main.removeCallbacks(tick);session.destroy();releaseAudio();super.onDestroy();}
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
    public void audio(long g,boolean user,boolean assistant){session.audio(g,user,assistant);}
    public void failure(long g,String category){Log.i(TAG,"TRANSPORT_FAILURE="+category);session.failure(g,category,true);}
    public void event(long g,JSONObject e){
        String type=e.optString("type");
        switch(type){
            case "session.started":Log.i(TAG,"SESSION_STARTED MONOTONIC_MS="+SystemClock.elapsedRealtime());session.started(g,e.optJSONObject("session")!=null?e.optJSONObject("session").optString("id"):"");break;
            case "session.input_transcript.delta":session.transcript(g,true,e.optString("delta"));break;
            case "session.output_transcript.delta":session.transcript(g,false,e.optString("delta"));break;
            case "session.delegation.created":if(e.optJSONObject("delegation")!=null)session.unavailable(g,e.optJSONObject("delegation").optString("id"));break;
            case "session.usage.updated":if(e.optJSONObject("usage")!=null)session.usage(g,e.optJSONObject("usage").optDouble("seconds",Double.NaN));break;
            case "session.closed":
                JSONObject usage=e.optJSONObject("usage");double seconds=usage==null?Double.NaN:usage.optDouble("seconds",Double.NaN);
                session.closed(g,Double.isFinite(seconds)?seconds:null);break;
            case "error":session.close("error");break;
            default:break; // No tool/event delegation can reach navigation or the legacy interpreter.
        }
    }
    private JSONObject post(String route,JSONObject body)throws Exception{
        URI uri=URI.create(BuildConfig.MODEL_INTERPRETER_URL.replaceAll("/+$","")+route);
        if(!"https".equals(uri.getScheme()))throw new IllegalStateException("https_required");
        HttpURLConnection c=(HttpURLConnection)uri.toURL().openConnection();
        c.setInstanceFollowRedirects(false);c.setRequestMethod("POST");c.setConnectTimeout(15000);c.setReadTimeout(18000);c.setDoOutput(true);
        c.setRequestProperty("Content-Type","application/json");c.setRequestProperty("Authorization","Bearer "+BuildConfig.MODEL_INTERPRETER_DEV_TOKEN);
        byte[] bytes=body.toString().getBytes(StandardCharsets.UTF_8);c.setFixedLengthStreamingMode(bytes.length);
        try {try(java.io.OutputStream out=c.getOutputStream()){out.write(bytes);}int code=c.getResponseCode();
            if(code<200||code>=300)throw new BrokerFailure(code);
            try(java.io.InputStream in=c.getInputStream()){java.io.ByteArrayOutputStream data=new java.io.ByteArrayOutputStream();byte[] chunk=new byte[4096];int count;while((count=in.read(chunk))!=-1){if(data.size()+count>131072)throw new IllegalStateException("response_too_large");data.write(chunk,0,count);}return new JSONObject(new String(data.toByteArray(),StandardCharsets.UTF_8));}
        }finally{c.disconnect();}
    }
    private static final class BrokerFailure extends Exception{final int status;BrokerFailure(int status){this.status=status;}}
    private void createSession(long g,String offer,boolean reconnect,String previousNonce){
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
