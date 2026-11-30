package net.easecation.eccommons;

/**
 * ECCommons 所需的全部平台能力：日志与异步任务调度。
 * 平台在启动时调用 {@link #install} 装入实现（Nukkit、Paper、Velocity 各一份）。
 * 未装入时使用默认实现：日志输出到标准错误，异步任务在守护线程执行并在同一线程完成回调，只适合测试。
 */
public final class ECCommonsRuntime {

    public interface Logger {
        void alert(String message);

        void alert(String message, Throwable throwable);

        void warn(String message);

        void info(String message);

        void debug(String message);

        void debug(String message, Throwable throwable);
    }

    /** 与 Nukkit AsyncTask 语义一致：onRun 在异步线程执行，结束后 onCompletion 在主线程执行。 */
    public abstract static class Task {
        public abstract void onRun();

        public void onCompletion() {
        }

        protected boolean isVirtual() {
            return false;
        }

        public final boolean virtual() {
            return isVirtual();
        }
    }

    public interface Scheduler {
        void scheduleAsyncTask(Task task);
    }

    private static volatile Logger logger = new Logger() {
        @Override
        public void alert(String message) {
            System.err.println("[ECCommons] " + message);
        }

        @Override
        public void alert(String message, Throwable throwable) {
            System.err.println("[ECCommons] " + message);
            if (throwable != null) throwable.printStackTrace();
        }

        @Override
        public void warn(String message) {
            System.err.println("[ECCommons] " + message);
        }

        @Override
        public void info(String message) {
        }

        @Override
        public void debug(String message) {
        }

        @Override
        public void debug(String message, Throwable throwable) {
        }
    };

    private static volatile Scheduler scheduler = task -> {
        Runnable body = () -> {
            task.onRun();
            task.onCompletion();
        };
        if (task.virtual()) {
            Thread.ofVirtual().name("ECCommons Default Async").start(body);
        } else {
            Thread.ofPlatform().daemon().name("ECCommons Default Async").start(body);
        }
    };

    private ECCommonsRuntime() {
    }

    public static void install(Logger newLogger, Scheduler newScheduler) {
        if (newLogger != null) logger = newLogger;
        if (newScheduler != null) scheduler = newScheduler;
    }

    public static Logger logger() {
        return logger;
    }

    public static void schedule(Task task) {
        scheduler.scheduleAsyncTask(task);
    }
}
