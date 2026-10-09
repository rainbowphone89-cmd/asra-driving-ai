package com.rainbowphone89.asra.live;

import java.util.*;
import java.util.regex.Pattern;

/** Session-only task and exact provider authority. No model coordinates or navigation API. */
public final class ConversationTask {
    private static final Pattern APPROVAL=Pattern.compile("^(?:(?:좋아|응|그래|네)[\\s,.!]*|좋아\\s*)?(?:거기(?:로)?|그쪽(?:으로)?)[\\s]*(?:가자|안내해|안내해\\s*줘|길\\s*안내해\\s*줘)[\\s.!~]*$");
    private static final Pattern REJECTION=Pattern.compile(".*(?:많이\\s*가봤|다른\\s*(?:데|곳)|거긴?\\s*싫|거기는\\s*싫).*",Pattern.DOTALL);
    public static final class Candidate {
        public final String id,name; public final double longitude,latitude; public final long obtainedAt;
        public Candidate(String id,String name,double x,double y,long now){
            if(id==null||id.isEmpty()||id.length()>100||name==null||name.isEmpty()||name.length()>200||
                !Double.isFinite(x)||!Double.isFinite(y)||x< -180||x>180||y< -90||y>90)throw new IllegalArgumentException("invalid_provider_candidate");
            this.id=id;this.name=name;longitude=x;latitude=y;obtainedAt=now;
        }
    }
    public static final class Turn {
        public final long revision; public final String request; public final Candidate previous; public final boolean settled;
        Turn(long r,String s,Candidate p,boolean settled){revision=r;request=s;previous=p;this.settled=settled;}
    }
    private long revision=0,candidateRevision=0; private Candidate candidate; private boolean consumed=false;
    private final Set<String> rejected=new LinkedHashSet<>(),delegations=new HashSet<>();
    public synchronized void changed(){revision++;}
    public synchronized Turn begin(String id,String request){
        return begin(id,request,true);
    }
    public synchronized Turn begin(String id,String request,boolean settled){
        if(id==null||id.isEmpty()||id.length()>200||delegations.size()>=20||!delegations.add(id)||request==null||request.trim().isEmpty())return null;
        request=request.trim();if(request.length()>1200)return null;
        if(REJECTION.matcher(request).matches()&&candidate!=null){rejected.add(candidate.id);candidate=null;candidateRevision++;}
        return new Turn(revision,request,candidate,settled);
    }
    public synchronized boolean current(Turn turn){return turn!=null&&turn.revision==revision&&!consumed;}
    public synchronized boolean propose(Turn turn,Candidate exact,long now){
        if(!current(turn)||exact==null||rejected.contains(exact.id)||now-exact.obtainedAt<0||now-exact.obtainedAt>120000)return false;
        if(APPROVAL.matcher(turn.request).matches()&&(turn.previous==null||!same(turn.previous,exact)))return false;
        candidate=exact;candidateRevision++;return true;
    }
    public synchronized Candidate candidate(){return candidate;}
    public synchronized List<String> rejected(){return new ArrayList<>(rejected);}
    public synchronized boolean rejected(String id){return rejected.contains(id);}
    public synchronized long candidateRevision(){return candidateRevision;}
    public static boolean isApprovalRequest(String request){return request!=null&&APPROVAL.matcher(request.trim()).matches();}
    public synchronized boolean canApprove(Turn turn,long now){
        if(!current(turn)||!turn.settled||!APPROVAL.matcher(turn.request).matches()||candidate==null||turn.previous==null||
            !same(turn.previous,candidate)||rejected.contains(candidate.id)||now-candidate.obtainedAt<0||now-candidate.obtainedAt>120000)return false;
        return true;
    }
    public synchronized Candidate approve(Turn turn,long now){
        if(!canApprove(turn,now))return null;
        consumed=true;return candidate;
    }
    public synchronized void retire(){revision++;candidate=null;consumed=true;}
    public static boolean same(Candidate a,Candidate b){return a.id.equals(b.id)&&a.name.equals(b.name)&&Double.compare(a.longitude,b.longitude)==0&&Double.compare(a.latitude,b.latitude)==0;}
}
