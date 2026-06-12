package com.kisansathi.service;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import org.springframework.stereotype.Service;

@Service
public class SyncJobManager {

    private final ConcurrentHashMap<String, AtomicBoolean> stopFlags = new ConcurrentHashMap<>();
    private final Set<String> runningJobs = ConcurrentHashMap.newKeySet();

    public void markStarted(String jobId) {
        stopFlags.put(jobId, new AtomicBoolean(false));
        runningJobs.add(jobId);
    }

    public void markFinished(String jobId) {
        runningJobs.remove(jobId);
        stopFlags.remove(jobId);
    }

    public void requestStop(String jobId) {
        AtomicBoolean flag = stopFlags.get(jobId);
        if (flag != null) {
            flag.set(true);
        }
    }

    public void requestStopAll() {
        stopFlags.values().forEach(flag -> flag.set(true));
    }

    public boolean isStopRequested(String jobId) {
        AtomicBoolean flag = stopFlags.get(jobId);
        return flag != null && flag.get();
    }

    public boolean isRunning(String jobId) {
        return runningJobs.contains(jobId);
    }

    public List<String> getRunningJobs() {
        return runningJobs.stream().sorted().toList();
    }
}
