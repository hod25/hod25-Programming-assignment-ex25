package test;

import java.util.concurrent.*;
import java.util.function.Consumer;
import java.util.function.Function;

public class MyFuture<V> implements Future<V>{

  private V value;
  private boolean isSet = false;
  private boolean isCancelled = false;
  private final Object lock = new Object();

  public void set(V value) {
    synchronized (lock) {
      if (isSet || isCancelled) {
        throw new IllegalStateException("Value already set or cancelled");
      }
      this.value = value;
      isSet = true;
      lock.notifyAll();
    }
  }

  @Override
  public boolean cancel(boolean mayInterruptIfRunning) {
    synchronized (lock) {
      if (isSet || isCancelled) {
        return false;
      }
      isCancelled = true;
      lock.notifyAll();
      return true;
    }
  }

  @Override
  public boolean isCancelled() {
    synchronized (lock) {
      return isCancelled;
    }
  }

  @Override
  public boolean isDone() {
    synchronized (lock) {
      return isSet || isCancelled;
    }
  }

  @Override
  public V get() throws InterruptedException, ExecutionException {
    synchronized (lock) {
      while (!isSet && !isCancelled) {
        lock.wait();
      }
      if (isCancelled) {
        throw new CancellationException();
      }
      return value;
    }
  }

  @Override
  public V get(long timeout, TimeUnit unit) throws InterruptedException, ExecutionException, TimeoutException {
    long millis = unit.toMillis(timeout);
    long endTime = System.currentTimeMillis() + millis;
    synchronized (lock) {
      while (!isSet && !isCancelled) {
        long waitTime = endTime - System.currentTimeMillis();
        if (waitTime <= 0) {
          throw new TimeoutException();
        }
        lock.wait(waitTime);
      }
      if (isCancelled) {
        throw new CancellationException();
      }
      return value;
    }
  }


  public <R> MyFuture<R> thenApply(Function<V,R> f){
    MyFuture<R> next = new MyFuture<>();
    new Thread(() -> {
      try {
        R result = f.apply(get());
        next.set(result);
      } catch (Exception e) {
        next.cancel(false);
      }
    }).start();
    return next;
  }

  public void thenAccept(Consumer<V> c){
    new Thread(() -> {
      try {
        c.accept(get());
      } catch (Exception e) {
        // ignore
      }
    }).start();
  }

}
