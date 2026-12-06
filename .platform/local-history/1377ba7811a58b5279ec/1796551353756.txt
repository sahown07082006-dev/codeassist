package dev.minimalide.app.daemon;

interface IBuildCallback {
    void onBuildLog(String message);
    void onBuildFinished(boolean success, String outputPath);
}
