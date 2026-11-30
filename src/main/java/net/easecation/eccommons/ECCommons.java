package net.easecation.eccommons;

import cn.nukkit.Server;
import cn.nukkit.plugin.PluginBase;
import cn.nukkit.scheduler.AsyncTask;
import cn.nukkit.utils.TextFormat;

public class ECCommons extends PluginBase {

    private static ECCommons instance;

    public static ECCommons getInstance() {
        return instance;
    }

    @Override
    public void onLoad() {
        instance = this;
        // 异步原语不再直接依赖 Nukkit：在这里把 Nukkit 的日志与异步调度装给 ECCommonsRuntime。
        // 行为与原先相同：onRun 在异步线程（按 isVirtual 选虚拟线程），onCompletion 在主线程。
        ECCommonsRuntime.install(new ECCommonsRuntime.Logger() {
            @Override
            public void alert(String message) {
                getLogger().alert(TextFormat.RED + message);
            }

            @Override
            public void alert(String message, Throwable throwable) {
                getLogger().alert(TextFormat.RED + message, throwable);
            }

            @Override
            public void warn(String message) {
                getLogger().warning(message);
            }

            @Override
            public void info(String message) {
                getLogger().info(TextFormat.GREEN + message);
            }

            @Override
            public void debug(String message) {
                getLogger().debug(TextFormat.GREEN + message);
            }

            @Override
            public void debug(String message, Throwable throwable) {
                getLogger().debug(TextFormat.RED + message, throwable);
            }
        }, task -> Server.getInstance().getScheduler().scheduleAsyncTask(this, new AsyncTask() {
            @Override
            public void onRun() {
                task.onRun();
            }

            @Override
            public void onCompletion(Server server) {
                task.onCompletion();
            }

            @Override
            protected boolean isVirtual() {
                return task.virtual();
            }
        }));
    }

    @Override
    public void onEnable() {
        getLogger().info("ECCommons enabled!");
    }

    @Override
    public void onDisable() {
        getLogger().info("ECCommons disabled!");
    }

}
