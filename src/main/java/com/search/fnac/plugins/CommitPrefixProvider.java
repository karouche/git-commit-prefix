package com.search.fnac.plugins;

import com.intellij.openapi.diagnostic.Logger;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.vcs.CheckinProjectPanel;
import com.intellij.openapi.vcs.VcsConfiguration;
import com.intellij.openapi.vcs.changes.CommitContext;
import com.intellij.openapi.vcs.checkin.CheckinHandler;
import com.intellij.openapi.vcs.checkin.CheckinHandlerFactory;
import com.intellij.openapi.vcs.ui.RefreshableOnComponent;
import git4idea.repo.GitRepository;
import git4idea.repo.GitRepositoryManager;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CommitPrefixProvider extends CheckinHandlerFactory {
    private static final Logger LOG = Logger.getInstance(CommitPrefixProvider.class);

    private static final Pattern PREFIX_PATTERN = Pattern.compile("[A-Z]+-\\d+");

    private boolean userExplicitlyKeptDifferentPrefix = false;
    
    @Override
    public @NotNull CheckinHandler createHandler(@NotNull CheckinProjectPanel commitPanel, @NotNull CommitContext commitContext) {
        // Reset the flag when creating a new handler
        userExplicitlyKeptDifferentPrefix = false;
        
        // Get settings from persistent storage
        CommitPrefixSettings settings = CommitPrefixSettings.getInstance();
        
        // Only validate and fix commit message if prefix feature is enabled
        if (settings.isPrefixEnabled) {
            // First validate any existing commit message
            SwingUtilities.invokeLater(() -> validateAndFixCommitMessage(commitPanel));
            
            // Then apply prefix if enabled and user hasn't explicitly kept a different prefix
            SwingUtilities.invokeLater(() -> {
                if (!userExplicitlyKeptDifferentPrefix) {
                    prefixCommitMessage(commitPanel);
                }
            });
        }
        
        return new CheckinHandler() {
            @Override
            public RefreshableOnComponent getBeforeCheckinConfigurationPanel() {
                return new RefreshableOnComponent() {
                    private final JCheckBox checkBox = new JCheckBox("Add Git commit prefix", settings.isPrefixEnabled);
                    
                    {
                        // Add an item listener to immediately apply prefix when checkbox is checked
                        checkBox.addItemListener(new ItemListener() {
                            @Override
                            public void itemStateChanged(ItemEvent e) {
                                if (e.getStateChange() == ItemEvent.SELECTED) {
                                    // Reset the flag when checkbox is checked
                                    userExplicitlyKeptDifferentPrefix = false;
                                    
                                    String commitMessage = commitPanel.getCommitMessage();
                                    if (commitMessage == null || commitMessage.trim().isEmpty()) {
                                        prefixCommitMessage(commitPanel);
                                    } else {
                                        // If there's already a message, validate it
                                        validateAndFixCommitMessage(commitPanel);
                                    }
                                }
                            }
                        });
                    }
                    
                    @Override
                    public JComponent getComponent() {
                        JPanel panel = new JPanel(new BorderLayout());
                        panel.add(checkBox, BorderLayout.WEST);
                        return panel;
                    }

                    @Override
                    public void refresh() {
                        checkBox.setSelected(settings.isPrefixEnabled);
                    }

                    @Override
                    public void saveState() {
                        settings.isPrefixEnabled = checkBox.isSelected();
                    }

                    @Override
                    public void restoreState() {
                        checkBox.setSelected(settings.isPrefixEnabled);
                    }
                };
            }
            
            @Override
            public void checkinSuccessful() {
                // Reset commit message after successful commit
                VcsConfiguration.getInstance(commitPanel.getProject()).saveCommitMessage("");
            }
            
            @Override
            public ReturnResult beforeCheckin() {
                // Apply prefix right before commit if it's enabled AND user hasn't explicitly kept a different prefix
                if (settings.isPrefixEnabled && !userExplicitlyKeptDifferentPrefix) {
                    // Validate again just in case the message changed
                    if (!validateAndFixCommitMessage(commitPanel)) {
                        // Only apply prefix if validation didn't find a different prefix that the user wanted to keep
                        prefixCommitMessage(commitPanel);
                    }
                }
                return ReturnResult.COMMIT;
            }
        };
    }
    
    // Method remains mostly the same
    private void prefixCommitMessage(CheckinProjectPanel commitPanel) {
        try {
            LOG.info("Attempting to prefix commit message");
            Project project = commitPanel.getProject();
            GitRepositoryManager repositoryManager = GitRepositoryManager.getInstance(project);
            
            if (repositoryManager == null) {
                LOG.info("GitRepositoryManager is null");
                return;
            }
            
            // Get current repository
            GitRepository repository = null;
            for (GitRepository repo : repositoryManager.getRepositories()) {
                repository = repo;
                break;
            }
            
            if (repository == null) {
                LOG.info("No Git repository found");
                return;
            }
            
            // Get current branch name
            String branchName = repository.getCurrentBranchName();
            if (branchName == null || branchName.isEmpty()) {
                LOG.info("No current branch name");
                return;
            }
            
            LOG.info("Current branch: " + branchName);
            
            // Extract prefix from branch name
            Matcher matcher = PREFIX_PATTERN.matcher(branchName);
            if (matcher.find()) {
                String prefix = matcher.group();
                LOG.info("Found prefix: " + prefix);
                
                // Get current commit message
                String commitMessage = commitPanel.getCommitMessage();
                LOG.info("Current commit message: " + commitMessage);
                
                // Only add prefix if not already present
                if (commitMessage == null || commitMessage.trim().isEmpty() || !commitMessage.contains(prefix)) {
                    String newMessage = prefix + ": " + (commitMessage != null ? commitMessage : "");
                    LOG.info("Setting new commit message: " + newMessage);
                    commitPanel.setCommitMessage(newMessage);
                }
            } else {
                LOG.info("No prefix found in branch name: " + branchName);
            }
        } catch (Exception e) {
            LOG.error("Error in prefixCommitMessage", e);
        }
    }

    // Modified to return a boolean indicating if a different prefix was found and kept
    private boolean validateAndFixCommitMessage(CheckinProjectPanel commitPanel) {
        try {
            Project project = commitPanel.getProject();
            GitRepositoryManager repositoryManager = GitRepositoryManager.getInstance(project);
            
            if (repositoryManager == null) {
                return false;
            }
            
            // Get current repository
            GitRepository repository = null;
            for (GitRepository repo : repositoryManager.getRepositories()) {
                repository = repo;
                break;
            }
            
            if (repository == null) {
                return false;
            }
            
            // Get current branch name
            String branchName = repository.getCurrentBranchName();
            if (branchName == null || branchName.isEmpty()) {
                return false;
            }
            
            // Extract prefix from branch name
            Matcher matcher = PREFIX_PATTERN.matcher(branchName);
            String currentPrefix = null;
            if (matcher.find()) {
                currentPrefix = matcher.group();
            } else {
                // No prefix in current branch, so no validation needed
                return false;
            }
            
            // Get current commit message
            String commitMessage = commitPanel.getCommitMessage();
            if (commitMessage.trim().isEmpty()) {
                return false;
            }
            
            // Check if there's a different prefix in the commit message
            Matcher messageMatcher = PREFIX_PATTERN.matcher(commitMessage);
            if (messageMatcher.find()) {
                String messagePrefix = messageMatcher.group();
                
                // If the prefixes don't match, show warning and offer to fix
                if (!messagePrefix.equals(currentPrefix)) {
                    int result = Messages.showYesNoDialog(
                        project,
                        "The commit message contains a prefix (" + messagePrefix + ") that doesn't match the current branch (" + currentPrefix + ").\n\n" +
                        "Would you like to update the prefix?",
                        "Incorrect Branch Prefix",
                        "Update Prefix",
                        "Keep As Is",
                        Messages.getWarningIcon()
                    );
                    
                    if (result == Messages.YES) {
                        // Replace the old prefix with the new one
                        String newMessage = commitMessage.replace(messagePrefix, currentPrefix);
                        commitPanel.setCommitMessage(newMessage);
                    } else {
                        // User chose to keep different prefix - set flag
                        userExplicitlyKeptDifferentPrefix = true;
                        return true; // Indicates a different prefix was found and kept
                    }
                }
            }
        } catch (Exception e) {
            LOG.error("Error validating commit message prefix", e);
        }
        return false;
    }
}
