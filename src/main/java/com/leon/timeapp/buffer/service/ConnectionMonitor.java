package com.leon.timeapp.buffer.service;

public interface ConnectionMonitor {
    void setDbAvailable(boolean dbAvailable);

    boolean isDbAvailable();
}
