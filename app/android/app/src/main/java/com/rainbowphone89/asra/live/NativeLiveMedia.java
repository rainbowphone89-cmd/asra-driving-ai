package com.rainbowphone89.asra.live;

import android.content.Context;
import android.os.Handler;
import android.os.SystemClock;
import org.json.JSONObject;
import org.webrtc.*;
import org.webrtc.audio.JavaAudioDeviceModule;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Map;

/** Standard native PeerConnection. Media never travels through the ASRA HTTP server. */
public final class NativeLiveMedia implements ConversationSession.Media {
    public interface Listener {
        void offer(long generation,String sdp);
        void event(long generation,JSONObject event);
        void audio(long generation,boolean user,boolean assistant);
        void failure(long generation,String category);
    }
    private final Context context; private final Handler main; private final Listener listener; private final long generation;
    private PeerConnectionFactory factory; private JavaAudioDeviceModule adm;
    private PeerConnection peer; private AudioSource source; private AudioTrack input, output;
    private RtpSender sender;
    private DataChannel channel; private boolean disposed=false, sentOffer=false, localSet=false, silenced=false;
    private final Runnable statsTick=new Runnable() { public void run() {
        if(disposed||peer==null) return;
        peer.getStats(report -> {
            boolean user=false, assistant=false;
            for(RTCStats stat:report.getStatsMap().values()) {
                Map<String,Object> m=stat.getMembers(); Object level=m.get("audioLevel");
                if(level instanceof Number && ((Number)level).doubleValue()>0.025) {
                    if("media-source".equals(stat.getType()) && "audio".equals(m.get("kind"))) user=true;
                    if("inbound-rtp".equals(stat.getType()) && "audio".equals(m.get("kind"))) assistant=true;
                }
            }
            final boolean u=user,a=assistant;
            main.post(()->{if(!disposed) listener.audio(generation,u,a);});
        });
        main.postDelayed(this,250);
    }};
    public NativeLiveMedia(Context context,Handler main,long generation,Listener listener) {
        this.context=context.getApplicationContext(); this.main=main; this.generation=generation; this.listener=listener;
    }
    private void failed(String category) { main.post(()->{if(!disposed)listener.failure(generation,category);}); }
    @Override public void start(long ignored) {
        PeerConnectionFactory.initialize(PeerConnectionFactory.InitializationOptions.builder(context).createInitializationOptions());
        adm=JavaAudioDeviceModule.builder(context).setUseHardwareAcousticEchoCanceler(true).setUseHardwareNoiseSuppressor(true).createAudioDeviceModule();
        factory=PeerConnectionFactory.builder().setAudioDeviceModule(adm).createPeerConnectionFactory();
        PeerConnection.RTCConfiguration config=new PeerConnection.RTCConfiguration(Collections.emptyList());
        config.sdpSemantics=PeerConnection.SdpSemantics.UNIFIED_PLAN;
        peer=factory.createPeerConnection(config,new PeerConnection.Observer() {
            public void onSignalingChange(PeerConnection.SignalingState s) {}
            public void onIceConnectionChange(PeerConnection.IceConnectionState s) {
                if(s==PeerConnection.IceConnectionState.FAILED) failed("ice_failed");
                if(s==PeerConnection.IceConnectionState.DISCONNECTED) {
                    main.postDelayed(()->{if(!disposed&&peer!=null&&peer.iceConnectionState()==PeerConnection.IceConnectionState.DISCONNECTED)failed("ice_disconnected");},3000);
                }
            }
            public void onIceConnectionReceivingChange(boolean r) {}
            public void onIceGatheringChange(PeerConnection.IceGatheringState s) { if(s==PeerConnection.IceGatheringState.COMPLETE) main.post(()->submitOffer()); }
            public void onIceCandidate(IceCandidate c) {}
            public void onIceCandidatesRemoved(IceCandidate[] c) {}
            public void onAddStream(MediaStream s) {}
            public void onRemoveStream(MediaStream s) {}
            public void onDataChannel(DataChannel c) {}
            public void onRenegotiationNeeded() {}
            public void onAddTrack(RtpReceiver receiver,MediaStream[] streams) {
                MediaStreamTrack track=receiver.track();
                if(track instanceof AudioTrack) main.post(()->{if(!disposed) {output=(AudioTrack)track; output.setEnabled(!silenced);}});
            }
        });
        if(peer==null) throw new IllegalStateException("native_peer_unavailable");
        MediaConstraints audio=new MediaConstraints();
        audio.optional.add(new MediaConstraints.KeyValuePair("echoCancellation","true"));
        audio.optional.add(new MediaConstraints.KeyValuePair("noiseSuppression","true"));
        source=factory.createAudioSource(audio); input=factory.createAudioTrack("asra-microphone",source);
        sender=peer.addTrack(input,Collections.singletonList("asra-voice"));
        channel=peer.createDataChannel("oai-events",new DataChannel.Init());
        if(channel==null) throw new IllegalStateException("native_channel_unavailable");
        channel.registerObserver(new DataChannel.Observer() {
            public void onBufferedAmountChange(long p) {}
            public void onStateChange() { if(!disposed&&channel!=null&&channel.state()==DataChannel.State.CLOSED)failed("data_channel_closed"); }
            public void onMessage(DataChannel.Buffer buffer) {
                if(buffer.binary || buffer.data.remaining()>131072) return;
                byte[] bytes=new byte[buffer.data.remaining()]; buffer.data.get(bytes);
                try {
                    JSONObject event=new JSONObject(new String(bytes,StandardCharsets.UTF_8));
                    main.post(()->{if(!disposed)listener.event(generation,event);});
                } catch(Exception e) { failed("data_channel_invalid_json"); }
            }
        });
        peer.createOffer(new SdpAdapter() {
            @Override public void onCreateSuccess(SessionDescription offer) {
                main.post(()->{if(!disposed)peer.setLocalDescription(new SdpAdapter() {
                    @Override public void onSetSuccess() { main.post(()->{localSet=true;submitOffer();}); }
                    @Override public void onSetFailure(String reason) { failed("local_sdp_failed"); }
                },offer);});
            }
            @Override public void onCreateFailure(String reason) { failed("sdp_offer_failed"); }
        },new MediaConstraints());
        main.post(statsTick);
    }
    private void submitOffer() {
        if(disposed||sentOffer||!localSet||peer.iceGatheringState()!=PeerConnection.IceGatheringState.COMPLETE) return;
        SessionDescription local=peer.getLocalDescription();
        if(local==null) return; sentOffer=true; listener.offer(generation,local.description);
    }
    @Override public void answer(String sdp) {
        if(disposed) return;
        peer.setRemoteDescription(new SdpAdapter() {
            @Override public void onSetFailure(String reason) { failed("remote_sdp_failed"); }
        },new SessionDescription(SessionDescription.Type.ANSWER,sdp));
    }
    private void send(JSONObject data) {
        if(disposed||channel==null||channel.state()!=DataChannel.State.OPEN ||
            !channel.send(new DataChannel.Buffer(ByteBuffer.wrap(data.toString().getBytes(StandardCharsets.UTF_8)),false))) throw new IllegalStateException("channel_send_failed");
    }
    @Override public void greeting() {
        try { send(new JSONObject().put("type","session.instructions.append").put("event_id","asra-greeting-"+generation)
            .put("delegation_id",JSONObject.NULL).put("content","지금 바로 한국어로 자연스럽게 ‘오늘은 어디로 가볼까?’라는 의미로 먼저 인사해. 그 다음 멈추고 사용자의 답을 들어.")); }
        catch(Exception e) { throw new IllegalStateException("greeting_send_failed"); }
    }
    @Override public void closeCommand() {
        try { send(new JSONObject().put("type","session.close").put("event_id","asra-close-"+generation)); }
        catch(Exception e) { throw new IllegalStateException("close_send_failed"); }
    }
    @Override public void unavailable(String delegationId) {
        try {send(new JSONObject().put("type","session.commentary.append").put("event_id","asra-unavailable-"+generation+"-"+SystemClock.elapsedRealtime())
            .put("delegation_id",delegationId).put("content","현재 정보, 위치, 날씨, 장소 검색과 길안내 기능이 아직 연결되지 않았어. 지금은 확인하거나 실행할 수 없고, 일반 대화는 계속할 수 있어."));}
        catch(Exception e){throw new IllegalStateException("capability_unavailable_send_failed");}
    }
    @Override public void commentary(String delegationId,String content) {
        try {send(new JSONObject().put("type","session.commentary.append")
            .put("event_id","asra-brain-"+generation+"-"+SystemClock.elapsedRealtime())
            .put("delegation_id",delegationId).put("content",content));}
        catch(Exception e){throw new IllegalStateException("brain_commentary_send_failed");}
    }
    @Override public void silence() {
        silenced=true;
        if(input!=null)input.setEnabled(false);
        if(sender!=null&&peer!=null){peer.removeTrack(sender);sender=null;}
        if(input!=null){input.dispose();input=null;}
        if(source!=null){source.dispose();source=null;}
        if(output!=null)output.setEnabled(false);
    }
    @Override public void dispose() {
        if(disposed) return; disposed=true; main.removeCallbacks(statsTick);
        if(channel!=null) {channel.unregisterObserver();channel.close();channel.dispose();channel=null;}
        if(peer!=null) {peer.close();peer.dispose();peer=null;}
        if(input!=null) {input.dispose();input=null;}
        // Remote tracks belong to PeerConnection, not this owner.
        output=null;
        if(source!=null) {source.dispose();source=null;}
        if(factory!=null) {factory.dispose();factory=null;}
        if(adm!=null) {adm.release();adm=null;}
    }
    private static class SdpAdapter implements SdpObserver {
        public void onCreateSuccess(SessionDescription s) {}
        public void onSetSuccess() {}
        public void onCreateFailure(String error) {}
        public void onSetFailure(String error) {}
    }
}
