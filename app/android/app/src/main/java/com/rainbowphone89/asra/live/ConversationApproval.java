package com.rainbowphone89.asra.live;

import java.text.Normalizer;
import java.util.regex.Pattern;

/** Explicit local intent only. Candidate/currentness/settled-speech authority stays in ConversationTask. */
public final class ConversationApproval {
    private static final Pattern NEGATIVE=Pattern.compile("아니|말고|말자|하지마|가지마|안가|다른데|다른곳|싫|취소|정정|대신");
    private static final Pattern COMMAND=Pattern.compile("^(?:(?:좋아|응|그래|네|그럼|그러면|이제|바로))*(?:거기(?:로)?|그쪽(?:으로)?|그곳(?:으로)?)(?:가자|갑시다|안내해(?:줘)?|길안내해(?:줘)?|출발하자|출발해(?:줘)?)$");
    public static boolean accepts(String request){
        if(request==null||request.length()>1200)return false;
        String normalized=Normalizer.normalize(request,Normalizer.Form.NFKC).replaceAll("[\\s\\p{Z},.!~。]","");
        return !NEGATIVE.matcher(normalized).find()&&COMMAND.matcher(normalized).matches();
    }
    private ConversationApproval(){}
}
