package fr.istic.taa.jaxrs;

import java.util.HashSet;
import java.util.Set;

import fr.istic.taa.jaxrs.routes.PlayerRoute;
import fr.istic.taa.jaxrs.routes.QuizRoute;
import io.swagger.v3.jaxrs2.integration.resources.OpenApiResource;
import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

@ApplicationPath("/api/")
public class TestApplication extends Application {
	

    @Override
    public Set<Class<?>> getClasses() {

        final Set<Class<?>> clazzes = new HashSet<Class<?>>();

        clazzes.add(OpenApiResource.class);
        clazzes.add(PlayerRoute.class);
        clazzes.add(QuizRoute.class);

        // TODO add all the other endpoint classes like we did in the PlayerRoute & QuizRoute classes


        return clazzes;
    }

}
