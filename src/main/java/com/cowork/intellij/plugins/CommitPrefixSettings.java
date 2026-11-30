package com.cowork.intellij.plugins;

import com.intellij.openapi.components.*;
import com.intellij.util.xmlb.XmlSerializerUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@State(
    name = "CommitPrefixSettings",
    storages = @Storage("commit-prefix-settings.xml")
)
@Service
public final class CommitPrefixSettings implements PersistentStateComponent<CommitPrefixSettings> {
    // Make sure this is true by default
    public boolean isPrefixEnabled = false; 
    
    public static CommitPrefixSettings getInstance() {
        return ServiceManager.getService(CommitPrefixSettings.class);
    }
    
    @Nullable
    @Override
    public CommitPrefixSettings getState() {
        return this;
    }
    
    @Override
    public void loadState(@NotNull CommitPrefixSettings state) {
        XmlSerializerUtil.copyBean(state, this);
    }
}
