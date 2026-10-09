package com.rainbowphone89.asra.live;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConversationTaskTest {
    private ConversationTask.Candidate candidate(String id){return new ConversationTask.Candidate(id,id,128.6,36.8,1000);}
    @Test public void rejectionRetainedAndSecondExactCandidateReplacesFirst(){
        ConversationTask task=new ConversationTask();task.changed();
        ConversationTask.Turn first=task.begin("one","한 시간 드라이브");assertTrue(task.propose(first,candidate("first"),2000));
        task.changed();ConversationTask.Turn second=task.begin("two","거긴 많이 가봤어. 다른 데.");
        assertTrue(task.rejected("first"));assertNull(task.candidate());assertFalse(task.propose(second,candidate("first"),3000));
        assertTrue(task.propose(second,candidate("second"),3000));assertEquals("second",task.candidate().id);
    }
    @Test public void exactApprovalOnceWithoutRedundantYes(){
        ConversationTask task=new ConversationTask();task.changed();task.propose(task.begin("one","추천해"),candidate("real"),2000);
        task.changed();ConversationTask.Turn turn=task.begin("two","좋아. 거기로 가자.");assertNotNull(task.approve(turn,3000));assertNull(task.approve(turn,3000));
    }
    @Test public void unboundPartialCorrectionStaleAndRejectedCannotExecute(){
        ConversationTask task=new ConversationTask();task.changed();assertNull(task.approve(task.begin("none","거기로 가자"),2000));
        task.propose(task.begin("one","추천해"),candidate("real"),2000);
        for(String request:new String[]{"거기로 가","거기로 가자 아니 다른 데","거긴 뭐가 좋아?"}){task.changed();assertNull(task.approve(task.begin(request,request),3000));}
        task.changed();ConversationTask.Turn old=task.begin("old","거기로 가자");task.changed();assertNull(task.approve(old,3000));
        ConversationTask.Turn expired=task.begin("expired","거기로 가자");assertNull(task.approve(expired,122000));
    }
    @Test public void modelCannotReplaceApprovedCandidateOrReuseDelegation(){
        ConversationTask task=new ConversationTask();task.changed();task.propose(task.begin("one","추천해"),candidate("real"),2000);
        task.changed();ConversationTask.Turn approval=task.begin("two","거기로 안내해");assertFalse(task.propose(approval,candidate("invented"),3000));assertNull(task.begin("two","거기로 안내해"));
    }
    @Test public void transcriptGapWithoutCapturedSettledSpeechCannotApprove(){
        ConversationTask task=new ConversationTask();task.changed();task.propose(task.begin("one","추천해"),candidate("real"),2000);
        task.changed();assertNull(task.approve(task.begin("two","거기로 가자",false),3000));
    }
    @Test public void handoffOnlyOpaqueInProcessTokenOneShot(){
        String token=ConversationNavigationHandoff.publish(candidate("real"),"거기로 가자",2,1,2000);
        assertNull(ConversationNavigationHandoff.take("model-generated",2000));assertNotNull(ConversationNavigationHandoff.take(token,2000));assertNull(ConversationNavigationHandoff.take(token,2000));
    }
}
