package dev.minimalide.app.daemon;

import dev.minimalide.app.daemon.IBuildCallback;

interface IBuildDaemon {
    void build(String projectPath, IBuildCallback callback);
    void cancel();
}
