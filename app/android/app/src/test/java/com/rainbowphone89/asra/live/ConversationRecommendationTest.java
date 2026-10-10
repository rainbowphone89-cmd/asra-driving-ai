package com.rainbowphone89.asra.live;

import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;

public class ConversationRecommendationTest {
    private static final long NOW=1000000;
    private ConversationRecommendation.Evidence row(String id,int seconds,long obtained){return new ConversationRecommendation.Evidence("KAKAO_LOCAL",new ConversationTask.Candidate(id,"실제 "+id,128.6,36.8,obtained),"공원","실제 주소",seconds,12000);}
    private ConversationRecommendation.Evidence pick(List<ConversationRecommendation.Evidence> rows,List<String> rejected,String limit){return ConversationRecommendation.select(rows,rejected,Arrays.asList(limit),null,NOW);}
    @Test public void eligibleEtaOrderIsDeterministicAndEqualEtaKeepsProviderOrder(){
        ConversationRecommendation.Evidence first=row("first",1800,NOW),second=row("second",1200,NOW),tie=row("tie",1200,NOW);
        assertSame(second,pick(Arrays.asList(first,second,tie),Collections.emptyList(),"한 시간 정도 드라이브"));
    }
    @Test public void rejectedCandidateCanNeverReturn(){assertEquals("second",pick(Arrays.asList(row("first",600,NOW),row("second",1200,NOW)),Arrays.asList("first"),"한 시간").candidate.id);}
    @Test public void oneWayAndRoundTripTimeLimitsUseRealEta(){
        List<ConversationRecommendation.Evidence> rows=Arrays.asList(row("first",2400,NOW));
        assertNotNull(pick(rows,Collections.emptyList(),"한 시간"));assertNull(pick(rows,Collections.emptyList(),"왕복 한 시간"));
        assertNotNull(pick(rows,Collections.emptyList(),"45분"));assertNull(pick(rows,Collections.emptyList(),"30분"));
    }
    @Test public void numericCombinedAndHalfHourConstraintsRemainComputable(){
        List<ConversationRecommendation.Evidence> rows=Arrays.asList(row("first",5400,NOW));
        assertNotNull(pick(rows,Collections.emptyList(),"1시간 30분"));assertNotNull(pick(rows,Collections.emptyList(),"한 시간 반"));
        assertNull(pick(rows,Collections.emptyList(),"반 시간"));
    }
    @Test public void hardDistanceLimitAndOriginalLimitSurviveNextTurn(){
        assertNull(pick(Arrays.asList(row("first",1200,NOW)),Collections.emptyList(),"10km 이내"));
        assertNull(ConversationRecommendation.select(Arrays.asList(row("first",2400,NOW)),Collections.emptyList(),Arrays.asList("30분","다른 데"),null,NOW));
    }
    @Test public void staleOrFutureEvidenceNeverSelects(){assertNull(pick(Arrays.asList(row("old",1200,NOW-120001),row("future",1200,NOW+1)),Collections.emptyList(),"한 시간"));}
    @Test public void explanationKeepsExactIdentityAndNeverSubstitutes(){
        ConversationRecommendation.Evidence first=row("first",1800,NOW),second=row("second",1200,NOW);
        assertSame(first,ConversationRecommendation.select(Arrays.asList(first,second),Collections.emptyList(),Collections.emptyList(),first.candidate,NOW));
        assertNull(ConversationRecommendation.select(Arrays.asList(second),Collections.emptyList(),Collections.emptyList(),first.candidate,NOW));
    }
    @Test public void invalidProviderEtaAndCoordinatesAreRejected(){
        for(double seconds:new double[]{-1,1.5,Double.NaN,86401})try{new ConversationRecommendation.Evidence("KAKAO_LOCAL",row("valid",1200,NOW).candidate,"","",seconds,100);fail();}catch(IllegalArgumentException expected){}
        try{new ConversationRecommendation.Evidence("MODEL",row("valid",1200,NOW).candidate,"","",1200,100);fail();}catch(IllegalArgumentException expected){}
        try{new ConversationTask.Candidate("bad","bad",181,36,NOW);fail();}catch(IllegalArgumentException expected){}
    }
    @Test public void fallbackOnlySpeaksActualNameEtaCategoryAddressAndDistance(){
        ConversationRecommendation.Evidence row=row("first",1201,NOW);
        assertTrue(row.recommendation(null).contains("현재 날씨는 지금 확인하지 못했지만"));assertTrue(row.recommendation(null).contains("21분"));
        assertTrue(row.explanation().contains("실제 주소"));assertTrue(row.explanation().contains("12.0km"));
        assertFalse(row.explanation().contains("주차"));assertFalse(row.explanation().contains("경치"));assertFalse(row.explanation().contains("영업"));
    }
}
