package com.rainbowphone89.asra.live;

import java.util.*;
import java.util.concurrent.*;
import java.util.function.Function;

/** Bounded read-only fan-out. One batched ETA follows all place searches, alongside information. */
public final class ConversationReadBatch {
    public static final class Result<T,W,E> {
        public final List<T> places; public final W weather; public final E eta;
        Result(List<T> p,W w,E e){places=p;weather=w;eta=e;}
    }
    public static <T,W,E> Result<T,W,E> collect(ExecutorService pool,List<Callable<List<T>>> searches,
            Callable<W> information,Function<List<T>,E> eta,long timeoutMs) throws Exception {
        long deadline=System.nanoTime()+TimeUnit.MILLISECONDS.toNanos(timeoutMs);
        List<Future<?>> pending=new ArrayList<>();
        Future<W> weather=pool.submit(information);pending.add(weather);
        List<Future<List<T>>> places=new ArrayList<>();
        for(Callable<List<T>> search:searches){Future<List<T>> f=pool.submit(search);places.add(f);pending.add(f);}
        try {
            List<T> found=new ArrayList<>();
            for(Future<List<T>> f:places){
                try {found.addAll(await(f,deadline));}
                catch(ExecutionException ignored){/* Independent source failure does not erase other real candidates. */}
            }
            if(found.isEmpty())throw new IllegalStateException("real_places_unavailable");
            List<T> snapshot=Collections.unmodifiableList(found);
            Future<E> routes=pool.submit(()->eta.apply(snapshot));pending.add(routes);
            return new Result<>(snapshot,await(weather,deadline),await(routes,deadline));
        } finally {for(Future<?> f:pending)if(!f.isDone())f.cancel(true);}
    }
    private static <T> T await(Future<T> future,long deadline)throws Exception {
        long remaining=deadline-System.nanoTime();
        if(remaining<=0)throw new TimeoutException("context_deadline");
        return future.get(remaining,TimeUnit.NANOSECONDS);
    }
}
