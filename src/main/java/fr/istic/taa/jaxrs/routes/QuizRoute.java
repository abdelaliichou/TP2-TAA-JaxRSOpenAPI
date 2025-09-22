package fr.istic.taa.jaxrs.routes;

import fr.istic.taa.jaxrs.dao.QuizDao;
import fr.istic.taa.jaxrs.model.*;
import fr.istic.taa.jaxrs.services.QuizService;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.MediaType;
import java.util.List;


@Path("/quizzes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Quizzes", description = "Endpoints for managing quizzes")
public class QuizRoute {

    QuizService quizService;

    // it's mandatory to create a constructor for every layer class, inside it,
    // we initialize the objects that we'll use to access other layers
    // in this case we initialize a QuizService instance
    public QuizRoute() {
        this.quizService = new QuizService(new QuizDao());
    }

    @GET
    @Operation(
            summary = "Get all quizzes",
            description = "Returns a list of all quizzes",
            responses = {
                    @ApiResponse(
                            description = "List of quizzes",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = Quiz.class)
                            )
                    ),
                    @ApiResponse(
                            responseCode = "500",
                            description = "Internal server error"
                    )
            }
    )
    public List<Quiz> getAllQuizzes() {
        return quizService.findAll();
    }

    @GET
    @Path("/{id}")
    @Operation(
            summary = "Get quiz by ID",
            description = "Fetches a quiz by its ID",
            responses = {
                    @ApiResponse(
                            description = "The quiz",
                            content = @Content(schema = @Schema(implementation = Quiz.class))
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "Quiz not found"
                    )
            }
    )
    public Response getQuiz(
            @Parameter(
                    description = "ID of the quiz to fetch",
                    required = true
            )
            @PathParam("id") Long id
    ) {
        Quiz quiz = quizService.findOne(id);
        if (quiz == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Quiz not found with id: " + id)
                    .build();
        }

        return Response.ok(quiz).build();
    }

    @POST
    @Operation(
            summary = "Create a new quiz",
            description = "Creates a new quiz in the system",
            responses = {
                    @ApiResponse(description = "Quiz created successfully"),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Invalid quiz data"
                    )
            }
    )
    public Response createQuiz(
            @Parameter(
                    description = "Quiz object to create",
                    required = true
            ) Quiz quiz
    ) {
        if (quiz == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Invalid quiz data")
                    .build();
        }

        quizService.save(quiz);
        return Response.ok("Quizz created:" + quiz.getId()).build();
    }

    @PUT
    @Path("/{id}")
    @Operation(
            summary = "Update a quiz",
            description = "Updates an existing quiz by ID",
            responses = {
                    @ApiResponse(
                            description = "Updated quiz",
                            content = @Content(schema = @Schema(implementation = Quiz.class))
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "Quiz not found"
                    )
            }
    )
    public Response updateQuiz(
            @Parameter(
                    description = "ID of the quiz to update",
                    required = true
            )
            @PathParam("id") Long id,
            @Parameter(
                    description = "Updated quiz object",
                    required = true
            ) Quiz quiz
    ) {
        Quiz existing = quizService.findOne(id);
        if (existing == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Quiz not found")
                    .build();
        }

        quiz.setId(id);
        Quiz updated = quizService.update(quiz);
        return Response.ok(updated).build();
    }

    @DELETE
    @Path("/{id}")
    @Operation(
            summary = "Delete a quiz",
            description = "Deletes a quiz by ID",
            responses = {
                    @ApiResponse(
                            responseCode = "204",
                            description = "Quiz deleted successfully"
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "Quiz not found"
                    )
            }
    )
    public Response deleteQuiz(
            @Parameter(
                    description = "ID of the quiz to delete",
                    required = true
            )
            @PathParam("id") Long id
    ) {
        Quiz existing = quizService.findOne(id);
        if (existing == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Quiz not found")
                    .build();
        }

        quizService.deleteById(id);
        return Response.noContent().build();
    }

    @GET
    @Path("/author/{authorId}")
    @Operation(
            summary = "Get quizzes by author",
            description = "Fetches all quizzes created by a specific author",
            responses = {
                    @ApiResponse(
                            description = "List of quizzes",
                            content = @Content(schema = @Schema(implementation = Quiz.class))
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "No quizzes found for this author"
                    )
            }
    )
    public Response getQuizzesByAuthor(
            @Parameter(
                    description = "ID of the author",
                    required = true
            )
            @PathParam("authorId") Long authorId
    ) {
        List<Quiz> quizzes = quizService.findByAuteur(authorId);
        if (quizzes.isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("No quizzes found for author " + authorId)
                    .build();
        }

        return Response.ok(quizzes).build();
    }

    @GET
    @Path("/{id}/questions")
    @Operation(
            summary = "Get questions of a quiz",
            description = "Fetches all questions belonging to a quiz",
            responses = {
                    @ApiResponse(
                            description = "List of questions",
                            content = @Content(schema = @Schema(implementation = Question.class))
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "No questions found for this quiz"
                    )
            }
    )
    public Response getQuestionsByQuiz(
            @Parameter(
                    description = "ID of the quiz",
                    required = true
            )
            @PathParam("id") Long quizId
    ) {
        List<Question> questions = quizService.findQuestionsByQuiz(quizId);
        if (questions.isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("No questions found for quiz " + quizId)
                    .build();
        }

        return Response.ok(questions).build();
    }

    @GET
    @Path("/{id}/participations")
    @Operation(
            summary = "Get participations of a quiz",
            description = "Fetches all participations of a quiz",
            responses = {
                    @ApiResponse(
                            description = "List of participations",
                            content = @Content(schema = @Schema(implementation = Participation.class))
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "No participations found for this quiz"
                    )
            }
    )
    public Response getParticipationsByQuiz(
            @Parameter(
                    description = "ID of the quiz",
                    required = true
            )
            @PathParam("id") Long quizId
    ) {
        List<Participation> participations = quizService.findParticipationsByQuiz(quizId);
        if (participations.isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("No participations found for quiz " + quizId)
                    .build();
        }

        return Response.ok(participations).build();
    }

    @POST
    @Path("/author/{authorId}")
    @Operation(
            summary = "Create a quiz with a specific author",
            description = "Creates a quiz with title and description associated with an author",
            responses = {
                    @ApiResponse(description = "Quiz created successfully"),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Failed to create quiz"
                    )
            }
    )
    public Response createQuizWithAuthor(
            @Parameter(
                    description = "ID of the author",
                    required = true
            )
            @PathParam("authorId") Long authorId,
            @Parameter(
                    description = "Title of the quiz",
                    required = true
            )
            @QueryParam("title") String title,
            @Parameter(
                    description = "Description of the quiz",
                    required = true
            )
            @QueryParam("description") String description
    ) {
        Quiz quiz = quizService.createQuiz(authorId, title, description);
        if (quiz == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Failed to create quiz")
                    .build();
        }

        return Response.ok("User with id:" + authorId + " created the quiz with id:" + quiz.getId()).build();
    }

    @POST
    @Path("/{id}/questions")
    @Operation(
            summary = "Add question to a quiz",
            description = "Adds a new question to an existing quiz",
            responses = {
                    @ApiResponse(description = "Question added successfully"),
                    @ApiResponse(
                            responseCode = "404",
                            description = "Quiz not found"
                    )
            }
    )
    public Response addQuestionToQuiz(
            @Parameter(
                    description = "ID of the quiz",
                    required = true
            )
            @PathParam("id") Long quizId,
            @Parameter(
                    description = "Question object to add",
                    required = true
            ) Question question
    ) {
        quizService.addQuestionToQuiz(quizId, question);
        return Response.ok().entity("Question added to quiz " + quizId).build();
    }

    @DELETE
    @Path("/{quizId}/questions/{questionId}")
    @Operation(
            summary = "Remove a question from a quiz",
            description = "Removes a question from a quiz by ID",
            responses = {
                    @ApiResponse(
                            responseCode = "204",
                            description = "Question removed successfully"
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "Quiz or question not found"
                    )
            }
    )
    public Response removeQuestionFromQuiz(
            @Parameter(
                    description = "ID of the quiz",
                    required = true
            )
            @PathParam("quizId") Long quizId,
            @Parameter(
                    description = "ID of the question to remove",
                    required = true
            )
            @PathParam("questionId") Long questionId
    ) {
        quizService.removeQuestionFromQuiz(quizId, questionId);
        return Response.noContent().build();
    }

}
