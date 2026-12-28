package cn.liuxingyu.liuparticles.manager;

import java.util.ArrayDeque;
import java.util.Queue;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

/** Keep save, remove and reset in submission order even on a parallel scheduler. */
final class GroupWriteQueue {
    private final Queue<Runnable> pending = new ArrayDeque<>();
    private final Executor scheduler;
    private final Consumer<RuntimeException> onFailure;
    private boolean scheduled;

    GroupWriteQueue(Executor scheduler, Consumer<RuntimeException> onFailure) {
        this.scheduler = scheduler;
        this.onFailure = onFailure;
    }

    void submit(Runnable task) {
        synchronized (this.pending) {
            this.pending.add(task);
            if (this.scheduled) return;
            this.scheduled = true;
        }
        try {
            this.scheduler.execute(this::drain);
        } catch (RuntimeException failure) {
            synchronized (this.pending) {
                this.scheduled = false;
            }
            throw failure;
        }
    }

    // A final drain may race an already scheduled worker during disable.
    synchronized void drain() {
        while (true) {
            Runnable next;
            synchronized (this.pending) {
                next = this.pending.poll();
                if (next == null) {
                    this.scheduled = false;
                    return;
                }
            }
            try {
                next.run();
            } catch (RuntimeException failure) {
                this.onFailure.accept(failure);
            }
        }
    }
}
