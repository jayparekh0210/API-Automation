package com.automation.objectmanager;

import com.automation.datareader.ConfigFileReader;

public class FileReaderManager {

    private static final FileReaderManager INSTANCE = new FileReaderManager();
    private volatile ConfigFileReader configFileReader;

    private FileReaderManager() {
        // Singleton
    }

    public static FileReaderManager getInstance() {
        return INSTANCE;
    }

    public ConfigFileReader getConfigReader() {
        if (configFileReader == null) {
            synchronized (this) {
                if (configFileReader == null) {
                    configFileReader = new ConfigFileReader();
                }
            }
        }
        return configFileReader;
    }
}