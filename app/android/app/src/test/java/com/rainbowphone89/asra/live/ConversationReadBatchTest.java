package com.rainbowphone89.asra.live;
import org.junit.Test;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.Assert.*;

public class ConversationReadBatchTest {
    @Test public void allSearchesAndWeatherOverlapAndEtaIsExactlyOneMultiDestinationBatch()throws Exception {
        ExecutorService pool=Executors.newFixedThreadPool(5),caller=Executors.newSingleThreadExecutor();
        CountDownLatch started=new CountDownLatch(4),release=new CountDownLatch(1),etaStarted=new CountDownLatch(1);
        AtomicInteger etaCalls=new AtomicInteger();
        try {
            List<Callable<List<String>>> searches=new ArrayList<>();
            for(String id:new String[]{"a","b","c"})searches.add(()->{started.countDown();assertTrue(release.await(5,TimeUnit.SECONDS));return Collections.singletonList(id);});
            Future<ConversationReadBatch.Result<String,String,Integer>> future=caller.submit(()->ConversationReadBatch.collect(pool,searches,
                ()->{started.countDown();assertTrue(release.await(5,TimeUnit.SECONDS));assertTrue(etaStarted.await(5,TimeUnit.SECONDS));return "verified-weather";},
                found->{etaCalls.incrementAndGet();assertEquals(Arrays.asList("a","b","c"),found);etaStarted.countDown();return found.size();},10000));
            assertTrue(started.await(5,TimeUnit.SECONDS));assertFalse(future.isDone());release.countDown();
            ConversationReadBatch.Result<String,String,Integer> result=future.get(5,TimeUnit.SECONDS);
            assertEquals(1,etaCalls.get());assertEquals("verified-weather",result.weather);assertEquals(Integer.valueOf(3),result.eta);
        } finally {release.countDown();etaStarted.countDown();caller.shutdownNow();pool.shutdownNow();}
    }
    @Test public void oneFailedSearchDoesNotEraseOtherRealCandidates()throws Exception {
        ExecutorService pool=Executors.newFixedThreadPool(4);
        try {ConversationReadBatch.Result<String,String,Integer> r=ConversationReadBatch.collect(pool,Arrays.asList(
            ()->{throw new IllegalStateException("provider-unavailable");},()->Collections.singletonList("real")),()->"weather",List::size,5000);
            assertEquals(Collections.singletonList("real"),r.places);assertEquals(Integer.valueOf(1),r.eta);
        } finally {pool.shutdownNow();}
    }
    @Test public void allEmptyPlacesNeverInvokesEta()throws Exception {
        ExecutorService pool=Executors.newFixedThreadPool(2);AtomicInteger eta=new AtomicInteger();
        try {try{ConversationReadBatch.collect(pool,Collections.singletonList(Collections::emptyList),()->"weather",rows->{eta.incrementAndGet();return 0;},5000);fail();}
            catch(IllegalStateException expected){assertEquals("real_places_unavailable",expected.getMessage());}assertEquals(0,eta.get());
        } finally {pool.shutdownNow();}
    }
    @Test public void wholeContextDeadlineCancelsHungReadsInsteadOfLongSequentialWait()throws Exception {
        ExecutorService pool=Executors.newFixedThreadPool(3);CountDownLatch never=new CountDownLatch(1),interrupted=new CountDownLatch(1);
        try {try{ConversationReadBatch.collect(pool,Collections.singletonList(()->Collections.singletonList("real")),
            ()->{try{never.await();return "weather";}catch(InterruptedException e){interrupted.countDown();throw e;}},List::size,100);fail();}
            catch(TimeoutException expected){assertTrue(interrupted.await(5,TimeUnit.SECONDS));}
        } finally {never.countDown();pool.shutdownNow();}
    }
}
