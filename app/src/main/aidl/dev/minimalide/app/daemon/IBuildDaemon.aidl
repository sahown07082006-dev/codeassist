package dev.minimalide.app.daemon;

interface IBuildDaemon {
    void build(String projectPath, IBuildCallback callback);
    void cancel();
}
