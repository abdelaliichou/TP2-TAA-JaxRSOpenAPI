package fr.istic.taa.jaxrs;

import java.util.HashSet;
import java.util.Set;

import fr.istic.taa.jaxrs.routes.PlayerRoute;
import fr.istic.taa.jaxrs.routes.QuizRoute;
import fr.istic.taa.jaxrs.routes.documentation.SwaggerResource;
import io.swagger.v3.jaxrs2.integration.resources.OpenApiResource;
import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

@ApplicationPath("/")
public class TestApplication extends Application {

    @Override
    public Set<Class<?>> getClasses() {

        final Set<Class<?>> clazzes = new HashSet<Class<?>>();

        // Swagger
        clazzes.add(OpenApiResource.class);

        // Routes
        clazzes.add(PlayerRoute.class);
        clazzes.add(QuizRoute.class);

        // Swagger resource
        clazzes.add(SwaggerResource.class);

        // TODO add all the other endpoint classes like we did in the PlayerRoute & QuizRoute classes

        return clazzes;
    }

}
