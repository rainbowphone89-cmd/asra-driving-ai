package com.rainbowphone89.asra.live;

import java.util.*;
import java.util.regex.*;

/** Read-only Kakao/ETA authority. No model output, network or navigation API. */
public final class ConversationRecommendation {
    public static final class Evidence {
        public final ConversationTask.Candidate candidate;
        public final String category,address,searchIntent,categoryGroup;
        public final int seconds,meters;
        public Evidence(String provider,ConversationTask.Candidate candidate,String category,String address,double seconds,double meters){
            this(provider,candidate,category,address,seconds,meters,"DRIVE_RECOMMENDATION","");
        }
        public Evidence(String provider,ConversationTask.Candidate candidate,String category,String address,double seconds,double meters,String searchIntent,String categoryGroup){
            if(!"KAKAO_LOCAL".equals(provider)||candidate==null||!Double.isFinite(seconds)||seconds!=Math.rint(seconds)||seconds<0||seconds>86400||
                !Double.isFinite(meters)||meters!=Math.rint(meters)||meters<0||meters>2000000)throw new IllegalArgumentException("invalid_provider_eta");
            this.candidate=candidate;this.category=clean(category,200);this.address=clean(address,300);this.seconds=(int)seconds;this.meters=(int)meters;this.searchIntent=clean(searchIntent,100);this.categoryGroup=clean(categoryGroup,200);
        }
        public boolean fresh(long now){return now-candidate.obtainedAt>=0&&now-candidate.obtainedAt<=120000;}
        public String recommendation(String weather){return (weather==null?"현재 날씨는 지금 확인하지 못했지만, ":weather+" ")+candidate.name+"은 여기서 편도 약 "+minutes()+"분이야. 한번 가볼까?";}
        public String explanation(){return candidate.name+"은 "+(category.isEmpty()?"카카오에서 확인한 실제 장소야. ":"카카오에서 "+category+"으로 분류된 곳이야. ")+
            (address.isEmpty()?"":"주소는 "+address+"이야. ")+"여기서 편도 약 "+minutes()+"분, 운전 거리 약 "+String.format(Locale.ROOT,"%.1f",meters/1000.0)+"km야.";}
        private int minutes(){return (int)Math.ceil(seconds/60.0);}
    }
    private static String clean(String s,int max){return s==null?"":s.replaceAll("[\\p{Cntrl}]"," ").substring(0,Math.min(s.length(),max));}
    private static final Pattern TIME=Pattern.compile("([0-9]+(?:\\.[0-9]+)?|한|두|세|네|반)\\s*(시간|분)(?:\\s*(반))?");
    private static final Pattern TARGET=Pattern.compile("^\\s*(?:정도|쯤|가량)");
    private static final Pattern MAXIMUM=Pattern.compile("^\\s*(?:(?:정도|쯤|가량)\\s*)?(?:이내|안에|안쪽|넘지)");
    private static final Pattern MAXIMUM_PREFIX=Pattern.compile("최대\\s*$");
    private static final Pattern DISTANCE=Pattern.compile("([0-9]+(?:\\.[0-9]+)?)\\s*(?:km|킬로미터)",Pattern.CASE_INSENSITIVE);
    private static double number(String s){switch(s){case "한":return 1;case "두":return 2;case "세":return 3;case "네":return 4;case "반":return .5;default:return Double.parseDouble(s);}}
    public static Evidence select(List<Evidence> rows,List<String> rejected,List<String> constraints,ConversationTask.Candidate keep,long now){
        double maxSeconds=Double.POSITIVE_INFINITY,maxMeters=Double.POSITIVE_INFINITY,targetSeconds=Double.NaN;
        for(String text:constraints){
            Matcher time=TIME.matcher(text);double seconds=0;boolean found=false;int start=0,end=0;
            while(time.find()){if(!found)start=time.start();found=true;end=time.end();seconds+=number(time.group(1))*("시간".equals(time.group(2))?3600:60);if(time.group(3)!=null&&"시간".equals(time.group(2)))seconds+=1800;}
            if(found&&seconds>0){
                double oneWay=seconds/(text.contains("왕복")?2:1);
                // Explicit maximum wins; approximate duration is a ranking target, never an invented cap/minimum.
                String suffix=text.substring(end);
                if(TARGET.matcher(suffix).find()&&!MAXIMUM.matcher(suffix).find()&&!MAXIMUM_PREFIX.matcher(text.substring(0,start)).find())targetSeconds=oneWay;
                else maxSeconds=Math.min(maxSeconds,oneWay);
            }
            Matcher distance=DISTANCE.matcher(text);while(distance.find())maxMeters=Math.min(maxMeters,number(distance.group(1))*1000/(text.contains("왕복")?2:1));
        }
        Evidence best=null;
        for(Evidence row:rows){
            if(!row.fresh(now)||rejected.contains(row.candidate.id)||row.seconds>maxSeconds||row.meters>maxMeters||
                (keep!=null&&!ConversationTask.same(keep,row.candidate)))continue;
            // Stable provider order breaks equal real-ETA scores; never model coordinates.
            double score=Double.isNaN(targetSeconds)?row.seconds:Math.abs(row.seconds-targetSeconds);
            double previous=best==null?Double.POSITIVE_INFINITY:Double.isNaN(targetSeconds)?best.seconds:Math.abs(best.seconds-targetSeconds);
            if(best==null||score<previous)best=row;
        }
        return best;
    }
    public static Evidence selectDrive(List<Evidence> rows,List<String> rejected,List<String> constraints,String request,long now){
        List<Evidence> eligible=new ArrayList<>();
        for(Evidence row:rows)if(ConversationDriveEligibility.eligible(row.searchIntent,row.candidate.name,row.category,row.categoryGroup,request))eligible.add(row);
        return select(eligible,rejected,constraints,null,now);
    }
    private ConversationRecommendation(){}
}
