package fr.istic.taa.jaxrs.routes;

import fr.istic.taa.jaxrs.dao.PlayerDao;
import fr.istic.taa.jaxrs.model.Participation;
import fr.istic.taa.jaxrs.model.Player;
import fr.istic.taa.jaxrs.model.Quiz;
import jakarta.ws.rs.core.Response;
import fr.istic.taa.jaxrs.services.PlayersService;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import java.util.List;

@Path("/players")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PlayerRoute {

    PlayersService playersService;

    // it's mandatory to create a constructor for every layer class, inside it,
    // we initialize the objects that we'll use to access other layers
    // in this case we initialize a PlayerService instance
    public PlayerRoute(){
            this.playersService = new PlayersService(new PlayerDao());
    }

    @GET
    public List<Player> getAllPlayers() {
        return playersService.findAll();
    }

    @GET
    @Path("/email/{email}")
    public Response getPlayerByEmail(
            @PathParam("email") String email
    ) {
        Player player = playersService.findByEmail(email);
        if (player == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Player not found with email: " + email)
                    .build();
        }
        return Response.ok(player).build();
    }

    @POST
    @Path("/auth")
    public Response authenticate(
            @QueryParam("email") String email
    ) {
        boolean ok = playersService.authenticate(email);
        if (!ok) {
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity("Authentication failed")
                    .build();
        }
        return Response.ok().entity("Authenticated successfully!").build();
    }

    @GET
    @Path("/{id}")
    public Response getPlayer(
            @PathParam("id") Long id
    ) {
        Player player = playersService.findOne(id);
        if (player == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Player not found with id: " + id)
                    .build();
        }

        return Response.ok(player).build();
    }

    @POST
    public Response addPlayer(Player player) {
        if (player == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Invalid player data")
                    .build();
        }

        playersService.save(player);
        return Response.ok("Player created: " + player.getId()).build();
    }

    @PUT
    @Path("/{id}")
    public Response updatePlayer(
            @PathParam("id") Long id,
            Player player
    ) {
        Player existing = playersService.findOne(id);
        if (existing == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Player not found")
                    .build();
        }

        player.setId(id);
        Player updated = playersService.update(player);
        return Response.ok(updated).build();
    }

    @DELETE
    @Path("/{id}")
    public Response deletePlayer(
            @PathParam("id") Long id
    ) {
        Player existing = playersService.findOne(id);
        if (existing == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Player not found")
                    .build();
        }

        playersService.deleteById(id);
        return Response.noContent().build();
    }

    @GET
    @Path("/{id}/quizzes")
    public Response getPlayerQuizzes(
            @PathParam("id") Long id
    ) {
        List<Quiz> quizzes = playersService.findQuizByPlayer(id);
        if (quizzes.isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("No quizzes found for player " + id)
                    .build();
        }
        return Response.ok(quizzes).build();
    }

    @GET
    @Path("/{id}/participations")
    public Response getPlayerParticipations(
            @PathParam("id") Long id
    ) {
        List<Participation> participations = playersService.findParticipationsByPlayer(id);
        if (participations.isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("No participations found for player " + id)
                    .build();
        }

        return Response.ok(participations).build();
    }

}

