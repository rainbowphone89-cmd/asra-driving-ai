package com.rainbowphone89.asra.live;
import com.rainbowphone89.asra.KNApplication;
import android.view.View;
import android.view.ViewGroup;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;
@RunWith(RobolectricTestRunner.class)
@Config(application=KNApplication.class,sdk=34)
public class ConversationHomeTest {
    private void noMap(View v){assertFalse(v.getClass().getName().contains("KNNavi"));if(v instanceof ViewGroup)for(int i=0;i<((ViewGroup)v).getChildCount();i++)noMap(((ViewGroup)v).getChildAt(i));}
    @Test public void C1_A01_defaultHomeIsConversationWithoutMap(){org.robolectric.android.controller.ActivityController<ConversationActivity> c=Robolectric.buildActivity(ConversationActivity.class).create();try{ConversationActivity a=c.get();ViewGroup content=a.findViewById(android.R.id.content);assertEquals("ASRA_CONVERSATION_HOME",content.getChildAt(0).getContentDescription());noMap(content);assertFalse(((KNApplication)RuntimeEnvironment.getApplication()).getNavigationInstalled());}finally{c.destroy();}}
    @Test public void legacyAudioEnginesAbsentFromConversationActivity(){for(java.lang.reflect.Field f:ConversationActivity.class.getDeclaredFields()){assertFalse(f.getType().getName().contains("SpeechRecognizer"));assertFalse(f.getType().getName().contains("TextToSpeech"));}}
}
