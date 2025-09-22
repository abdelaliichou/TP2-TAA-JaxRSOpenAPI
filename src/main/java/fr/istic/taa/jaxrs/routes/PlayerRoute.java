package fr.istic.taa.jaxrs.routes;

import fr.istic.taa.jaxrs.dao.PlayerDao;
import fr.istic.taa.jaxrs.model.Participation;
import fr.istic.taa.jaxrs.model.Player;
import fr.istic.taa.jaxrs.model.Quiz;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.ws.rs.core.Response;
import fr.istic.taa.jaxrs.services.PlayersService;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import java.util.List;

@Path("/players")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Players", description = "Endpoints for managing players")
public class PlayerRoute {

    PlayersService playersService;

    // it's mandatory to create a constructor for every layer class, inside it,
    // we initialize the objects that we'll use to access other layers
    // in this case we initialize a PlayerService instance
    public PlayerRoute() {
        this.playersService = new PlayersService(new PlayerDao());
    }

    @GET
    @Operation(
            summary = "Get all players",
            description = "Returns a list of all players",
            responses = {
                    @ApiResponse(
                            description = "List of players",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(
                                            implementation = Player.class
                                    )
                            )
                    ),
                    @ApiResponse(responseCode = "500", description = "Internal server error")
            }
    )
    public List<Player> getAllPlayers() {
        return playersService.findAll();
    }

    @GET
    @Path("/email/{email}")
    @Operation(
            summary = "Get player by email",
            description = "Fetches a player using their email address",
            responses = {
                    @ApiResponse(
                            description = "The player",
                            content = @Content(schema = @Schema(implementation = Player.class))
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "Player not found"
                    )
            }
    )
    public Response getPlayerByEmail(
            @Parameter(
                    description = "Email of the player",
                    required = true
            )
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
    @Operation(
            summary = "Authenticate a player",
            description = "Authenticate a player using email",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Authenticated successfully"
                    ),
                    @ApiResponse(
                            responseCode = "401",
                            description = "Authentication failed"
                    )
            }
    )
    public Response authenticate(
            @Parameter(
                    description = "Email of the player to authenticate",
                    required = true
            )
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
    @Operation(
            summary = "Get player by ID",
            description = "Fetches a player by their ID",
            responses = {
                    @ApiResponse(
                            description = "The player",
                            content = @Content(schema = @Schema(implementation = Player.class))
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "Player not found"
                    )
            }
    )
    public Response getPlayer(
            @Parameter(
                    description = "ID of the player to fetch",
                    required = true
            )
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
    @Operation(
            summary = "Add a new player",
            description = "Creates a new player in the system",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Player created successfully"
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Invalid player data"
                    )
            }
    )
    public Response addPlayer(
            @Parameter(
                    description = "Player object to add",
                    required = true
            ) Player player
    ) {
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
    @Operation(
            summary = "Update a player",
            description = "Updates an existing player's information",
            responses = {
                    @ApiResponse(
                            description = "Updated player",
                            content = @Content(schema = @Schema(implementation = Player.class))
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "Player not found"
                    )
            }
    )
    public Response updatePlayer(
            @Parameter(
                    description = "ID of the player to update",
                    required = true
            )
            @PathParam("id") Long id,
            @Parameter(
                    description = "Updated player object",
                    required = true
            ) Player player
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
    @Operation(
            summary = "Delete a player",
            description = "Deletes a player by ID",
            responses = {
                    @ApiResponse(
                            responseCode = "204",
                            description = "Player deleted successfully"
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "Player not found"
                    )
            }
    )
    public Response deletePlayer(
            @Parameter(
                    description = "ID of the player to delete",
                    required = true
            )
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
    @Operation(
            summary = "Get quizzes of a player",
            description = "Fetches all quizzes authored by a given player",
            responses = {
                    @ApiResponse(
                            description = "List of quizzes",
                            content = @Content(schema = @Schema(implementation = Quiz.class))
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "No quizzes found for player"
                    )
            }
    )
    public Response getPlayerQuizzes(
            @Parameter(
                    description = "ID of the player",
                    required = true
            )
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
    @Operation(
            summary = "Get participations of a player",
            description = "Fetches all participations of a given player",
            responses = {
                    @ApiResponse(
                            description = "List of participations",
                            content = @Content(schema = @Schema(implementation = Participation.class))
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "No participations found for player"
                    )
            }
    )
    public Response getPlayerParticipations(
            @Parameter(
                    description = "ID of the player",
                    required = true
            )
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

