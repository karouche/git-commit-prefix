# Git Commit Prefix Plugin for IntelliJ

![IntelliJ Platform](https://img.shields.io/badge/IntelliJ%20Platform-2024.1+-blue.svg)
![License](https://img.shields.io/badge/License-MIT-green.svg)

## Overview

Git Commit Prefix is an IntelliJ IDEA plugin that automatically extracts JIRA-style issue IDs (like SEA-9025) from your Git branch names and adds them as prefixes to your commit messages. This ensures consistent commit message formatting across your team and improves traceability between commits and issue tracking.

## Features

- **Automatic Prefix Extraction**: Extracts JIRA-style issue IDs (e.g., SEA-9025) from branch names
- **Prefix Validation**: Warns when commit messages contain a prefix that doesn't match the current branch
- **User Control**: Provides a checkbox in the commit dialog to enable/disable the feature
- **Persistent Settings**: Remembers your preferences between IDE sessions
- **Non-intrusive**: Respects user choices when they deliberately use a different prefix

## Installation

### From JetBrains Marketplace

1. Open IntelliJ IDEA
2. Go to Settings/Preferences → Plugins
3. Click "Browse repositories..."
4. Search for "Git Commit Prefix"
5. Install the plugin and restart the IDE

### Manual Installation

1. Download the latest release from the [Releases page](https://github.com/yourusername/git-commit-prefix/releases)
2. Open IntelliJ IDEA
3. Go to Settings/Preferences → Plugins
4. Click the gear icon and select "Install Plugin from Disk..."
5. Select the downloaded .zip file
6. Restart the IDE

## Usage

1. Create a Git branch with a JIRA-style ID in its name (e.g., `feature/SEA-9025-new-feature`)
2. When you go to commit changes, the plugin will automatically extract "SEA-9025" and add it as a prefix to your commit message
3. You can enable/disable this behavior using the "Add Git commit prefix" checkbox in the commit dialog

### Example

For a branch named `feature/SEA-9025-my-development-branch`, your commit messages will automatically be prefixed with `SEA-9025: `.

## Configuration

The plugin is enabled by default. You can disable it in the commit dialog by unchecking the "Add Git commit prefix" checkbox. Your preference will be remembered for future commits.

## Compatibility

- IntelliJ IDEA 2024.1+
- Git integration plugin (bundled with IntelliJ)

## Building from Source

1. Clone the repository
2. Open the project in IntelliJ IDEA
3. Run the Gradle task `runIde` to test the plugin
4. Run the Gradle task `buildPlugin` to build the plugin

## Contributing

Contributions are welcome! Feel free to submit a Pull Request.

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Acknowledgments

- Thanks to the JetBrains team for providing an excellent IDE and plugin development framework
- Inspired by the need for consistent commit message formatting in team settings