package com.rainbowphone89.asra.live;

import java.util.*;
import java.util.concurrent.*;
import java.util.function.Function;

/** Provider deadline only. Weather is sampled if already done; it never delays ETA evidence. */
public final class ConversationReadBatch {
    public static final class Failure extends Exception {
        public final String stage;
        Failure(String stage){super(stage);this.stage=stage;}
    }
    public static final class Result<T,W,E> {
        public final List<T> places; public final W weather; public final E eta;
        Result(List<T> p,W w,E e){places=p;weather=w;eta=e;}
    }
    public static <T,W,E> Result<T,W,E> collect(ExecutorService pool,List<Callable<List<T>>> searches,
            Callable<W> information,Function<List<T>,E> eta,long timeoutMs) throws Exception {
        long deadline=System.nanoTime()+TimeUnit.MILLISECONDS.toNanos(timeoutMs);
        List<Future<?>> pending=new ArrayList<>();
        Future<W> weather=pool.submit(information);
        List<Future<List<T>>> places=new ArrayList<>();
        for(Callable<List<T>> search:searches){Future<List<T>> f=pool.submit(search);places.add(f);pending.add(f);}
        try {
            List<T> found=new ArrayList<>();
            try {
                for(Future<List<T>> f:places){
                    try {found.addAll(await(f,deadline));}
                    catch(ExecutionException ignored){/* One source failure does not erase other candidates. */}
                }
            } catch(TimeoutException e){throw new Failure("PLACE");}
            if(found.isEmpty())throw new Failure("PLACE");
            List<T> snapshot=Collections.unmodifiableList(found);
            Future<E> routes=pool.submit(()->eta.apply(snapshot));pending.add(routes);
            E evidence;
            try {evidence=await(routes,deadline);}
            catch(ExecutionException|TimeoutException e){throw new Failure("ETA");}
            W optional=null;
            if(weather.isDone()&&!weather.isCancelled()){
                try {optional=weather.get();}catch(ExecutionException|CancellationException ignored){/* Optional context only. */}
            }
            return new Result<>(snapshot,optional,evidence);
        } finally {
            for(Future<?> f:pending)if(!f.isDone())f.cancel(true);
            if(!weather.isDone())weather.cancel(true);
        }
    }
    private static <T> T await(Future<T> future,long deadline)throws Exception {
        long remaining=deadline-System.nanoTime();
        if(remaining<=0)throw new TimeoutException("context_deadline");
        return future.get(remaining,TimeUnit.NANOSECONDS);
    }
}
