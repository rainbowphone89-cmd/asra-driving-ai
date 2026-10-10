package com.rainbowphone89.asra.live;

import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;

public class ConversationDriveEligibilityTest {
    private static final long NOW=1000000;
    private ConversationRecommendation.Evidence row(String id,String name,String category,String group,int eta){
        return new ConversationRecommendation.Evidence("KAKAO_LOCAL",new ConversationTask.Candidate(id,name,128.6,36.8,NOW),category,"실제 주소",eta,12000,"DRIVE_RECOMMENDATION",group);
    }
    @Test public void salonIsExcludedForEveryScenicSearchEvenWhenNameContainsTheKeyword(){
        for(String intent:new String[]{"공원","전망대","호수"})assertFalse(ConversationDriveEligibility.eligible(intent,intent+"미용실","가정,생활 > 미용 > 미용실","","한 시간 정도 드라이브"));
    }
    @Test public void unrelatedBusinessCannotWinTheDurationTarget(){
        ConversationRecommendation.Evidence salon=row("salon","호수미용실","가정,생활 > 미용 > 미용실","",3600),park=row("park","실제 공원","여행 > 관광,명소 > 공원","AT4",2520);
        assertSame(park,ConversationRecommendation.selectDrive(Arrays.asList(salon,park),Collections.emptyList(),Arrays.asList("한 시간 정도"),"드라이브",NOW));
    }
    @Test public void positiveProviderDestinationCategoriesRemainEligible(){
        for(String category:new String[]{"공원","관광명소","자연 > 휴양림","수목원","저수지","하천","계곡","문화유적","사찰","박물관","전시 > 문화시설","레저","해수욕장"})assertTrue(category,ConversationDriveEligibility.eligible("DRIVE_RECOMMENDATION","실제 목적지",category,"","드라이브"));
        assertTrue(ConversationDriveEligibility.eligible("호수","실제 호수","","","드라이브"));
        assertTrue(ConversationDriveEligibility.eligible("전망대","실제 목적지","","AT4","드라이브"));
        assertFalse(ConversationDriveEligibility.eligible("일반 쇼핑","실제 공원","공원","AT4","드라이브"));
    }
    @Test public void unrelatedClassificationOverridesScenicNameAndGroup(){
        for(String category:new String[]{"병원","의원","약국","학원","부동산","자동차 정비","세탁","금융","쇼핑,유통 > 소매","마사지"})assertFalse(category,ConversationDriveEligibility.eligible("공원","호수공원",category,"AT4","드라이브"));
        for(String group:new String[]{"BK9","HP8","PM9","AC5","SC4","MT1","CS2"})assertFalse(ConversationDriveEligibility.eligible("공원","호수공원","",group,"드라이브"));
    }
    @Test public void foodCafeAndLodgingOnlyRequireTheirExplicitRequestedIntent(){
        assertFalse(ConversationDriveEligibility.eligible("호수","호수카페","음식점 > 카페","CE7","드라이브"));
        assertTrue(ConversationDriveEligibility.eligible("호수","호수카페","음식점 > 카페","CE7","카페 가는 드라이브"));
        assertFalse(ConversationDriveEligibility.eligible("공원","공원식당","음식점","FD6","드라이브"));
        assertTrue(ConversationDriveEligibility.eligible("공원","공원식당","음식점","FD6","맛집 드라이브"));
        assertFalse(ConversationDriveEligibility.eligible("호수","호수펜션","숙박","AD5","드라이브"));
        assertTrue(ConversationDriveEligibility.eligible("호수","호수펜션","숙박","AD5","펜션 찾아줘"));
    }
    @Test public void noEligibleCandidateReturnsNoneWithoutUnrelatedFallback(){
        assertNull(ConversationRecommendation.selectDrive(Arrays.asList(row("salon","호수미용실","미용실","",3600),row("shop","공원마트","쇼핑,유통","MT1",3000)),Collections.emptyList(),Arrays.asList("한 시간 정도"),"드라이브",NOW));
    }
    @Test public void relevantCachedCandidatesKeepTargetOrderAndRejectedExclusion(){
        List<ConversationRecommendation.Evidence> rows=Arrays.asList(row("salon","호수미용실","미용실","",3600),row("first","실제 공원","공원","",2520),row("second","실제 수목원","수목원","",1440));
        assertEquals("first",ConversationRecommendation.selectDrive(rows,Collections.emptyList(),Arrays.asList("한 시간 정도"),"드라이브",NOW).candidate.id);
        assertEquals("second",ConversationRecommendation.selectDrive(rows,Arrays.asList("first"),Arrays.asList("한 시간 정도"),"다른 데",NOW).candidate.id);
    }
}
