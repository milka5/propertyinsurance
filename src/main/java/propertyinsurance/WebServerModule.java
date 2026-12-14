package propertyinsurance;

import com.google.inject.AbstractModule;
import com.google.inject.Singleton;

/** Guice-модуль локального вебсервера. */
public final class WebServerModule extends AbstractModule {
    @Override
    protected void configure() {
        bind(PropertyView.class).in(Singleton.class);
        bind(PropertyController.class).in(Singleton.class);
        bind(WebServer.class).to(JavalinPropertyWebServer.class).in(Singleton.class);
    }
}
