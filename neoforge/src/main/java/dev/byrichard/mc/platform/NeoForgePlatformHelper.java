package dev.byrichard.mc.platform;

import dev.byrichard.mc.platform.services.IPlatformHelper;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLLoader;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class NeoForgePlatformHelper implements IPlatformHelper {

    private final List<DeferredRegister<?>> registers = new ArrayList<>();

    @Override
    public <T, V extends T> Supplier<V> register(Registry<T> registry, Identifier id, Supplier<V> value) {
        DeferredRegister<T> register = DeferredRegister.create(registry, id.getNamespace());
        Supplier<V> registered = register.register(id.getPath(), value);
        this.registers.add(register);
        return registered;
    }

    public void register(IEventBus eventBus) {
        this.registers.forEach(register -> register.register(eventBus));
    }

    @Override
    public String getPlatformName() {

        return "NeoForge";
    }

    @Override
    public boolean isModLoaded(String modId) {

        return ModList.get().isLoaded(modId);
    }

    @Override
    public boolean isDevelopmentEnvironment() {

        return !FMLLoader.getCurrent().isProduction();
    }
}
