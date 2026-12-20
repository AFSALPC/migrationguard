package io.github.afsalpc.migrationguard.cli;

import java.util.ResourceBundle;

import picocli.CommandLine.IVersionProvider;

public final class Version implements IVersionProvider {
    public static final String NAME = "MigrationGuard v" + ResourceBundle.getBundle("version").getString("version");

    @Override
    public String[] getVersion() {
        return new String[]{NAME};
    }
}
