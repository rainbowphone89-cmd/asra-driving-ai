package com.rainbowphone89.asra.live;
import org.junit.Test;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.Assert.*;

public class ConversationReadBatchTest {
    @Test public void allSearchesAndWeatherOverlapAndEtaIsExactlyOneMultiDestinationBatch()throws Exception {
        ExecutorService pool=Executors.newFixedThreadPool(5),caller=Executors.newSingleThreadExecutor();
        CountDownLatch started=new CountDownLatch(4),release=new CountDownLatch(1),etaStarted=new CountDownLatch(1),weatherReturned=new CountDownLatch(1);
        AtomicInteger etaCalls=new AtomicInteger();
        try {
            List<Callable<List<String>>> searches=new ArrayList<>();
            for(String id:new String[]{"a","b","c"})searches.add(()->{started.countDown();assertTrue(release.await(5,TimeUnit.SECONDS));return Collections.singletonList(id);});
            Future<ConversationReadBatch.Result<String,String,Integer>> future=caller.submit(()->ConversationReadBatch.collect(pool,searches,
                ()->{started.countDown();assertTrue(release.await(5,TimeUnit.SECONDS));assertTrue(etaStarted.await(5,TimeUnit.SECONDS));weatherReturned.countDown();return "verified-weather";},
                found->{etaCalls.incrementAndGet();assertEquals(Arrays.asList("a","b","c"),found);etaStarted.countDown();try{assertTrue(weatherReturned.await(5,TimeUnit.SECONDS));}catch(InterruptedException e){throw new AssertionError(e);}return found.size();},10000));
            assertTrue(started.await(5,TimeUnit.SECONDS));assertFalse(future.isDone());release.countDown();
            ConversationReadBatch.Result<String,String,Integer> result=future.get(5,TimeUnit.SECONDS);
            assertEquals(1,etaCalls.get());assertEquals(Integer.valueOf(3),result.eta);
            // Weather completion races the ETA completion; it is allowed to be absent.
            if(result.weather!=null)assertEquals("verified-weather",result.weather);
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
            catch(ConversationReadBatch.Failure expected){assertEquals("PLACE",expected.stage);}assertEquals(0,eta.get());
        } finally {pool.shutdownNow();}
    }
    @Test public void twelveSecondWeatherCannotDelayReadyEtaAndPendingWeatherIsCancelled()throws Exception {
        ExecutorService pool=Executors.newFixedThreadPool(3),caller=Executors.newSingleThreadExecutor();
        CountDownLatch never=new CountDownLatch(1),started=new CountDownLatch(1),interrupted=new CountDownLatch(1);
        try {
            Future<ConversationReadBatch.Result<String,String,Integer>> f=caller.submit(()->ConversationReadBatch.collect(pool,
                Collections.singletonList(()->{assertTrue(started.await(5,TimeUnit.SECONDS));return Collections.singletonList("real");}),
                ()->{started.countDown();try{never.await(12,TimeUnit.SECONDS);return "weather";}catch(InterruptedException e){interrupted.countDown();throw e;}},List::size,25000));
            ConversationReadBatch.Result<String,String,Integer> r=f.get(1,TimeUnit.SECONDS);
            assertEquals(Collections.singletonList("real"),r.places);assertEquals(Integer.valueOf(1),r.eta);assertNull(r.weather);
            assertTrue(interrupted.await(5,TimeUnit.SECONDS));
        } finally {never.countDown();caller.shutdownNow();pool.shutdownNow();}
    }
    @Test public void failedWeatherCannotFailRealPlaceAndEtaEvidence()throws Exception {
        ExecutorService pool=Executors.newFixedThreadPool(3);
        try {ConversationReadBatch.Result<String,String,Integer> r=ConversationReadBatch.collect(pool,
            Collections.singletonList(()->Collections.singletonList("real")),()->{throw new IllegalStateException("weather-http-failure");},List::size,5000);
            assertNull(r.weather);assertEquals(Integer.valueOf(1),r.eta);
        } finally {pool.shutdownNow();}
    }
    @Test public void providerDeadlineStillCancelsHungEta()throws Exception {
        ExecutorService pool=Executors.newFixedThreadPool(3);CountDownLatch never=new CountDownLatch(1),interrupted=new CountDownLatch(1);
        try {try{ConversationReadBatch.collect(pool,Collections.singletonList(()->Collections.singletonList("real")),()->"weather",rows->{
                try{never.await();return 1;}catch(InterruptedException e){interrupted.countDown();throw new RuntimeException(e);}},100);fail();}
            catch(ConversationReadBatch.Failure expected){assertEquals("ETA",expected.stage);assertTrue(interrupted.await(5,TimeUnit.SECONDS));}
        } finally {never.countDown();pool.shutdownNow();}
    }
}
