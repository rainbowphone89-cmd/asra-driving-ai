package com.rainbowphone89.asra.live;

import java.util.UUID;

/** One in-process capability consumed by the existing Android Action Layer. Intent data cannot create it. */
public final class ConversationNavigationHandoff {
    public static final class Claim {
        public final ConversationTask.Candidate candidate; public final String approval;
        public final long taskRevision,candidateRevision,expiresAt;
        Claim(ConversationTask.Candidate c,String a,long t,long r,long expires){candidate=c;approval=a;taskRevision=t;candidateRevision=r;expiresAt=expires;}
    }
    private static String token; private static Claim pending;
    public static synchronized String publish(ConversationTask.Candidate exact,String approval,long taskRevision,long candidateRevision,long now){
        if(pending!=null||exact==null)throw new IllegalStateException("handoff_busy");
        token=UUID.randomUUID().toString();pending=new Claim(exact,approval,taskRevision,candidateRevision,Math.min(now+60000,exact.obtainedAt+120000));return token;
    }
    public static synchronized Claim take(String ticket,long now){
        if(token==null||!token.equals(ticket))return null;
        Claim result=pending;pending=null;token=null;return result!=null&&now<=result.expiresAt?result:null;
    }
    public static synchronized void cancel(String ticket){if(token!=null&&token.equals(ticket)){token=null;pending=null;}}
}
