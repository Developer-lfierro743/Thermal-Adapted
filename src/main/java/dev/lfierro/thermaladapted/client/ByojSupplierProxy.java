package dev.lfierro.thermaladapted.client;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.repository.Pack;

public final class ByojSupplierProxy {
    private ByojSupplierProxy() {}

    public static Pack.ResourcesSupplier wrap(Pack.ResourcesSupplier delegate) {
        InvocationHandler handler = (proxy, method, args) -> {
            Object result = method.invoke(delegate, args);
            if (result instanceof PackResources resources && !(resources instanceof ByojAliasingPackResources)) {
                return new ByojAliasingPackResources(resources);
            }
            return result;
        };
        return (Pack.ResourcesSupplier) Proxy.newProxyInstance(
                Pack.ResourcesSupplier.class.getClassLoader(),
                new Class<?>[]{Pack.ResourcesSupplier.class},
                handler
        );
    }
}
