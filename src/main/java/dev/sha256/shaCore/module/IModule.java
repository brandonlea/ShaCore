package dev.sha256.shaCore.module;

public interface IModule {

    String getName();

    void enable();
    void disable();
    void reload();

    boolean isEnabled();

}
