package com.rainbowphone89.asra.live;

import java.util.regex.Pattern;

/** Local intent filter for real provider evidence; it never supplies destination authority. */
public final class ConversationDriveEligibility {
    private static final Pattern DESTINATION=Pattern.compile("공원|관광|명소|전망대|자연|휴양림|수목원|호수|저수지|하천|강변|계곡|산책|해변|해수욕장|문화유적|사찰|박물관|전시|문화시설|레저|유원지|등산|해안|폭포|산림|정원|둘레길");
    private static final Pattern UNRELATED=Pattern.compile("미용|병원|의원|약국|학원|부동산|자동차\\s*(?:정비|수리)|세탁|금융|은행|소매|쇼핑|유통|마트|편의점|마사지");
    private static final Pattern FOOD=Pattern.compile("음식점|식당|카페|커피|찻집|제과|패스트푸드|주점");
    private static final Pattern LODGING=Pattern.compile("숙박|호텔|모텔|펜션|여관|게스트하우스");
    private static final Pattern FOOD_REQUEST=Pattern.compile("맛집|식당|음식|먹(?:을|으러|고)|밥|식사");
    private static final Pattern CAFE_REQUEST=Pattern.compile("카페|커피|찻집");
    public static boolean eligible(String intent,String name,String category,String group,String request){
        if(!("DRIVE_RECOMMENDATION".equals(intent)||"공원".equals(intent)||"전망대".equals(intent)||"호수".equals(intent)))return false;
        name=value(name);category=value(category);group=value(group);request=value(request);
        String classification=category+" "+group;
        // Provider classification wins over a keyword match in the business name.
        if(UNRELATED.matcher(classification).find()||name.matches(".*(?:미용실|병원|의원|약국|학원|부동산|정비소|세탁소|마사지|마트|편의점|은행).*" )||
            group.matches(".*\\b(?:BK9|HP8|PM9|AC5|SC4|MT1|CS2)\\b.*"))return false;
        if(LODGING.matcher(classification+" "+name).find()||group.contains("AD5"))return LODGING.matcher(request).find();
        if(FOOD.matcher(classification+" "+name).find()||group.contains("FD6")||group.contains("CE7")){
            boolean cafe=group.contains("CE7")||CAFE_REQUEST.matcher(classification+" "+name).find();
            return cafe?CAFE_REQUEST.matcher(request).find():FOOD_REQUEST.matcher(request).find();
        }
        if(DESTINATION.matcher(classification).find()||group.contains("AT4")||group.contains("CT1"))return true;
        // Avoid single-character substring matches such as '산' inside an unrelated shop name.
        return DESTINATION.matcher(name).find()||name.matches(".*(?:산|강|사찰)$");
    }
    private static String value(String text){return text==null?"":text;}
    private ConversationDriveEligibility(){}
}
